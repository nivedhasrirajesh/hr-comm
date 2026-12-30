package com.hrcommunication.controller;

import com.hrcommunication.dto.AuthDtos.ChangePasswordRequest;
import com.hrcommunication.dto.AuthDtos.ForgotPasswordRequest;
import com.hrcommunication.dto.AuthDtos.LoginRequest;
import com.hrcommunication.dto.AuthDtos.LoginResponse;
import com.hrcommunication.dto.AuthDtos.MessageResponse;
import com.hrcommunication.dto.UserDtos.UserResponse;
import com.hrcommunication.security.CurrentUser;
import com.hrcommunication.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Sign in with an employee ID or email")
    @SecurityRequirements
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Ask HR to reset a forgotten password")
    @SecurityRequirements
    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request.identifier());
        return new MessageResponse("If the account exists, the HR team has received your request.");
    }

    @Operation(summary = "Get the signed-in user")
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal CurrentUser user) {
        return authService.getProfile(user.id());
    }

    @Operation(summary = "Change your own password")
    @PutMapping("/password")
    public MessageResponse changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                          @AuthenticationPrincipal CurrentUser user) {
        authService.changePassword(user.id(), request);
        return new MessageResponse("Your password was changed. Please sign in again.");
    }
}
