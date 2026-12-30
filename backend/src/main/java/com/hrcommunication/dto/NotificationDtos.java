package com.hrcommunication.dto;

import com.hrcommunication.entity.NotificationType;

import java.time.LocalDateTime;
import java.util.List;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationResponse(Long id, NotificationType type, String title, String message, String link,
                                       boolean read, LocalDateTime createdAt) {
    }

    public record NotificationList(long unreadCount, List<NotificationResponse> items) {
    }
}
