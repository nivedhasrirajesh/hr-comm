package com.hrcommunication.notification;

import com.hrcommunication.dto.NotificationDtos.NotificationList;
import com.hrcommunication.dto.NotificationDtos.NotificationResponse;
import com.hrcommunication.entity.Notification;
import com.hrcommunication.entity.NotificationType;
import com.hrcommunication.entity.RoleName;
import com.hrcommunication.entity.User;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.repository.NotificationRepository;
import com.hrcommunication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public NotificationList findFor(Long userId) {
        List<NotificationResponse> items = notificationRepository.findTop30ByUserIdOrderByIdDesc(userId).stream()
                .map(n -> new NotificationResponse(n.getId(), n.getType(), n.getTitle(), n.getMessage(), n.getLink(),
                        n.isRead(), n.getCreatedAt()))
                .toList();
        return new NotificationList(notificationRepository.countByUserIdAndReadFalse(userId), items);
    }

    public void markRead(Long id, Long userId) {
        notificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("The notification"))
                .setRead(true);
    }

    public void markAllRead(Long userId) {
        notificationRepository.markAllRead(userId);
    }

    /** Tells every active user except the one who made the change. */
    public void notifyEveryone(Long exceptUserId, NotificationType type, String title, String message, String link) {
        List<User> recipients = userRepository.findByActiveTrue().stream()
                .filter(user -> !user.getId().equals(exceptUserId))
                .toList();
        send(recipients, type, title, message, link);
    }

    /** Tells every HR administrator except the given user, who may be null. */
    public void notifyHr(Long exceptUserId, NotificationType type, String title, String message, String link) {
        List<User> recipients = userRepository.findByActiveTrueAndRoleName(RoleName.HR_ADMIN).stream()
                .filter(user -> !user.getId().equals(exceptUserId))
                .toList();
        send(recipients, type, title, message, link);
    }

    public void notifyUser(User user, NotificationType type, String title, String message, String link) {
        send(List.of(user), type, title, message, link);
    }

    /** Private notes are only announced inside the portal and never by email. */
    public void remindUser(User user, String title, String message, String link) {
        save(List.of(user), NotificationType.REMINDER, title, message, link);
    }

    private void send(Collection<User> recipients, NotificationType type, String title, String message, String link) {
        if (recipients.isEmpty()) {
            return;
        }
        save(recipients, type, title, message, link);
        List<String> emails = recipients.stream().map(User::getEmail).toList();
        eventPublisher.publishEvent(new EmailMessage(emails, "HR Communication: " + title, message));
    }

    private void save(Collection<User> recipients, NotificationType type, String title, String message, String link) {
        notificationRepository.saveAll(recipients.stream().map(user -> {
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setType(type);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setLink(link);
            return notification;
        }).toList());
    }
}
