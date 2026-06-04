package com.payment.orchestration.notification.service;

import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.notification.dto.NotificationResponse;
import com.payment.orchestration.notification.entity.Notification;
import com.payment.orchestration.notification.enums.NotificationSeverity;
import com.payment.orchestration.notification.enums.NotificationType;
import com.payment.orchestration.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    /** Dedup window — don't create same type notification within this period */
    private static final int DEDUP_MINUTES = 60;

    private final NotificationRepository repository;

    /**
     * Creates a notification unless an unread one of the same type was created
     * within the dedup window (default: 60 min).
     */
    @Transactional
    public void notify(NotificationType type,
                        NotificationSeverity severity,
                        String title,
                        String body,
                        UUID referenceId,
                        String referenceType) {

        LocalDateTime dedupFrom = LocalDateTime.now().minusMinutes(DEDUP_MINUTES);
        if (repository.existsByTypeAndIsReadFalseAndCreatedAtAfter(type, dedupFrom)) {
            log.debug("Notification deduped: type={}", type);
            return;
        }

        repository.save(Notification.builder()
                .type(type)
                .severity(severity)
                .title(title)
                .body(body)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .build());

        log.info("Notification created: type={} severity={} title={}", type, severity, title);
    }

    // ── Convenience wrappers for each notification type ──────────────────────

    public void notifyWebhookDeadLetter(UUID shopId) {
        notify(NotificationType.WEBHOOK_DEAD_LETTER, NotificationSeverity.CRITICAL,
                "Webhook Dead-Lettered",
                "A merchant webhook has exceeded max retries and been dead-lettered.",
                shopId, "SHOP");
    }

    public void notifySettlementCompleted(UUID settlementId) {
        notify(NotificationType.SETTLEMENT_COMPLETED, NotificationSeverity.INFO,
                "Settlement Paid",
                "A settlement has been marked as paid.",
                settlementId, "SETTLEMENT");
    }

    public void notifyReconciliationMismatch(UUID importId, int mismatchCount) {
        notify(NotificationType.RECONCILIATION_MISMATCH, NotificationSeverity.WARNING,
                "Reconciliation Mismatches Found",
                mismatchCount + " transaction(s) have discrepancies in the latest reconciliation import.",
                importId, "RECONCILIATION_IMPORT");
    }

    public void notifyHighDeclineRate(double declineRatePct) {
        notify(NotificationType.HIGH_DECLINE_RATE, NotificationSeverity.WARNING,
                "High Decline Rate Detected",
                String.format("Payment decline rate in the last hour is %.1f%% (threshold: 30%%).",
                        declineRatePct),
                null, null);
    }

    public void notifyFinancialConsistencyMismatch(int criticalCount, int totalIssues) {
        notify(NotificationType.FINANCIAL_CONSISTENCY_MISMATCH, NotificationSeverity.CRITICAL,
                "Financial Consistency Issues Detected",
                criticalCount + " critical issue(s) found in daily financial consistency check. "
                        + "Total issues: " + totalIssues + ". See /admin/consistency/reports for details.",
                null, null);
    }

    public void notifyProviderDown(String providerCode) {
        notify(NotificationType.PROVIDER_DOWN, NotificationSeverity.CRITICAL,
                "Provider Unavailable: " + providerCode,
                "All payment attempts via " + providerCode + " have failed.",
                null, null);
    }

    // ── Read / List ──────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(boolean unreadOnly, Pageable pageable) {
        return PageResponse.from(
                unreadOnly
                        ? repository.findByIsReadFalseOrderByCreatedAtDesc(pageable).map(NotificationResponse::from)
                        : repository.findAllByOrderByCreatedAtDesc(pageable).map(NotificationResponse::from));
    }

    @Transactional(readOnly = true)
    public long countUnread() {
        return repository.countByIsReadFalse();
    }

    @Transactional
    public void markRead(UUID id) {
        repository.markRead(id);
    }

    @Transactional
    public void markAllRead() {
        repository.markAllRead();
    }
}
