package com.payment.orchestration.webhook.merchant.event;

import com.payment.orchestration.payment.enums.PaymentStatus;

import java.util.UUID;

/**
 * Published by PaymentStateMachineService after every status transition.
 * MerchantWebhookService listens via @TransactionalEventListener(AFTER_COMMIT).
 */
public record PaymentStatusChangedEvent(
        UUID          paymentId,
        PaymentStatus oldStatus,
        PaymentStatus newStatus
) {}
