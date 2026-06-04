package com.payment.orchestration.merchant.enums;

/**
 * Tracks where a merchant is in the onboarding process.
 * Merchants cannot go LIVE without completing TESTING and READY_FOR_PRODUCTION stages.
 *
 * DRAFT              — merchant record created, minimal data entered
 * CONFIGURED         — API keys and webhook URL configured
 * TESTING            — merchant is running test payments (testMode=true on at least one shop)
 * READY_FOR_PRODUCTION — all tests passed, awaiting go-live approval
 * LIVE               — processing real payments
 * SUSPENDED          — account suspended (compliance, risk, non-payment)
 */
public enum MerchantOnboardingStatus {
    DRAFT,
    CONFIGURED,
    TESTING,
    READY_FOR_PRODUCTION,
    LIVE,
    SUSPENDED
}
