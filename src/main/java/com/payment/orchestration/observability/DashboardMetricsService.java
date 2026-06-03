package com.payment.orchestration.observability;

import com.payment.orchestration.dispute.repository.DisputeRepository;
import com.payment.orchestration.observability.dto.DashboardMetricsResponse;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.reconciliation.repository.ReconciliationItemRepository;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardMetricsService {

    private final PaymentRepository              paymentRepository;
    private final MerchantWebhookEventRepository webhookRepository;
    private final DisputeRepository              disputeRepository;
    private final ReconciliationItemRepository   reconItemRepository;

    @Transactional(readOnly = true)
    public DashboardMetricsResponse getDashboard() {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();

        // Today's payments by status
        Map<String, Long> todayByStatus = new HashMap<>();
        paymentRepository.countByStatusSince(dayStart)
                .forEach(row -> todayByStatus.put(
                        ((PaymentStatus) row[0]).name(), (Long) row[1]));

        long todayTotal     = todayByStatus.values().stream().mapToLong(Long::longValue).sum();
        long todaySucceeded = todayByStatus.getOrDefault(PaymentStatus.SUCCEEDED.name(), 0L);
        double successRate  = todayTotal > 0 ? (todaySucceeded * 100.0 / todayTotal) : 0.0;

        // Pending/dead-letter webhooks
        long pendingWebhooks    = webhookRepository.countByStatus(MerchantWebhookStatus.PENDING)
                                + webhookRepository.countByStatus(MerchantWebhookStatus.FAILED);
        long deadLetterWebhooks = webhookRepository.countByStatus(MerchantWebhookStatus.DEAD_LETTER);

        // Active disputes
        long activeDisputes = disputeRepository.countActive();

        // Open reconciliation mismatches (any import, non-MATCHED items)
        long reconMismatches = reconItemRepository.findMismatches(null, Pageable.ofSize(1))
                .getTotalElements();

        return DashboardMetricsResponse.builder()
                .generatedAt(LocalDateTime.now())
                .todayPaymentsByStatus(todayByStatus)
                .todayTotalPayments(todayTotal)
                .todaySucceeded(todaySucceeded)
                .todaySuccessRatePct(successRate)
                .totalPaymentsAllTime(paymentRepository.count())
                .pendingWebhooks(pendingWebhooks)
                .deadLetterWebhooks(deadLetterWebhooks)
                .activeDisputes(activeDisputes)
                .openReconciliationMismatches(reconMismatches)
                .processingPayments(paymentRepository.countProcessing())
                .build();
    }
}
