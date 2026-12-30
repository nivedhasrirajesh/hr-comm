package com.hrcommunication.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hrcommunication.dto.ContentDtos.HolidayResponse;
import com.hrcommunication.service.HolidayService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** The approved HR information: hr-policies.json plus the published holidays from the database. */
@Component
public class KnowledgeBase {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    private static final int MAX_TOPICS = 2;
    private static final int MAX_HOLIDAYS = 5;

    private final List<PolicyTopic> policies;
    private final HolidayService holidayService;

    public KnowledgeBase(ObjectMapper objectMapper, HolidayService holidayService) throws IOException {
        this.holidayService = holidayService;
        try (InputStream file = new ClassPathResource("hr-policies.json").getInputStream()) {
            this.policies = objectMapper.readValue(file, new TypeReference<>() {
            });
        }
    }

    public List<PolicyTopic> allTopics() {
        List<PolicyTopic> topics = new ArrayList<>(policies);
        topics.add(holidayTopic());
        return topics;
    }

    /**
     * Finds the topics whose keywords occur in the question, best match first.
     * Longer keywords are tried first and then removed from the question. That way
     * "leave the company" counts for the resignation process and not for the leave policy.
     */
    public List<PolicyTopic> search(String question) {
        record Entry(String keyword, PolicyTopic topic) {
        }
        List<Entry> entries = allTopics().stream()
                .flatMap(topic -> topic.keywords().stream().map(keyword -> new Entry(keyword, topic)))
                .sorted(Comparator.comparingInt((Entry e) -> e.keyword().length()).reversed())
                .toList();

        String text = " " + question.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").strip() + " ";
        Map<PolicyTopic, Integer> scores = new LinkedHashMap<>();
        for (Entry entry : entries) {
            String word = " " + entry.keyword() + " ";
            if (text.contains(word)) {
                text = text.replace(word, " | ");
                scores.merge(entry.topic(), entry.keyword().split(" ").length, Integer::sum);
            }
        }
        return scores.entrySet().stream()
                .sorted(Map.Entry.<PolicyTopic, Integer>comparingByValue().reversed())
                .limit(MAX_TOPICS)
                .map(Map.Entry::getKey)
                .toList();
    }

    private PolicyTopic holidayTopic() {
        List<HolidayResponse> upcoming = holidayService.findUpcoming();
        String answer = upcoming.isEmpty()
                ? "There are no upcoming holidays in the published calendar."
                : "The next holidays are:\n" + upcoming.stream().limit(MAX_HOLIDAYS)
                        .map(h -> "- %s: %s (%s)".formatted(h.name(), DATE.format(h.date()),
                                h.type().name().toLowerCase(Locale.ROOT)))
                        .collect(Collectors.joining("\n"))
                        + "\nThe Calendar page shows the full calendar.";
        return new PolicyTopic("Holidays",
                List.of("holiday", "holidays", "public holiday", "public holidays", "holiday calendar", "office closed"),
                answer);
    }
}
