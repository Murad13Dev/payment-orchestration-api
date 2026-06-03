package com.payment.orchestration.observability.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Builder
public class DashboardMetricsResponse {

    private LocalDateTime        generatedAt;

    // Today's payment counts by status
    private Map<String, Long>    todayPaymentsByStatus;
    private Long                 todayTotalPayments;
    private Long                 todaySucceeded;
    private Double               todaySuccessRatePct;

    // Totals
    private Long                 totalPaymentsAllTime;

    // Operational health
    private Long                 pendingWebhooks;
    private Long                 deadLetterWebhooks;
    private Long                 activeDisputes;
    private Long                 openReconciliationMismatches;

    // Risk
    private Long                 processingPayments;
}
