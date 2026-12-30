package com.hrcommunication.scheduler;

import com.hrcommunication.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Notifies employees when a scheduled announcement reaches its start date. */
@Component
@RequiredArgsConstructor
public class AnnouncementScheduler {

    private final AnnouncementService announcementService;

    @EventListener(ApplicationReadyEvent.class)
    @Scheduled(cron = "0 1 * * * *")
    public void notifyStartedAnnouncements() {
        announcementService.notifyStarted();
    }
}
