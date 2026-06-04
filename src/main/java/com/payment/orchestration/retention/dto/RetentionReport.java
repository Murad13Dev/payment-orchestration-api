package com.payment.orchestration.retention.dto;

import java.time.LocalDateTime;

public record RetentionReport(
        int           piiAnonymized,
        int           checkoutSessionsDeleted,
        int           idempotencyKeysDeleted,
        int           providerWebhookRawCleared,
        int           merchantWebhookResponseCleared,
        int           paymentAttemptRawCleared,
        LocalDateTime ranAt
) {
    public int total() {
        return piiAnonymized + checkoutSessionsDeleted + idempotencyKeysDeleted
                + providerWebhookRawCleared + merchantWebhookResponseCleared
                + paymentAttemptRawCleared;
    }
}
