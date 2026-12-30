package com.hrcommunication.service;

import com.hrcommunication.dto.ResignationDtos.DecisionRequest;
import com.hrcommunication.dto.ResignationDtos.ResignationRequest;
import com.hrcommunication.dto.ResignationDtos.ResignationResponse;
import com.hrcommunication.entity.ApprovalHistory;
import com.hrcommunication.entity.ApprovalStage;
import com.hrcommunication.entity.Decision;
import com.hrcommunication.entity.NotificationType;
import com.hrcommunication.entity.Resignation;
import com.hrcommunication.entity.ResignationStatus;
import com.hrcommunication.entity.RoleName;
import com.hrcommunication.entity.User;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.ResignationMapper;
import com.hrcommunication.notification.NotificationService;
import com.hrcommunication.repository.ApprovalHistoryRepository;
import com.hrcommunication.repository.ResignationRepository;
import com.hrcommunication.repository.UserRepository;
import com.hrcommunication.security.CurrentUser;
import com.hrcommunication.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * The resignation workflow:
 * PENDING_MANAGER -> PENDING_HR -> APPROVED, and REJECTED from either review.
 * A person without a manager and an HR administrator start at PENDING_HR.
 * Nobody can decide about their own request, so another HR administrator reviews the one of a colleague.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ResignationService {

    private static final String LINK = "/resignation";
    private static final String OWN_LINK = "/resignation?view=own";

    private final ResignationRepository resignationRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<ResignationResponse> findOwn(CurrentUser user) {
        return resignationRepository.findByEmployeeIdOrderByIdDesc(user.id()).stream()
                .map(r -> ResignationMapper.toResponse(r, false)).toList();
    }

    /** Employees see their own requests, managers those of their team, and HR sees all. */
    @Transactional(readOnly = true)
    public List<ResignationResponse> findFor(CurrentUser user) {
        List<Resignation> resignations = switch (user.role()) {
            case EMPLOYEE -> resignationRepository.findByEmployeeIdOrderByIdDesc(user.id());
            case MANAGER -> resignationRepository.findByEmployeeManagerIdOrderByIdDesc(user.id());
            case HR_ADMIN -> resignationRepository.findAllByOrderByIdDesc();
        };
        return resignations.stream().map(r -> ResignationMapper.toResponse(r, canDecide(r, user))).toList();
    }

    public ResignationResponse submit(ResignationRequest request, CurrentUser currentUser) {
        if (request.resignationDate().isBefore(LocalDate.now())) {
            throw ApiException.invalidField("resignationDate", "The resignation date cannot be in the past");
        }
        if (!request.lastWorkingDay().isAfter(request.resignationDate())) {
            throw ApiException.invalidField("lastWorkingDay", "The last working day must be after the resignation date");
        }
        User employee = userRepository.findByIdForUpdate(currentUser.id())
                .orElseThrow(() -> ApiException.notFound("The employee"));
        List<ResignationStatus> open =
                Arrays.stream(ResignationStatus.values()).filter(ResignationStatus::isOpen).toList();
        // An approved request from the past belongs to somebody who came back, so it does not count.
        if (resignationRepository.existsByEmployeeIdAndStatusIn(employee.getId(), open)
                || resignationRepository.existsByEmployeeIdAndStatusAndLastWorkingDayGreaterThanEqual(
                        employee.getId(), ResignationStatus.APPROVED, LocalDate.now())) {
            throw ApiException.conflict("You already have a resignation request that is open or approved.");
        }

        boolean managerCanReview = employee.getManager() != null && employee.getManager().isActive();
        User manager = managerCanReview && !currentUser.isHrAdmin() ? employee.getManager() : null;
        if (currentUser.isHrAdmin() && !userRepository.existsByActiveTrueAndRoleNameAndIdNot(
                RoleName.HR_ADMIN, employee.getId())) {
            throw ApiException.conflict("Another HR administrator has to review your request, but there is none. "
                    + "Add one on the Employees page first.");
        }
        Resignation resignation = new Resignation();
        resignation.setEmployee(employee);
        resignation.setReason(request.reason().strip());
        resignation.setResignationDate(request.resignationDate());
        resignation.setLastWorkingDay(request.lastWorkingDay());
        resignation.setStatus(manager == null ? ResignationStatus.PENDING_HR : ResignationStatus.PENDING_MANAGER);
        resignationRepository.save(resignation);

        String message = employee.getFullName() + " submitted a resignation request.";
        if (manager == null) {
            notificationService.notifyHr(employee.getId(), NotificationType.RESIGNATION, "Resignation to review",
                    message, LINK);
        } else {
            notificationService.notifyUser(manager, NotificationType.RESIGNATION, "Resignation to review", message, LINK);
        }
        return ResignationMapper.toResponse(resignation, false);
    }

    public ResignationResponse decide(DecisionRequest request, Decision decision, CurrentUser currentUser) {
        Resignation resignation = resignationRepository.findByIdForUpdate(request.resignationId())
                .filter(r -> currentUser.isHrAdmin() || isManagedBy(r, currentUser.id()))
                .orElseThrow(() -> ApiException.notFound("The resignation request"));
        if (!canDecide(resignation, currentUser)) {
            throw ApiException.conflict("This request is not waiting for your review.");
        }
        String comments = Texts.emptyToNull(request.comments());
        if (decision == Decision.REJECTED && comments == null) {
            throw ApiException.invalidField("comments", "Enter a comment that explains the rejection");
        }

        ApprovalStage stage = resignation.getStatus() == ResignationStatus.PENDING_MANAGER
                ? ApprovalStage.MANAGER : ApprovalStage.HR;
        ApprovalHistory entry = new ApprovalHistory();
        entry.setResignation(resignation);
        entry.setApprover(userRepository.getReferenceById(currentUser.id()));
        entry.setStage(stage);
        entry.setDecision(decision);
        entry.setComments(comments);
        resignation.getHistory().add(historyRepository.save(entry));
        resignation.setStatus(nextStatus(stage, decision));

        notifyAboutDecision(resignation, stage, decision);
        return ResignationMapper.toResponse(resignation, canDecide(resignation, currentUser));
    }

    /** Called when an employee no longer has an active manager, so that a waiting request does not get stuck. */
    public void moveToHrReview(User employee) {
        resignationRepository.findByEmployeeIdAndStatus(employee.getId(), ResignationStatus.PENDING_MANAGER)
                .forEach(resignation -> {
                    resignation.setStatus(ResignationStatus.PENDING_HR);
                    notificationService.notifyHr(employee.getId(), NotificationType.RESIGNATION, "Resignation to review",
                            employee.getFullName() + "'s request needs HR review because there is no active manager.", LINK);
                });
    }

    private ResignationStatus nextStatus(ApprovalStage stage, Decision decision) {
        if (decision == Decision.REJECTED) {
            return ResignationStatus.REJECTED;
        }
        return stage == ApprovalStage.MANAGER ? ResignationStatus.PENDING_HR : ResignationStatus.APPROVED;
    }

    private boolean canDecide(Resignation resignation, CurrentUser user) {
        if (resignation.getEmployee().getId().equals(user.id())) {
            return false;
        }
        return switch (user.role()) {
            case EMPLOYEE -> false;
            case MANAGER -> resignation.getStatus() == ResignationStatus.PENDING_MANAGER
                    && isManagedBy(resignation, user.id());
            case HR_ADMIN -> resignation.getStatus() == ResignationStatus.PENDING_HR;
        };
    }

    private boolean isManagedBy(Resignation resignation, Long userId) {
        User manager = resignation.getEmployee().getManager();
        return manager != null && manager.getId().equals(userId);
    }

    private void notifyAboutDecision(Resignation resignation, ApprovalStage stage, Decision decision) {
        User employee = resignation.getEmployee();
        String reviewer = stage == ApprovalStage.MANAGER ? "your manager" : "HR";
        String result = decision == Decision.APPROVED ? "approved" : "rejected";
        notificationService.notifyUser(employee, NotificationType.RESIGNATION, "Resignation " + result,
                "Your resignation request was %s by %s.".formatted(result, reviewer), OWN_LINK);

        if (stage == ApprovalStage.HR && employee.getManager() != null) {
            notificationService.notifyUser(employee.getManager(), NotificationType.RESIGNATION,
                    "Resignation " + result,
                    "%s's resignation request was %s by HR.".formatted(employee.getFullName(), result), LINK);
        } else if (stage == ApprovalStage.MANAGER && decision == Decision.APPROVED) {
            notificationService.notifyHr(employee.getId(), NotificationType.RESIGNATION, "Resignation to review",
                    employee.getFullName() + "'s request was approved by their manager and needs HR review.", LINK);
        }
    }
}
