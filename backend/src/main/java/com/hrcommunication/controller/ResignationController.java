package com.hrcommunication.controller;

import com.hrcommunication.dto.ResignationDtos.DecisionRequest;
import com.hrcommunication.dto.ResignationDtos.ResignationRequest;
import com.hrcommunication.dto.ResignationDtos.ResignationResponse;
import com.hrcommunication.entity.Decision;
import com.hrcommunication.security.CurrentUser;
import com.hrcommunication.service.ResignationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Resignations")
@RestController
@RequestMapping("/api/resignation")
@RequiredArgsConstructor
public class ResignationController {

    private final ResignationService resignationService;

    @Operation(summary = "Own requests (employee), team requests (manager) or all requests (HR)",
            description = "With own=true, everyone gets the requests that they submitted themselves.")
    @GetMapping
    public List<ResignationResponse> find(@RequestParam(defaultValue = "false") boolean own,
                                          @AuthenticationPrincipal CurrentUser user) {
        return own ? resignationService.findOwn(user) : resignationService.findFor(user);
    }

    @Operation(summary = "Submit your own resignation")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResignationResponse submit(@Valid @RequestBody ResignationRequest request,
                                      @AuthenticationPrincipal CurrentUser user) {
        return resignationService.submit(request, user);
    }

    @Operation(summary = "Approve the current review step")
    @PutMapping("/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public ResignationResponse approve(@Valid @RequestBody DecisionRequest request,
                                       @AuthenticationPrincipal CurrentUser user) {
        return resignationService.decide(request, Decision.APPROVED, user);
    }

    @Operation(summary = "Reject the request. Comments are required")
    @PutMapping("/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'HR_ADMIN')")
    public ResignationResponse reject(@Valid @RequestBody DecisionRequest request,
                                      @AuthenticationPrincipal CurrentUser user) {
        return resignationService.decide(request, Decision.REJECTED, user);
    }
}
