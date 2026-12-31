package com.hrcommunication.service;

import com.hrcommunication.dto.ContentDtos.AnnouncementResponse;
import com.hrcommunication.dto.ContentDtos.EventResponse;
import com.hrcommunication.dto.ContentDtos.HolidayResponse;
import com.hrcommunication.dto.DashboardDtos.ActivityItem;
import com.hrcommunication.dto.DashboardDtos.DashboardResponse;
import com.hrcommunication.dto.DashboardDtos.HrDashboardResponse;
import com.hrcommunication.dto.ResignationDtos.ResignationResponse;
import com.hrcommunication.entity.ApprovalStage;
import com.hrcommunication.entity.Decision;
import com.hrcommunication.entity.ResignationStatus;
import com.hrcommunication.entity.RoleName;
import com.hrcommunication.repository.AnnouncementRepository;
import com.hrcommunication.repository.ApprovalHistoryRepository;
import com.hrcommunication.repository.EventRepository;
import com.hrcommunication.repository.ResignationRepository;
import com.hrcommunication.repository.UserRepository;
import com.hrcommunication.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DashboardService {

    private static final int PREVIEW_SIZE = 3;
    private static final int ACTIVITY_SIZE = 6;

    private final HolidayService holidayService;
    private final EventService eventService;
    private final AnnouncementService announcementService;
    private final DailyThoughtService thoughtService;
    private final ResignationService resignationService;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final AnnouncementRepository announcementRepository;
    private final ResignationRepository resignationRepository;
    private final ApprovalHistoryRepository historyRepository;

    public DashboardResponse getDashboard(CurrentUser user) {
        List<HolidayResponse> holidays = holidayService.findUpcoming();
        List<EventResponse> events = eventService.findUpcoming();
        List<AnnouncementResponse> announcements = announcementService.findActive();
        ResignationResponse resignation = resignationService.findOwn(user).stream().findFirst().orElse(null);
        long pendingTeamRequests = user.role() == RoleName.MANAGER
                ? resignationRepository.countByStatusAndEmployeeManagerId(ResignationStatus.PENDING_MANAGER, user.id())
                : 0;
        return new DashboardResponse(holidays.size(), events.size(), announcements.size(),
                preview(holidays), preview(events), preview(announcements),
                thoughtService.findToday().orElse(null), resignation, pendingTeamRequests);
    }

    public HrDashboardResponse getHrDashboard(CurrentUser user) {
        Map<ResignationStatus, Long> summary = new EnumMap<>(ResignationStatus.class);
        for (ResignationStatus status : ResignationStatus.values()) {
            summary.put(status, resignationRepository.countByStatus(status));
        }
        // Only what this administrator can decide now. Requests that still wait for a manager are in the summary.
        long pending = resignationRepository.countByStatusAndEmployeeIdNot(ResignationStatus.PENDING_HR, user.id());
        return new HrDashboardResponse(userRepository.countByActiveTrue(), eventService.findUpcoming().size(), pending,
                announcementService.findActive().size(), summary, recentActivity());
    }

    private List<ActivityItem> recentActivity() {
        Stream<ActivityItem> events = eventRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(e -> new ActivityItem("EVENT", "Event added: " + e.getTitle(), "/events", e.getCreatedAt()));
        Stream<ActivityItem> announcements = announcementRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(a -> new ActivityItem("ANNOUNCEMENT", "Announcement added: " + a.getTitle(), "/announcements",
                        a.getCreatedAt()));
        Stream<ActivityItem> decisions = historyRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(h -> new ActivityItem("RESIGNATION", "%s %s %s's resignation%s".formatted(
                        h.getApprover().getFullName(),
                        h.getDecision() == Decision.APPROVED ? "approved" : "rejected",
                        h.getResignation().getEmployee().getFullName(),
                        h.getStage() == ApprovalStage.MANAGER ? " (manager review)" : " (HR review)"),
                        "/resignation", h.getCreatedAt()));
        return Stream.of(events, announcements, decisions).flatMap(s -> s)
                .sorted(Comparator.comparing(ActivityItem::at).reversed())
                .limit(ACTIVITY_SIZE)
                .toList();
    }

    private static <T> List<T> preview(List<T> items) {
        return items.stream().limit(PREVIEW_SIZE).toList();
    }
}
