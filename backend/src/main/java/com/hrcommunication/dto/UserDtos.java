package com.hrcommunication.dto;

import com.hrcommunication.entity.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class UserDtos {

    private UserDtos() {
    }

    /** Used to create and to update. The password is required for a new user and optional in an update. */
    public record UserRequest(
            @NotBlank(message = "Enter an employee ID")
            @Pattern(regexp = "\\s*[A-Za-z0-9-]{3,20}\\s*", message = "Use 3 to 20 letters, digits or hyphens")
            String employeeCode,
            @NotBlank(message = "Enter the full name") @Size(max = 100, message = "Use at most 100 characters")
            String fullName,
            @NotBlank(message = "Enter an email address") @Email(message = "Enter a valid email address")
            @Size(max = 150, message = "Use at most 150 characters")
            String email,
            @NotBlank(message = "Enter a job title") @Size(max = 100, message = "Use at most 100 characters")
            String designation,
            @NotNull(message = "Choose a joining date") LocalDate joiningDate,
            @NotNull(message = "Choose a role") RoleName role,
            @NotNull(message = "Choose a department") Long departmentId,
            Long managerId,
            @NotNull(message = "Choose a status") Boolean active,
            String password) {
    }

    /** The last two values are only filled in the employee list of HR. */
    public record UserResponse(Long id, String employeeCode, String fullName, String email, String designation,
                               LocalDate joiningDate, RoleName role, Long departmentId, String departmentName,
                               Long managerId, String managerName, boolean active,
                               LocalDateTime resetRequestedAt, LocalDate lastWorkingDay) {
    }

    public record DepartmentResponse(Long id, String name) {
    }

    public record RoleResponse(RoleName name, String description) {
    }
}
