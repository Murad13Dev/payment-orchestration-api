package com.payment.orchestration.operations.dto;

import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record WebhookEventResponse(
        UUID                 id,
        UUID                 paymentId,
        UUID                 shopId,
        String               eventType,
        String               webhookUrl,
        MerchantWebhookStatus status,
        int                  attemptCount,
        int                  maxAttempts,
        LocalDateTime        lastAttemptAt,
        LocalDateTime        nextRetryAt,
        Integer              responseStatus,
        LocalDateTime        createdAt
) {
    public static WebhookEventResponse from(MerchantWebhookEvent e) {
        return new WebhookEventResponse(
                e.getId(), e.getPaymentId(), e.getShopId(),
                e.getEventType(), e.getWebhookUrl(),
                e.getStatus(), e.getAttemptCount(), e.getMaxAttempts(),
                e.getLastAttemptAt(), e.getNextRetryAt(),
                e.getResponseStatus(), e.getCreatedAt()
        );
    }
}
