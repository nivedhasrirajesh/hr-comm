package com.hrcommunication.service;

import com.hrcommunication.dto.AuthDtos.ChangePasswordRequest;
import com.hrcommunication.dto.AuthDtos.LoginRequest;
import com.hrcommunication.dto.AuthDtos.LoginResponse;
import com.hrcommunication.dto.UserDtos.UserResponse;
import com.hrcommunication.entity.NotificationType;
import com.hrcommunication.entity.PasswordResetRequest;
import com.hrcommunication.entity.User;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.UserMapper;
import com.hrcommunication.notification.NotificationService;
import com.hrcommunication.repository.NotificationRepository;
import com.hrcommunication.repository.PasswordResetRequestRepository;
import com.hrcommunication.repository.UserRepository;
import com.hrcommunication.security.JwtService;
import com.hrcommunication.util.Texts;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordResetRequestRepository resetRequestRepository;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    /** Compared when no user matches, so the answer takes equally long and does not reveal who has an account. */
    private final String unusedHash;

    public AuthService(UserRepository userRepository, NotificationRepository notificationRepository,
                       PasswordResetRequestRepository resetRequestRepository, NotificationService notificationService,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.resetRequestRepository = resetRequestRepository;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.unusedHash = passwordEncoder.encode("no-such-user");
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Optional<User> user = findByIdentifier(request.identifier());
        String hash = user.map(User::getPasswordHash).orElse(unusedHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);
        if (user.isEmpty() || !passwordMatches || !user.get().isActive()) {
            throw ApiException.unauthorized("The employee ID, email or password is not correct.");
        }
        // Whoever can sign in no longer needs a new password.
        resetRequestRepository.deleteByUserId(user.get().getId());
        return new LoginResponse(jwtService.createToken(user.get()), UserMapper.toResponse(user.get()));
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        return UserMapper.toResponse(getUser(userId));
    }

    /** Asks HR to reset the password. The caller never learns whether the account exists. */
    @Transactional
    public void requestPasswordReset(String identifier) {
        findByIdentifier(identifier).filter(User::isActive).ifPresent(user -> {
            userRepository.findByIdForUpdate(user.getId());
            if (!resetRequestRepository.existsByUserId(user.getId())) {
                PasswordResetRequest request = new PasswordResetRequest();
                request.setUser(user);
                resetRequestRepository.save(request);
            }
            String message = "%s (%s) asked for a password reset. Check who is asking before you set a new password."
                    .formatted(user.getFullName(), user.getEmployeeCode());
            if (!notificationRepository.existsByTypeAndMessageAndReadFalse(NotificationType.ACCOUNT, message)) {
                notificationService.notifyHr(user.getId(), NotificationType.ACCOUNT, "Password reset request",
                        message, "/admin/employees");
            }
        });
    }

    /** Changes the password and cancels every token issued before. */
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = getUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw ApiException.invalidField("currentPassword", "The current password is not correct");
        }
        Texts.checkPassword("newPassword", request.newPassword());
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
    }

    private User getUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> ApiException.notFound("The user"));
    }

    private Optional<User> findByIdentifier(String identifier) {
        String value = identifier.strip();
        return userRepository.findByEmailOrEmployeeCode(value.toLowerCase(Locale.ROOT), value.toUpperCase(Locale.ROOT));
    }
}
