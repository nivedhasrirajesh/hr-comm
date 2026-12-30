package com.hrcommunication.mapper;

import com.hrcommunication.dto.UserDtos.UserResponse;
import com.hrcommunication.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        User manager = user.getManager();
        return new UserResponse(user.getId(), user.getEmployeeCode(), user.getFullName(), user.getEmail(),
                user.getDesignation(), user.getJoiningDate(), user.getRole().getName(),
                user.getDepartment().getId(), user.getDepartment().getName(),
                manager == null ? null : manager.getId(), manager == null ? null : manager.getFullName(),
                user.isActive());
    }
}
