package com.hrcommunication.controller;

import com.hrcommunication.dto.UserDtos.DepartmentResponse;
import com.hrcommunication.dto.UserDtos.RoleResponse;
import com.hrcommunication.dto.UserDtos.UserRequest;
import com.hrcommunication.dto.UserDtos.UserResponse;
import com.hrcommunication.security.CurrentUser;
import com.hrcommunication.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Employees and roles")
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('HR_ADMIN')")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @PutMapping("/users/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest request,
                               @AuthenticationPrincipal CurrentUser user) {
        return userService.update(id, request, user.id());
    }

    @GetMapping("/roles")
    public List<RoleResponse> findRoles() {
        return userService.findRoles();
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> findDepartments() {
        return userService.findDepartments();
    }
}
