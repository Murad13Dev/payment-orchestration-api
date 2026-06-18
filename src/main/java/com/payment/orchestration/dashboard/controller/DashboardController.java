package com.payment.orchestration.dashboard.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.dashboard.dto.DashboardLayoutResponse;
import com.payment.orchestration.dashboard.dto.DashboardStatsResponse;
import com.payment.orchestration.dashboard.dto.SaveDashboardLayoutRequest;
import com.payment.orchestration.dashboard.service.DashboardLayoutService;
import com.payment.orchestration.dashboard.service.DashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService       dashboardService;
    private final DashboardLayoutService layoutService;

    /** Real configuration / setup-health summary (counters, warnings, recent activity). */
    @GetMapping("/stats")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getStats()));
    }

    /** Alias of /stats — the documented dashboard summary endpoint. */
    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getStats()));
    }

    /** Current admin's saved layout, or {@code null} layout when none is saved (use system default). */
    @GetMapping("/layout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DashboardLayoutResponse>> getLayout(
            @AuthenticationPrincipal AdminPrincipal principal) {
        JsonNode layout = layoutService.getLayout(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new DashboardLayoutResponse(layout)));
    }

    /** Saves the current admin's layout. */
    @PutMapping("/layout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DashboardLayoutResponse>> saveLayout(
            @AuthenticationPrincipal AdminPrincipal principal,
            @Valid @RequestBody SaveDashboardLayoutRequest request) {
        JsonNode saved = layoutService.saveLayout(principal.getId(), request.layout());
        return ResponseEntity.ok(ApiResponse.success(new DashboardLayoutResponse(saved), "Layout saved"));
    }

    /** Resets the current admin's layout to the system default (removes the saved layout). */
    @PostMapping("/layout/reset")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DashboardLayoutResponse>> resetLayout(
            @AuthenticationPrincipal AdminPrincipal principal) {
        layoutService.resetLayout(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(new DashboardLayoutResponse(null), "Layout reset to default"));
    }
}
