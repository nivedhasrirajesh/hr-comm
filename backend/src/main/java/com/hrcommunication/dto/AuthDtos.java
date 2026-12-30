package com.hrcommunication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Enter your employee ID or email") @Size(max = 150, message = "This value is too long")
            String identifier,
            @NotBlank(message = "Enter your password") @Size(max = 72, message = "This value is too long")
            String password) {
    }

    public record LoginResponse(String token, UserDtos.UserResponse user) {
    }

    public record ForgotPasswordRequest(
            @NotBlank(message = "Enter your employee ID or email") @Size(max = 150, message = "This value is too long")
            String identifier) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "Enter your current password") String currentPassword,
            @NotBlank(message = "Enter a new password") String newPassword) {
    }

    public record MessageResponse(String message) {
    }
}
