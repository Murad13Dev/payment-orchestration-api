package com.payment.orchestration.observability.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.observability.DashboardMetricsService;
import com.payment.orchestration.observability.dto.DailyPaymentStats;
import com.payment.orchestration.observability.dto.DashboardMetricsResponse;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/metrics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('REPORT_VIEW')")
@Tag(name = "Observability", description = "Dashboard metrics and operational health")
public class MetricsController {

    private final DashboardMetricsService dashboardService;
    private final PaymentRepository       paymentRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Aggregated dashboard metrics")
    public ApiResponse<DashboardMetricsResponse> dashboard() {
        return ApiResponse.success(dashboardService.getDashboard());
    }

    @GetMapping("/daily-stats")
    @Operation(summary = "Daily payment counts for chart (last N days)",
               description = "Returns one entry per day with total/succeeded/failed counts.")
    public ApiResponse<List<DailyPaymentStats>> dailyStats(
            @RequestParam(defaultValue = "7") int days) {

        LocalDateTime from = LocalDate.now().minusDays(days - 1L).atStartOfDay();
        LocalDateTime to   = LocalDateTime.now();

        // Use safe boundary dates from findAllForAdmin
        var payments = paymentRepository
                .findAllForAdmin(null, null, null, from, to,
                        org.springframework.data.domain.PageRequest.of(0, 10_000))
                .getContent();

        // Group by date
        Map<LocalDate, List<com.payment.orchestration.payment.entity.Payment>> byDate =
                payments.stream()
                        .collect(Collectors.groupingBy(p -> p.getCreatedAt().toLocalDate()));

        // Build one entry per day in the range (fill missing days with zeros)
        List<DailyPaymentStats> result = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            var group = byDate.getOrDefault(date, List.of());
            long succeeded = group.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCEEDED).count();
            long failed    = group.stream().filter(p ->
                    p.getStatus() == PaymentStatus.FAILED || p.getStatus() == PaymentStatus.DECLINED).count();
            result.add(new DailyPaymentStats(date.toString(), group.size(), succeeded, failed));
        }
        return ApiResponse.success(result);
    }
}
