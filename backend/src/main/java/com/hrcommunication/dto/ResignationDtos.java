package com.hrcommunication.dto;

import com.hrcommunication.entity.ApprovalStage;
import com.hrcommunication.entity.Decision;
import com.hrcommunication.entity.ResignationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ResignationDtos {

    private ResignationDtos() {
    }

    public record ResignationRequest(
            @NotBlank(message = "Enter a reason") @Size(max = 2000, message = "Use at most 2000 characters")
            String reason,
            @NotNull(message = "Choose a resignation date") LocalDate resignationDate,
            @NotNull(message = "Choose a last working day") LocalDate lastWorkingDay) {
    }

    /** Body of both the approve and the reject call. Comments are required to reject. */
    public record DecisionRequest(
            @NotNull(message = "Choose a resignation request") Long resignationId,
            @Size(max = 1000, message = "Use at most 1000 characters") String comments) {
    }

    public record HistoryResponse(ApprovalStage stage, Decision decision, String approverName, String comments,
                                  LocalDateTime decidedAt) {
    }

    /** canDecide tells the web app whether the signed-in user may approve or reject right now. */
    public record ResignationResponse(Long id, Long employeeId, String employeeCode, String employeeName,
                                      String designation, String departmentName, String managerName, String reason,
                                      LocalDate resignationDate, LocalDate lastWorkingDay, ResignationStatus status,
                                      LocalDateTime submittedAt, boolean canDecide, List<HistoryResponse> history) {
    }
}
