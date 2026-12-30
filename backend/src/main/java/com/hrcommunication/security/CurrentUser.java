package com.hrcommunication.security;

import com.hrcommunication.entity.RoleName;

import java.security.Principal;

/** The signed-in user. Controllers receive it with @AuthenticationPrincipal. */
public record CurrentUser(Long id, String employeeCode, RoleName role) implements Principal {

    @Override
    public String getName() {
        return employeeCode;
    }

    public boolean isHrAdmin() {
        return role == RoleName.HR_ADMIN;
    }
}
