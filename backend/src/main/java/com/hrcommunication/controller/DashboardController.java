package com.hrcommunication.controller;

import com.hrcommunication.dto.DashboardDtos.DashboardResponse;
import com.hrcommunication.dto.DashboardDtos.HrDashboardResponse;
import com.hrcommunication.security.CurrentUser;
import com.hrcommunication.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboards")
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse get(@AuthenticationPrincipal CurrentUser user) {
        return dashboardService.getDashboard(user);
    }

    @GetMapping("/hr")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public HrDashboardResponse getHr(@AuthenticationPrincipal CurrentUser user) {
        return dashboardService.getHrDashboard(user);
    }
}
