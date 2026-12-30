package com.hrcommunication.scheduler;

import com.hrcommunication.service.OffboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Looks once a minute, so access also ends when the server was switched off at midnight. */
@Component
@RequiredArgsConstructor
public class OffboardingScheduler {

    private final OffboardingService offboardingService;

    @Scheduled(cron = "5 * * * * *")
    public void endAccess() {
        offboardingService.endAccess(LocalDate.now());
    }
}
