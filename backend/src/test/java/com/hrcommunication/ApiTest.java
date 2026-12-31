package com.hrcommunication;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrcommunication.service.CalendarNoteService;
import com.hrcommunication.service.OffboardingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Calls the API like the web app does and checks the acceptance criteria. Each test is rolled back. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiTest {

    private static final String PASSWORD = "Password@123";
    private static final String HR = "HR001";
    private static final String MANAGER = "MGR001";
    private static final String OTHER_MANAGER = "MGR002";
    private static final String EMPLOYEE = "EMP001";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private CalendarNoteService noteService;
    @Autowired
    private OffboardingService offboardingService;

    private record Result(int status, JsonNode body) {
    }

    private Result call(HttpMethod method, String path, String token, Object body) throws Exception {
        MockHttpServletRequestBuilder request = MockMvcRequestBuilders.request(method, path);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        }
        MockHttpServletResponse response = mvc.perform(request).andReturn().getResponse();
        return new Result(response.getStatus(), json.readTree(response.getContentAsString()));
    }

    private Result get(String path, String token) throws Exception {
        return call(HttpMethod.GET, path, token, null);
    }

    private Result post(String path, String token, Object body) throws Exception {
        return call(HttpMethod.POST, path, token, body);
    }

    private Result put(String path, String token, Object body) throws Exception {
        return call(HttpMethod.PUT, path, token, body);
    }

    private Result delete(String path, String token) throws Exception {
        return call(HttpMethod.DELETE, path, token, null);
    }

    private Result login(String identifier, String password) throws Exception {
        return post("/api/auth/login", null, Map.of("identifier", identifier, "password", password));
    }

    private String tokenOf(String identifier) throws Exception {
        return login(identifier, PASSWORD).body().get("token").asText();
    }

    private Map<String, Object> resignation() {
        return Map.of("reason", "Moving abroad", "resignationDate", LocalDate.now().toString(),
                "lastWorkingDay", LocalDate.now().plusDays(30).toString());
    }

    private Map<String, Object> user(String code, String email) {
        Map<String, Object> user = new HashMap<>(Map.of("employeeCode", code, "fullName", "Test Person",
                "email", email, "designation", "Tester", "joiningDate", "2024-01-01", "role", "EMPLOYEE",
                "departmentId", 2, "active", true, "password", PASSWORD));
        user.put("managerId", 2);
        return user;
    }

    @Test
    void loginAcceptsEmployeeIdOrEmailAndRejectsWrongPasswords() throws Exception {
        assertThat(login("emp001", PASSWORD).status()).isEqualTo(200);
        Result byEmail = login(" Employee@HRCOMM.example ", PASSWORD);
        assertThat(byEmail.status()).isEqualTo(200);
        assertThat(byEmail.body().toString()).doesNotContain("password", "$2a$");

        Result wrong = login(EMPLOYEE, "wrong");
        Result unknown = login("NOBODY", PASSWORD);
        assertThat(wrong.status()).isEqualTo(401);
        assertThat(unknown.status()).isEqualTo(401);
        assertThat(unknown.body().get("message")).isEqualTo(wrong.body().get("message"));

        Result empty = login("", "");
        assertThat(empty.status()).isEqualTo(400);
        assertThat(empty.body().get("fieldErrors").has("identifier")).isTrue();
    }

    @Test
    void protectedPathsNeedAValidToken() throws Exception {
        assertThat(get("/api/holidays", null).status()).isEqualTo(401);
        assertThat(get("/api/holidays", "not-a-token").status()).isEqualTo(401);
        String token = tokenOf(EMPLOYEE);
        String[] parts = token.split("\\.");
        assertThat(get("/api/holidays", parts[0] + "." + parts[1] + ".AAAA").status()).isEqualTo(401);
        assertThat(get("/api/holidays", token).status()).isEqualTo(200);
    }

    @Test
    void rolesLimitWhatUsersCanDo() throws Exception {
        for (String who : List.of(EMPLOYEE, MANAGER)) {
            String token = tokenOf(who);
            assertThat(get("/api/users", token).status()).isEqualTo(403);
            assertThat(get("/api/thoughts", token).status()).isEqualTo(403);
            assertThat(get("/api/dashboard/hr", token).status()).isEqualTo(403);
            for (String path : List.of("/api/holidays/1", "/api/events/1", "/api/announcements/1", "/api/thoughts/1")) {
                assertThat(delete(path, token).status()).as(path).isEqualTo(403);
            }
        }
        assertThat(put("/api/resignation/approve", tokenOf(EMPLOYEE), Map.of("resignationId", 1)).status()).isEqualTo(403);
    }

    @Test
    void hrManagesHolidaysAndDraftsStayHidden() throws Exception {
        String hr = tokenOf(HR);
        Map<String, Object> holiday = new HashMap<>(Map.of("name", "Team Day", "date", "2031-02-03",
                "type", "PUBLIC", "description", "", "published", false));
        Result created = post("/api/holidays", hr, holiday);
        assertThat(created.status()).isEqualTo(201);
        assertThat(post("/api/holidays", hr, holiday).status()).isEqualTo(409);
        assertThat(get("/api/holidays", tokenOf(EMPLOYEE)).body().toString()).doesNotContain("Team Day");

        String path = "/api/holidays/" + created.body().get("id").asLong();
        holiday.put("published", true);
        assertThat(put(path, hr, holiday).status()).isEqualTo(200);
        assertThat(get("/api/holidays", tokenOf(EMPLOYEE)).body().toString()).contains("Team Day");
        assertThat(delete(path, hr).status()).isEqualTo(204);
        assertThat(delete(path, hr).status()).isEqualTo(404);
    }

    @Test
    void newEventsNotifyEmployeesAndDatesAreChecked() throws Exception {
        String hr = tokenOf(HR);
        LocalDateTime start = LocalDateTime.now().plusDays(2).withNano(0);
        Map<String, Object> event = new HashMap<>(Map.of("title", "Book Club", "description", "Reading together",
                "venue", "Library", "startAt", start.toString(), "endAt", start.minusHours(1).toString()));
        Result invalid = post("/api/events", hr, event);
        assertThat(invalid.status()).isEqualTo(400);
        assertThat(invalid.body().get("fieldErrors").has("endAt")).isTrue();

        event.put("endAt", start.plusHours(1).toString());
        Result created = post("/api/events", hr, event);
        assertThat(created.status()).isEqualTo(201);
        assertThat(created.body().get("status").asText()).isEqualTo("UPCOMING");
        assertThat(get("/api/notifications", tokenOf(EMPLOYEE)).body().toString()).contains("Book Club");
        assertThat(get("/api/events", tokenOf(EMPLOYEE)).body().toString())
                .contains("Book Club").doesNotContain("Benefits Information Session");
        assertThat(get("/api/events", hr).body().toString()).contains("Benefits Information Session");
    }

    @Test
    void employeesOnlySeeActiveAnnouncements() throws Exception {
        String hr = tokenOf(HR);
        String employee = tokenOf(EMPLOYEE);
        Map<String, Object> item = new HashMap<>(Map.of("title", "Cafeteria menu", "content", "New dishes",
                "startDate", LocalDate.now().plusDays(1).toString(), "endDate", LocalDate.now().plusDays(3).toString()));
        Result created = post("/api/announcements", hr, item);
        assertThat(created.body().get("status").asText()).isEqualTo("SCHEDULED");
        assertThat(get("/api/announcements", employee).body().toString()).doesNotContain("Cafeteria menu");
        assertThat(get("/api/notifications", employee).body().toString()).doesNotContain("Cafeteria menu");

        item.put("startDate", LocalDate.now().toString());
        assertThat(put("/api/announcements/" + created.body().get("id").asLong(), hr, item).status()).isEqualTo(200);
        assertThat(get("/api/announcements", employee).body().toString()).contains("Cafeteria menu");
        assertThat(get("/api/notifications", employee).body().toString()).contains("Cafeteria menu");
    }

    @Test
    void resignationGoesThroughManagerThenHr() throws Exception {
        String employee = tokenOf(EMPLOYEE);
        String manager = tokenOf(MANAGER);
        String hr = tokenOf(HR);
        Result submitted = post("/api/resignation", employee, resignation());
        assertThat(submitted.status()).isEqualTo(201);
        assertThat(submitted.body().get("status").asText()).isEqualTo("PENDING_MANAGER");
        assertThat(post("/api/resignation", employee, resignation()).status()).isEqualTo(409);

        Map<String, Object> decision =
                Map.of("resignationId", submitted.body().get("id").asLong(), "comments", "Handover agreed");
        assertThat(put("/api/resignation/approve", hr, decision).status()).isEqualTo(409);
        assertThat(put("/api/resignation/approve", tokenOf(OTHER_MANAGER), decision).status()).isEqualTo(404);
        assertThat(put("/api/resignation/approve", manager, decision).body().get("status").asText()).isEqualTo("PENDING_HR");
        assertThat(put("/api/resignation/approve", manager, decision).status()).isEqualTo(409);
        assertThat(put("/api/resignation/approve", hr, decision).body().get("status").asText()).isEqualTo("APPROVED");

        JsonNode history = get("/api/resignation", employee).body().get(0).get("history");
        assertThat(history).hasSize(2);
        assertThat(history.get(0).get("approverName").asText()).isEqualTo("Daniel Okafor");
        assertThat(history.get(0).get("comments").asText()).isEqualTo("Handover agreed");
        assertThat(history.get(0).get("decidedAt").asText()).isNotBlank();
        assertThat(history.get(1).get("stage").asText()).isEqualTo("HR");
    }

    @Test
    void rejectionNeedsACommentAndAllowsANewRequest() throws Exception {
        String employee = tokenOf(EMPLOYEE);
        String manager = tokenOf(MANAGER);
        long id = post("/api/resignation", employee, resignation()).body().get("id").asLong();
        assertThat(put("/api/resignation/reject", manager, Map.of("resignationId", id, "comments", " ")).status())
                .isEqualTo(400);
        assertThat(put("/api/resignation/reject", manager, Map.of("resignationId", id, "comments", "Let us talk first"))
                .body().get("status").asText()).isEqualTo("REJECTED");
        assertThat(post("/api/resignation", employee, resignation()).status()).isEqualTo(201);
    }

    @Test
    void usersOnlySeeTheResignationsTheyMaySee() throws Exception {
        assertThat(get("/api/resignation", tokenOf(EMPLOYEE)).body()).isEmpty();
        assertThat(get("/api/resignation", tokenOf(MANAGER)).body()).hasSize(2);
        assertThat(get("/api/resignation", tokenOf(OTHER_MANAGER)).body()).hasSize(1);
        assertThat(get("/api/resignation", tokenOf(HR)).body()).hasSize(3);
    }

    @Test
    void employeeWithoutManagerGoesStraightToHr() throws Exception {
        assertThat(post("/api/resignation", tokenOf("EMP006"), resignation()).body().get("status").asText())
                .isEqualTo("PENDING_HR");
    }

    @Test
    void hrManagesUsersSafely() throws Exception {
        String hr = tokenOf(HR);
        Result created = post("/api/users", hr, user("emp900", "Test@hrcomm.example"));
        assertThat(created.status()).isEqualTo(201);
        assertThat(created.body().get("employeeCode").asText()).isEqualTo("EMP900");
        assertThat(post("/api/users", hr, user("EMP900", "b@hrcomm.example")).body().get("fieldErrors").has("employeeCode")).isTrue();
        assertThat(post("/api/users", hr, user("EMP901", "test@hrcomm.example")).body().get("fieldErrors").has("email")).isTrue();
        Map<String, Object> weak = user("EMP902", "c@hrcomm.example");
        weak.put("password", "short");
        assertThat(post("/api/users", hr, weak).body().get("fieldErrors").has("password")).isTrue();

        // A deactivated user loses access at once, even with a token that has not expired.
        String token = tokenOf("EMP900");
        Map<String, Object> inactive = user("EMP900", "test@hrcomm.example");
        inactive.put("active", false);
        inactive.remove("password");
        assertThat(put("/api/users/" + created.body().get("id").asLong(), hr, inactive).status()).isEqualTo(200);
        assertThat(get("/api/holidays", token).status()).isEqualTo(401);
        assertThat(login("EMP900", PASSWORD).status()).isEqualTo(401);

        // HR cannot remove itself, and a manager with a team cannot be demoted.
        assertThat(put("/api/users/1", hr, user("HR001", "hr@hrcomm.example")).status()).isEqualTo(409);
        assertThat(put("/api/users/2", hr, user("MGR001", "manager@hrcomm.example")).status()).isEqualTo(409);
    }

    @Test
    void waitingRequestMovesToHrWhenTheManagerIsRemoved() throws Exception {
        String hr = tokenOf(HR);
        String employee = tokenOf(EMPLOYEE);
        post("/api/resignation", employee, resignation());
        Map<String, Object> change = user("EMP001", "employee@hrcomm.example");
        change.put("managerId", null);
        change.remove("password");
        assertThat(put("/api/users/4", hr, change).status()).isEqualTo(200);
        assertThat(get("/api/resignation", employee).body().get(0).get("status").asText()).isEqualTo("PENDING_HR");
    }

    @Test
    void changingThePasswordCancelsOldTokens() throws Exception {
        String token = tokenOf(EMPLOYEE);
        assertThat(put("/api/auth/password", token, Map.of("currentPassword", "wrong", "newPassword", "NewPass123"))
                .status()).isEqualTo(400);
        assertThat(put("/api/auth/password", token, Map.of("currentPassword", PASSWORD, "newPassword", "NewPass123"))
                .status()).isEqualTo(200);
        assertThat(get("/api/holidays", token).status()).isEqualTo(401);
        assertThat(login(EMPLOYEE, "NewPass123").status()).isEqualTo(200);
    }

    @Test
    void forgotPasswordTellsHrOnceAndNeverRevealsAccounts() throws Exception {
        Result known = post("/api/auth/forgot-password", null, Map.of("identifier", EMPLOYEE));
        post("/api/auth/forgot-password", null, Map.of("identifier", EMPLOYEE));
        Result unknown = post("/api/auth/forgot-password", null, Map.of("identifier", "NOBODY"));
        assertThat(known.status()).isEqualTo(200);
        assertThat(unknown.body()).isEqualTo(known.body());
        assertThat(get("/api/notifications", tokenOf(HR)).body().toString()).containsOnlyOnce("Password reset request");
    }

    private int pendingForHr(String code) throws Exception {
        return get("/api/dashboard/hr", tokenOf(code)).body().get("pendingResignationCount").asInt();
    }

    @Test
    void hrOnlyCountsRequestsThatWaitForHr() throws Exception {
        assertThat(pendingForHr(HR)).isEqualTo(1);
        long id = post("/api/resignation", tokenOf(EMPLOYEE), resignation()).body().get("id").asLong();
        assertThat(pendingForHr(HR)).as("still with the manager").isEqualTo(1);
        put("/api/resignation/approve", tokenOf(MANAGER), Map.of("resignationId", id));
        assertThat(pendingForHr(HR)).as("approved by the manager").isEqualTo(2);
        post("/api/resignation", tokenOf("EMP006"), resignation());
        assertThat(pendingForHr(HR)).as("no manager").isEqualTo(3);
        post("/api/resignation", tokenOf(HR), resignation());
        assertThat(pendingForHr(HR)).as("the own request does not count").isEqualTo(3);
        assertThat(pendingForHr("HR002")).isEqualTo(4);
    }

    private boolean hasResetRequest(String code) throws Exception {
        return !person(code).get("resetRequestedAt").isNull();
    }

    @Test
    void passwordRequestsStayVisibleUntilTheyAreSolved() throws Exception {
        Map<String, String> asked = Map.of("identifier", EMPLOYEE);
        assertThat(hasResetRequest(EMPLOYEE)).isFalse();
        post("/api/auth/forgot-password", null, asked);
        post("/api/auth/forgot-password", null, asked);
        put("/api/notifications/read-all", tokenOf(HR), null);
        assertThat(hasResetRequest(EMPLOYEE)).isTrue();
        assertThat(hasResetRequest("EMP002")).isFalse();
        login(EMPLOYEE, "still-wrong");
        activate(EMPLOYEE);
        assertThat(hasResetRequest(EMPLOYEE)).as("other changes do not solve it").isTrue();

        Map<String, Object> request = json.convertValue(person(EMPLOYEE), HashMap.class);
        request.put("password", "Brandnew2026");
        assertThat(put("/api/users/4", tokenOf(HR), request).status()).isEqualTo(200);
        assertThat(hasResetRequest(EMPLOYEE)).isFalse();

        post("/api/auth/forgot-password", null, asked);
        assertThat(hasResetRequest(EMPLOYEE)).isTrue();
        assertThat(login(EMPLOYEE, "Brandnew2026").status()).isEqualTo(200);
        assertThat(hasResetRequest(EMPLOYEE)).as("the person remembered the password").isFalse();
    }

    @Test
    void hrSeesComingLastWorkingDays() throws Exception {
        assertThat(person("EMP007").get("lastWorkingDay").asText()).isEqualTo(LocalDate.now().plusDays(15).toString());
        assertThat(person("EMP002").get("lastWorkingDay").isNull()).as("not approved yet").isTrue();
    }

    @Test
    void assistantAnswersApprovedTopicsAndHandlesTheRestSafely() throws Exception {
        String token = tokenOf(EMPLOYEE);
        assertThat(ask(token, "How long is the notice period?")).contains("30 calendar days");
        assertThat(ask(token, "How many sick leaves do I get?")).contains("10 days of sick leave");
        assertThat(ask(token, "What are the working hours?")).contains("9:00 to 18:00");
        assertThat(ask(token, "When is the next holiday?")).contains("The next holidays are");
        assertThat(ask(token, "How do I leave the company?")).contains("Open the Resignation page").doesNotContain("annual leave");
        assertThat(ask(token, "Who will approve my resignation?")).contains("Your manager reviews the request first");
        assertThat(ask(token, "Please approve my resignation")).contains("cannot approve");
        assertThat(ask(token, "What is the salary of my manager?")).contains("do not have approved HR information");
        assertThat(get("/api/ai/chat", token).body()).hasSize(8);
        assertThat(get("/api/ai/chat", tokenOf(MANAGER)).body()).isEmpty();
    }

    private String ask(String token, String question) throws Exception {
        return post("/api/ai/chat", token, Map.of("question", question)).body().get("answer").asText();
    }

    @Test
    void dashboardsShowTheRightNumbers() throws Exception {
        JsonNode employee = get("/api/dashboard", tokenOf(EMPLOYEE)).body();
        assertThat(employee.get("eventCount").asInt()).isEqualTo(4);
        assertThat(employee.get("announcementCount").asInt()).isEqualTo(3);
        assertThat(employee.get("thought").get("content").asText()).startsWith("Small, steady");
        assertThat(get("/api/dashboard", tokenOf(MANAGER)).body().get("pendingTeamRequests").asInt()).isEqualTo(1);
        JsonNode hr = get("/api/dashboard/hr", tokenOf(HR)).body();
        assertThat(hr.get("employeeCount").asInt()).isEqualTo(11);
        assertThat(hr.get("pendingResignationCount").asInt()).isEqualTo(1);
        assertThat(hr.get("recentActivity")).hasSize(6);
    }

    @Test
    void managersResignToHr() throws Exception {
        String manager = tokenOf(MANAGER);
        Result submitted = post("/api/resignation", manager, resignation());
        assertThat(submitted.body().get("status").asText()).isEqualTo("PENDING_HR");
        long id = submitted.body().get("id").asLong();
        assertThat(put("/api/resignation/approve", manager, Map.of("resignationId", id)).status()).isEqualTo(404);
        assertThat(get("/api/resignation", manager).body()).hasSize(2);
        assertThat(get("/api/resignation?own=true", manager).body()).hasSize(1);
        assertThat(put("/api/resignation/approve", tokenOf(HR), Map.of("resignationId", id)).body()
                .get("status").asText()).isEqualTo("APPROVED");
    }

    @Test
    void anotherHrAdministratorReviewsHrResignations() throws Exception {
        String hr = tokenOf(HR);
        long id = post("/api/resignation", hr, resignation()).body().get("id").asLong();
        Map<String, Object> decision = Map.of("resignationId", id);
        assertThat(put("/api/resignation/approve", hr, decision).status()).isEqualTo(409);
        assertThat(get("/api/notifications", hr).body().toString()).doesNotContain("Meera Collins submitted");
        assertThat(get("/api/notifications", tokenOf("HR002")).body().toString()).contains("Meera Collins submitted");
        assertThat(put("/api/resignation/approve", tokenOf("HR002"), decision).body().get("status").asText())
                .isEqualTo("APPROVED");
    }

    private JsonNode person(String code) throws Exception {
        for (JsonNode item : get("/api/users", tokenOf(HR)).body()) {
            if (item.get("employeeCode").asText().equals(code)) {
                return item;
            }
        }
        throw new AssertionError(code);
    }

    private void activate(String code) throws Exception {
        Map<String, Object> request = json.convertValue(person(code), HashMap.class);
        request.put("active", true);
        assertThat(put("/api/users/" + request.get("id"), tokenOf(HR), request).status()).isEqualTo(200);
    }

    @Test
    void accessEndsAfterTheLastWorkingDay() throws Exception {
        // The approved request of Tom Becker (EMP007) ends in 15 days.
        LocalDate lastDay = LocalDate.now().plusDays(15);
        String token = tokenOf("EMP007");
        offboardingService.endAccess(lastDay);
        assertThat(get("/api/holidays", token).status()).isEqualTo(200);

        offboardingService.endAccess(lastDay.plusDays(1));
        assertThat(get("/api/holidays", token).status()).isEqualTo(401);
        assertThat(login("EMP007", PASSWORD).status()).isEqualTo(401);
        assertThat(get("/api/resignation", tokenOf(HR)).body().toString()).contains("Tom Becker");
        assertThat(get("/api/notifications", tokenOf(HR)).body().toString()).containsOnlyOnce("Tom Becker's last working day");
        assertThat(get("/api/notifications", tokenOf(HR)).body().toString()).doesNotContain("new manager");

        // After HR activates the account again, it stays active.
        activate("EMP007");
        offboardingService.endAccess(lastDay.plusDays(2));
        assertThat(login("EMP007", PASSWORD).status()).isEqualTo(200);
        assertThat(get("/api/notifications", tokenOf(HR)).body().toString()).containsOnlyOnce("Tom Becker's last working day");
    }

    @Test
    void hrIsAskedForANewManagerWhenAManagerLeaves() throws Exception {
        long id = post("/api/resignation", tokenOf(MANAGER), resignation()).body().get("id").asLong();
        assertThat(put("/api/resignation/approve", tokenOf(HR), Map.of("resignationId", id)).status()).isEqualTo(200);
        offboardingService.endAccess(LocalDate.now().plusDays(31));
        assertThat(login(MANAGER, PASSWORD).status()).isEqualTo(401);
        assertThat(get("/api/notifications", tokenOf(HR)).body().toString()).contains("choose a new manager for the team");
        // The waiting request of Liam Chen and new requests of the team go to HR.
        assertThat(put("/api/resignation/approve", tokenOf(HR), Map.of("resignationId", 1)).status()).isEqualTo(200);
        assertThat(post("/api/resignation", tokenOf(EMPLOYEE), resignation()).body().get("status").asText())
                .isEqualTo("PENDING_HR");
    }

    @Test
    void theLastHrAdministratorKeepsAccess() throws Exception {
        long first = post("/api/resignation", tokenOf(HR), resignation()).body().get("id").asLong();
        long second = post("/api/resignation", tokenOf("HR002"), resignation()).body().get("id").asLong();
        assertThat(put("/api/resignation/approve", tokenOf("HR002"), Map.of("resignationId", first)).status()).isEqualTo(200);
        assertThat(put("/api/resignation/approve", tokenOf(HR), Map.of("resignationId", second)).status()).isEqualTo(200);
        offboardingService.endAccess(LocalDate.now().plusDays(31));
        assertThat(login(HR, PASSWORD).status()).isEqualTo(401);
        assertThat(login("HR002", PASSWORD).status()).isEqualTo(200);
    }

    @Test
    void newEmployeesAreAlwaysActive() throws Exception {
        Map<String, Object> request = user("EMP901", "new@hrcomm.example");
        request.put("active", false);
        assertThat(post("/api/users", tokenOf(HR), request).body().get("active").asBoolean()).isTrue();
    }

    @Test
    void theOnlyHrAdministratorIsToldToAddAnother() throws Exception {
        String hr = tokenOf(HR);
        Map<String, Object> colleague = user("HR002", "omar.haleem@hrcomm.example");
        colleague.put("managerId", null);
        assertThat(put("/api/users/11", hr, colleague).status()).isEqualTo(200);
        Result result = post("/api/resignation", hr, resignation());
        assertThat(result.status()).isEqualTo(409);
        assertThat(result.body().get("message").asText()).contains("Another HR administrator");
    }

    private Map<String, Object> note(LocalDate date, String time) {
        Map<String, Object> note = new HashMap<>(Map.of("title", "Buy a gift", "details", "", "date", date.toString(),
                "color", "PURPLE"));
        note.put("time", time);
        return note;
    }

    @Test
    void notesArePrivate() throws Exception {
        String employee = tokenOf(EMPLOYEE);
        Result created = post("/api/calendar-notes", employee, note(LocalDate.now().minusDays(3), "09:15"));
        assertThat(created.status()).isEqualTo(201);
        assertThat(created.body().get("time").asText()).startsWith("09:15");
        assertThat(get("/api/calendar-notes", employee).body()).hasSize(3);

        String path = "/api/calendar-notes/" + created.body().get("id").asLong();
        for (String other : List.of(MANAGER, HR, "EMP002")) {
            assertThat(get("/api/calendar-notes", tokenOf(other)).body().toString()).doesNotContain("Buy a gift");
            assertThat(put(path, tokenOf(other), note(LocalDate.now(), null)).status()).isEqualTo(404);
            assertThat(delete(path, tokenOf(other)).status()).isEqualTo(404);
        }
        assertThat(put(path, employee, note(LocalDate.now().plusDays(1), null)).body().get("time").isNull()).isTrue();
        assertThat(delete(path, employee).status()).isEqualTo(204);
        assertThat(post("/api/calendar-notes", employee, Map.of("title", " ")).status()).isEqualTo(400);
    }

    @Test
    void notesAreAnnouncedOnce() throws Exception {
        String token = tokenOf("EMP002");
        LocalDate day = LocalDate.now().plusDays(3);
        post("/api/calendar-notes", token, note(day, "15:00"));
        noteService.sendReminders(day.atTime(13, 59));
        assertThat(get("/api/notifications", token).body().toString()).doesNotContain("Buy a gift");
        noteService.sendReminders(day.atTime(14, 0));
        noteService.sendReminders(day.atTime(14, 1));
        assertThat(get("/api/notifications", token).body().toString()).containsOnlyOnce("At 15:00: Buy a gift");
    }

    @Test
    void pastDatesAreRefused() throws Exception {
        String hr = tokenOf(HR);
        String yesterday = LocalDate.now().minusDays(1).toString();
        String tomorrow = LocalDate.now().plusDays(1).toString();
        Map<String, Object> thought = new HashMap<>(Map.of("content", "Be kind", "author", "", "date", "2020-01-01"));
        assertThat(post("/api/thoughts", hr, thought).body().get("fieldErrors").has("date")).isTrue();
        JsonNode thoughts = get("/api/thoughts", hr).body();
        long past = thoughts.get(thoughts.size() - 1).get("id").asLong();
        thought.put("date", LocalDate.now().plusDays(40).toString());
        assertThat(put("/api/thoughts/" + past, hr, thought).status()).isEqualTo(409);
        assertThat(delete("/api/thoughts/" + past, hr).status()).isEqualTo(204);
        assertThat(post("/api/thoughts", hr, thought).status()).isEqualTo(201);

        assertThat(post("/api/holidays", hr, Map.of("name", "Old day", "date", yesterday, "type", "PUBLIC",
                "published", true)).body().get("fieldErrors").has("date")).isTrue();
        assertThat(post("/api/events", hr, Map.of("title", "Old", "description", "x", "venue", "x",
                "startAt", yesterday + "T10:00", "endAt", tomorrow + "T10:00"))
                .body().get("fieldErrors").has("startAt")).isTrue();
        assertThat(post("/api/announcements", hr, Map.of("title", "Old", "content", "x", "startDate", yesterday,
                "endDate", tomorrow)).body().get("fieldErrors").has("startDate")).isTrue();

        // A typo in an expired announcement can be corrected, but it cannot move to other past days.
        JsonNode expired = null;
        for (JsonNode item : get("/api/announcements", hr).body()) {
            expired = item.get("status").asText().equals("EXPIRED") ? item : expired;
        }
        String path = "/api/announcements/" + expired.get("id").asLong();
        Map<String, Object> change = new HashMap<>(Map.of("title", "Parking level B2", "content", "Closed",
                "startDate", expired.get("startDate").asText(), "endDate", expired.get("endDate").asText()));
        assertThat(put(path, hr, change).status()).isEqualTo(200);
        change.put("endDate", yesterday);
        assertThat(put(path, hr, change).status()).isEqualTo(400);
    }

    @Test
    void notificationsBelongToOneUser() throws Exception {
        String employee = tokenOf(EMPLOYEE);
        JsonNode list = get("/api/notifications", employee).body();
        long id = list.get("items").get(0).get("id").asLong();
        assertThat(put("/api/notifications/" + id + "/read", tokenOf(MANAGER), null).status()).isEqualTo(404);
        assertThat(put("/api/notifications/" + id + "/read", employee, null).status()).isEqualTo(204);
    }

    @Test
    void errorsAlwaysHaveAClearShape() throws Exception {
        String token = tokenOf(HR);
        assertThat(get("/api/nothing-here", token).status()).isEqualTo(404);
        assertThat(put("/api/holidays/abc", token, Map.of()).status()).isEqualTo(400);
        assertThat(call(HttpMethod.PATCH, "/api/holidays", token, null).status()).isEqualTo(405);
        assertThat(post("/api/holidays", token, Map.of("date", "tomorrow")).status()).isEqualTo(400);
        assertThat(get("/v3/api-docs", null).body().get("paths").has("/api/resignation/approve")).isTrue();
    }
}
