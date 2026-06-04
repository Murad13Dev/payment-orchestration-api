package com.payment.orchestration.observability.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.observability.DashboardMetricsService;
import com.payment.orchestration.observability.dto.DashboardMetricsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/metrics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('REPORT_VIEW')")
@Tag(name = "Observability", description = "Dashboard metrics and operational health")
public class MetricsController {

    private final DashboardMetricsService dashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "Aggregated dashboard metrics",
               description = "Today's payment counts, webhook health, active disputes, etc.")
    public ApiResponse<DashboardMetricsResponse> dashboard() {
        return ApiResponse.success(dashboardService.getDashboard());
    }
}
