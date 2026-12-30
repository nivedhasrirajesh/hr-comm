package com.hrcommunication.notification;

import com.hrcommunication.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

/** Sends a copy of each notification by email when MAIL_ENABLED is true. */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final AppProperties properties;

    /** Runs in the background after the commit, so a mail problem never breaks a request. */
    @Async
    @TransactionalEventListener
    public void send(EmailMessage message) {
        if (!properties.mail().enabled()) {
            return;
        }
        SimpleMailMessage[] mails = message.recipients().stream().map(recipient -> {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(properties.mail().from());
            mail.setTo(recipient);
            mail.setSubject(message.subject());
            mail.setText(message.body());
            return mail;
        }).toArray(SimpleMailMessage[]::new);
        try {
            mailSender.send(mails);
        } catch (MailException e) {
            log.warn("Could not send notification emails: {}", e.getMessage());
        }
    }
}
