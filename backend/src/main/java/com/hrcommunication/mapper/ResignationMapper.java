package com.hrcommunication.mapper;

import com.hrcommunication.dto.ResignationDtos.HistoryResponse;
import com.hrcommunication.dto.ResignationDtos.ResignationResponse;
import com.hrcommunication.entity.Resignation;
import com.hrcommunication.entity.User;

public final class ResignationMapper {

    private ResignationMapper() {
    }

    public static ResignationResponse toResponse(Resignation resignation, boolean canDecide) {
        User employee = resignation.getEmployee();
        User manager = employee.getManager();
        return new ResignationResponse(resignation.getId(), employee.getId(), employee.getEmployeeCode(),
                employee.getFullName(), employee.getDesignation(), employee.getDepartment().getName(),
                manager == null ? null : manager.getFullName(), resignation.getReason(),
                resignation.getResignationDate(), resignation.getLastWorkingDay(), resignation.getStatus(),
                resignation.getCreatedAt(), canDecide,
                resignation.getHistory().stream()
                        .map(h -> new HistoryResponse(h.getStage(), h.getDecision(), h.getApprover().getFullName(),
                                h.getComments(), h.getCreatedAt()))
                        .toList());
    }
}
