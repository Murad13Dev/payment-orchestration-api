package com.payment.orchestration.provider.onboarding.enums;

/**
 * All items that must be verified before a provider can process real payments.
 *
 * required=true  → MUST be PASSED (or marked NA) for production go-live.
 * required=false → recommended but not blocking.
 */
public enum ProviderChecklistItem {

    // ── Technical integration ─────────────────────────────────────────────────
    ADAPTER_IMPLEMENTS_INTERFACE(true,
            "PaymentProviderAdapter fully implemented — all required methods covered"),

    PAYMENT_CREATE_SUPPORTED(true,
            "Provider supports payment creation and returns a provider reference"),

    STATUS_MAPPING_COMPLETE(true,
            "All provider status strings mapped to PaymentAttemptStatus via mapStatus()"),

    ERROR_CODE_MAPPING_COMPLETE(true,
            "All known provider error codes mapped to PaymentErrorCode via mapErrorCode()"),

    TIMEOUT_BEHAVIOR_DOCUMENTED(true,
            "Connection and read timeout tested — provider behavior under timeout known"),

    // ── Credentials ───────────────────────────────────────────────────────────
    SANDBOX_CREDENTIALS_CONFIGURED(true,
            "Sandbox credentials added to TerminalCredentials for SANDBOX environment"),

    PRODUCTION_CREDENTIALS_SET(true,
            "Production credentials added separately — not reusing sandbox keys"),

    CREDENTIALS_NOT_IN_CODE(true,
            "Credentials stored in TerminalCredentials (DB, encrypted) — not hardcoded"),

    // ── Sandbox testing ───────────────────────────────────────────────────────
    SANDBOX_AVAILABLE(true,
            "Provider sandbox environment is accessible from this platform"),

    SANDBOX_PAYMENT_SUCCEEDED(true,
            "End-to-end test payment created and reached SUCCEEDED status in sandbox"),

    // ── Optional capabilities ─────────────────────────────────────────────────
    REFUND_SUPPORTED(false,
            "Provider supports refunds — ProviderRefundResult returned correctly"),

    SANDBOX_REFUND_TESTED(false,
            "Test refund completed successfully in sandbox"),

    WEBHOOK_SUPPORTED(false,
            "Provider sends webhooks — all ProviderWebhookController methods implemented"),

    WEBHOOK_SIGNATURE_VERIFIED(false,
            "Webhook signature validation tested end-to-end"),

    SETTLEMENT_FORMAT_DOCUMENTED(false,
            "Settlement file format, currency, and delivery schedule documented");

    private final boolean required;
    private final String  description;

    ProviderChecklistItem(boolean required, String description) {
        this.required    = required;
        this.description = description;
    }

    public boolean isRequired()    { return required; }
    public String  getDescription() { return description; }
}
