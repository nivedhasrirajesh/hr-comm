package com.hrcommunication.service;

import com.hrcommunication.dto.ContentDtos.EventRequest;
import com.hrcommunication.dto.ContentDtos.EventResponse;
import com.hrcommunication.entity.Event;
import com.hrcommunication.entity.NotificationType;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.ContentMapper;
import com.hrcommunication.notification.NotificationService;
import com.hrcommunication.repository.EventRepository;
import com.hrcommunication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
@RequiredArgsConstructor
public class EventService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", Locale.ENGLISH);

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /** HR also sees finished events. Everyone else sees current and upcoming events. */
    @Transactional(readOnly = true)
    public List<EventResponse> findAll(boolean includeFinished) {
        return includeFinished
                ? eventRepository.findAllByOrderByStartAtDesc().stream().map(ContentMapper::toResponse).toList()
                : findUpcoming();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findUpcoming() {
        return eventRepository.findByEndAtAfterOrderByStartAt(LocalDateTime.now()).stream()
                .map(ContentMapper::toResponse).toList();
    }

    public EventResponse create(EventRequest request, Long userId) {
        Event event = new Event();
        event.setCreatedBy(userRepository.getReferenceById(userId));
        applyRequest(event, request);
        eventRepository.save(event);
        notificationService.notifyEveryone(userId, NotificationType.EVENT, "New event",
                "%s on %s at %s".formatted(event.getTitle(), DATE.format(event.getStartAt()), event.getVenue()),
                "/events");
        return ContentMapper.toResponse(event);
    }

    public EventResponse update(Long id, EventRequest request) {
        Event event = get(id);
        applyRequest(event, request);
        return ContentMapper.toResponse(event);
    }

    public void delete(Long id) {
        eventRepository.delete(get(id));
    }

    private void applyRequest(Event event, EventRequest request) {
        if (!request.endAt().isAfter(request.startAt())) {
            throw ApiException.invalidField("endAt", "The end must be after the start");
        }
        // Texts of older events can still be corrected as long as the dates stay the same.
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        if (!request.startAt().equals(event.getStartAt()) && request.startAt().isBefore(now)) {
            throw ApiException.invalidField("startAt", "The start cannot be in the past");
        }
        if (!request.endAt().equals(event.getEndAt()) && request.endAt().isBefore(now)) {
            throw ApiException.invalidField("endAt", "The end cannot be in the past");
        }
        event.setTitle(request.title().strip());
        event.setDescription(request.description().strip());
        event.setVenue(request.venue().strip());
        event.setStartAt(request.startAt());
        event.setEndAt(request.endAt());
    }

    private Event get(Long id) {
        return eventRepository.findById(id).orElseThrow(() -> ApiException.notFound("The event"));
    }
}
