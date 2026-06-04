package com.payment.orchestration.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Per-table data retention configuration.
 *
 * These values define WHEN data is archived/deleted, not whether it is kept.
 * Payment records and audit logs are never deleted — only PII is anonymized
 * per app.privacy.retention-days. Raw payloads are nulled out to reduce storage.
 */
@Component
@ConfigurationProperties(prefix = "app.retention")
@Getter
@Setter
public class RetentionPolicyProperties {

    /** Delete EXPIRED/COMPLETED checkout sessions older than this many days. */
    private int checkoutSessionDays = 90;

    /** Delete idempotency keys where expiresAt has passed and they are older than this many days. */
    private int idempotencyKeyDays = 3;

    /** Null out rawBody/rawHeaders in provider_webhook_events older than this many days. */
    private int providerWebhookRawDays = 365;

    /** Null out responseBody in merchant_webhook_events older than this many days. */
    private int merchantWebhookResponseDays = 365;

    /** Null out rawResponse/rawRequest in payment_attempts older than this many days. */
    private int paymentAttemptRawDays = 365;
}
