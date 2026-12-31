package com.hrcommunication.mapper;

import com.hrcommunication.dto.UserDtos.UserResponse;
import com.hrcommunication.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return toResponse(user, null, null);
    }

    public static UserResponse toResponse(User user, LocalDateTime resetRequestedAt, LocalDate lastWorkingDay) {
        User manager = user.getManager();
        return new UserResponse(user.getId(), user.getEmployeeCode(), user.getFullName(), user.getEmail(),
                user.getDesignation(), user.getJoiningDate(), user.getRole().getName(),
                user.getDepartment().getId(), user.getDepartment().getName(),
                manager == null ? null : manager.getId(), manager == null ? null : manager.getFullName(),
                user.isActive(), resetRequestedAt, lastWorkingDay);
    }
}
