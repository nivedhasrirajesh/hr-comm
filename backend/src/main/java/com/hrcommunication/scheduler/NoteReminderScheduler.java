package com.hrcommunication.scheduler;

import com.hrcommunication.service.CalendarNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Looks once a minute for calendar notes that need a reminder. */
@Component
@RequiredArgsConstructor
public class NoteReminderScheduler {

    private final CalendarNoteService noteService;

    @Scheduled(cron = "30 * * * * *")
    public void sendReminders() {
        noteService.sendReminders(LocalDateTime.now());
    }
}
