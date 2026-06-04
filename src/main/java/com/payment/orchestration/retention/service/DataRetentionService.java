package com.payment.orchestration.retention.service;

import com.payment.orchestration.config.RetentionPolicyProperties;
import com.payment.orchestration.merchant.idempotency.IdempotencyKeyRepository;
import com.payment.orchestration.payment.repository.CheckoutSessionRepository;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.privacy.service.DataPrivacyService;
import com.payment.orchestration.retention.dto.RetentionReport;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import com.payment.orchestration.webhook.provider.repository.ProviderWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Executes all data retention tasks in a single run.
 *
 * Retention policy (see RetentionPolicyProperties):
 * - Payment PII          → anonymized after privacy.retention-days (existing, via DataPrivacyService)
 * - Checkout sessions    → deleted after retention.checkout-session-days
 * - Idempotency keys     → deleted when expired (expiresAt elapsed)
 * - Provider webhook raw → nulled out after retention.provider-webhook-raw-days
 * - Merchant webhook resp→ nulled out after retention.merchant-webhook-response-days
 * - Payment attempt raw  → nulled out after retention.payment-attempt-raw-days
 *
 * Payment records, audit logs, ledger entries: NEVER deleted (5-year legal obligation).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataRetentionService {

    private final RetentionPolicyProperties    retentionProps;
    private final DataPrivacyService           privacyService;
    private final CheckoutSessionRepository    sessionRepository;
    private final IdempotencyKeyRepository     idempotencyRepository;
    private final ProviderWebhookEventRepository providerWebhookRepository;
    private final MerchantWebhookEventRepository merchantWebhookRepository;
    private final PaymentAttemptRepository     attemptRepository;

    @Transactional
    public RetentionReport runAll() {
        LocalDateTime now = LocalDateTime.now();

        int piiAnonymized = privacyService.runRetention();

        int sessionsDeleted = sessionRepository.deleteArchivedOlderThan(
                now.minusDays(retentionProps.getCheckoutSessionDays()));

        int idempotencyDeleted = idempotencyRepository.deleteExpiredBefore(now);

        int providerRawCleared = providerWebhookRepository.clearRawPayloadOlderThan(
                now.minusDays(retentionProps.getProviderWebhookRawDays()));

        int merchantRespCleared = merchantWebhookRepository.clearResponseBodyOlderThan(
                now.minusDays(retentionProps.getMerchantWebhookResponseDays()));

        int attemptRawCleared = attemptRepository.clearRawDataOlderThan(
                now.minusDays(retentionProps.getPaymentAttemptRawDays()));

        RetentionReport report = new RetentionReport(
                piiAnonymized, sessionsDeleted, idempotencyDeleted,
                providerRawCleared, merchantRespCleared, attemptRawCleared,
                now);

        log.info("Data retention completed: pii={}, sessions={}, idempotency={}, "
                        + "providerWebhookRaw={}, merchantWebhookResp={}, attemptRaw={} (total={})",
                piiAnonymized, sessionsDeleted, idempotencyDeleted,
                providerRawCleared, merchantRespCleared, attemptRawCleared,
                report.total());

        return report;
    }
}
