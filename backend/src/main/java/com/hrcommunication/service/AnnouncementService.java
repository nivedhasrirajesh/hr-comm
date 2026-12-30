package com.hrcommunication.service;

import com.hrcommunication.dto.ContentDtos.AnnouncementRequest;
import com.hrcommunication.dto.ContentDtos.AnnouncementResponse;
import com.hrcommunication.entity.Announcement;
import com.hrcommunication.entity.NotificationType;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.ContentMapper;
import com.hrcommunication.notification.NotificationService;
import com.hrcommunication.repository.AnnouncementRepository;
import com.hrcommunication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /** HR also sees scheduled and expired announcements. Everyone else sees active ones. */
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> findAll(boolean includeInactive) {
        return includeInactive
                ? announcementRepository.findAllByOrderByStartDateDescIdDesc().stream()
                        .map(ContentMapper::toResponse).toList()
                : findActive();
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> findActive() {
        return announcementRepository.findActiveOn(LocalDate.now()).stream().map(ContentMapper::toResponse).toList();
    }

    public AnnouncementResponse create(AnnouncementRequest request, Long userId) {
        Announcement announcement = new Announcement();
        announcement.setCreatedBy(userRepository.getReferenceById(userId));
        applyRequest(announcement, request);
        announcementRepository.save(announcement);
        notifyIfStarted(announcement);
        return ContentMapper.toResponse(announcement);
    }

    public AnnouncementResponse update(Long id, AnnouncementRequest request) {
        Announcement announcement = get(id);
        applyRequest(announcement, request);
        notifyIfStarted(announcement);
        return ContentMapper.toResponse(announcement);
    }

    public void delete(Long id) {
        announcementRepository.delete(get(id));
    }

    /** Called by the scheduler for announcements that were written in advance. */
    public void notifyStarted() {
        announcementRepository.findWaitingForNotification(LocalDate.now()).forEach(this::notifyIfStarted);
    }

    private void notifyIfStarted(Announcement announcement) {
        LocalDate today = LocalDate.now();
        boolean active = !announcement.getStartDate().isAfter(today) && !announcement.getEndDate().isBefore(today);
        if (active && !announcement.isNotified()) {
            announcement.setNotified(true);
            notificationService.notifyEveryone(announcement.getCreatedBy().getId(), NotificationType.ANNOUNCEMENT,
                    "New announcement", announcement.getTitle(), "/announcements");
        }
    }

    private void applyRequest(Announcement announcement, AnnouncementRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw ApiException.invalidField("endDate", "The last day cannot be before the first day");
        }
        // Texts of older announcements can still be corrected as long as the dates stay the same.
        LocalDate today = LocalDate.now();
        if (!request.startDate().equals(announcement.getStartDate()) && request.startDate().isBefore(today)) {
            throw ApiException.invalidField("startDate", "The first day cannot be in the past");
        }
        if (!request.endDate().equals(announcement.getEndDate()) && request.endDate().isBefore(today)) {
            throw ApiException.invalidField("endDate", "The last day cannot be in the past");
        }
        announcement.setTitle(request.title().strip());
        announcement.setContent(request.content().strip());
        announcement.setStartDate(request.startDate());
        announcement.setEndDate(request.endDate());
    }

    private Announcement get(Long id) {
        return announcementRepository.findById(id).orElseThrow(() -> ApiException.notFound("The announcement"));
    }
}
