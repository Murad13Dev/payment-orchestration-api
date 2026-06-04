package com.payment.orchestration.merchant.onboarding.dto;

import java.util.List;

public record IntegrationGuide(
        String       merchantId,
        String       shopId,
        List<Step>   steps,
        String       createPaymentSample,
        String       webhookVerificationSample,
        List<String> sdkLinks,
        String       apiBaseUrl,
        String       checkoutBaseUrl
) {
    public record Step(int order, String title, String description) {}
}
