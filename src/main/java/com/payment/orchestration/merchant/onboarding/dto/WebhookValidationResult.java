package com.payment.orchestration.merchant.onboarding.dto;

public record WebhookValidationResult(
        String  webhookUrl,
        boolean reachable,
        Integer httpStatus,
        String  message
) {}
