package com.hrcommunication.notification;

import java.util.List;

/** Published by NotificationService and sent by EmailService after the database commit. */
public record EmailMessage(List<String> recipients, String subject, String body) {
}
