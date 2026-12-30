package com.hrcommunication.service;

import com.hrcommunication.entity.NotificationType;
import com.hrcommunication.entity.Offboarding;
import com.hrcommunication.entity.Resignation;
import com.hrcommunication.entity.RoleName;
import com.hrcommunication.entity.User;
import com.hrcommunication.notification.NotificationService;
import com.hrcommunication.repository.OffboardingRepository;
import com.hrcommunication.repository.ResignationRepository;
import com.hrcommunication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Ends the access of people who left. The account and its history are kept. */
@Service
@Transactional
@RequiredArgsConstructor
public class OffboardingService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    private final ResignationRepository resignationRepository;
    private final OffboardingRepository offboardingRepository;
    private final UserRepository userRepository;
    private final ResignationService resignationService;
    private final NotificationService notificationService;

    /** Called by the scheduler. Access ends on the day after the last working day. */
    public void endAccess(LocalDate today) {
        for (Resignation resignation : resignationRepository.findWithAccessToEnd(today)) {
            User person = resignation.getEmployee();
            if (person.isActive() && isOnlyHrAdministrator(person)) {
                // Somebody has to be able to manage the portal. This is tried again until there is a second one.
                continue;
            }
            Offboarding offboarding = new Offboarding();
            offboarding.setResignation(resignation);
            offboardingRepository.save(offboarding);
            if (person.isActive()) {
                person.setActive(false);
                tellHr(person, resignation.getLastWorkingDay());
            }
        }
    }

    private void tellHr(User person, LocalDate lastWorkingDay) {
        String message = "%s's last working day was %s. The account can no longer sign in, and its records are kept."
                .formatted(person.getFullName(), lastWorkingDay.format(DAY));
        List<User> team = userRepository.findByActiveTrueAndManagerId(person.getId());
        if (!team.isEmpty()) {
            message += " Please choose a new manager for the team (%d).".formatted(team.size());
            team.forEach(resignationService::moveToHrReview);
        }
        notificationService.notifyHr(person.getId(), NotificationType.ACCOUNT, "Access ended", message,
                "/admin/employees");
    }

    private boolean isOnlyHrAdministrator(User person) {
        return person.getRole().getName() == RoleName.HR_ADMIN
                && !userRepository.existsByActiveTrueAndRoleNameAndIdNot(RoleName.HR_ADMIN, person.getId());
    }
}
