package com.payment.orchestration.provider.adapter;

import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.Withdrawal;
import com.payment.orchestration.payment.entity.WithdrawalAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;

import java.util.Map;

/**
 * Abstract base class for PSP/payment provider adapters.
 *
 * Extend this class when adding a new provider. It provides:
 * - Default no-op implementations for optional methods
 * - Documentation for each required method
 *
 * Required methods to implement:
 *   1. providerCode()              — unique provider identifier matching Provider.code in DB
 *   2. createPayment()             — send payment to provider, return result
 *   3. refund()                    — initiate refund for succeeded payment
 *   4. verifyWebhook()             — validate webhook authenticity
 *   5. mapStatus()                 — map provider status string to PaymentAttemptStatus
 *   6. mapErrorCode()              — map provider error code to PaymentErrorCode
 *   7. extractEventId()            — extract provider event ID for deduplication
 *   8. extractProviderPaymentRef() — extract payment reference from webhook body
 *   9. extractProviderStatus()     — extract status string from webhook body
 *
 * Optional overrides (have sensible defaults):
 *   - checkPaymentStatus()         — query provider for current status (for manual ops panel)
 *   - createWithdrawal()           — payout/withdrawal support
 *
 * Checklist before production go-live:
 *   See /admin/providers/{id}/checklist for the full onboarding checklist.
 */
public abstract class ProviderAdapterTemplate implements PaymentProviderAdapter {

    // ── Required: implement these ─────────────────────────────────────────────

    /**
     * Unique provider code — must match the Provider.code field in the database.
     * Example: "STRIPE", "ADYEN", "PAYPAL"
     */
    @Override
    public abstract String providerCode();

    /**
     * Send a payment to the provider.
     *
     * On success: return result with success=true, providerPaymentRef set.
     * On decline (non-retryable): return result with success=false, normalizedErrorCode set to
     *   CARD_DECLINED, INSUFFICIENT_FUNDS, FRAUD_SUSPECTED, INVALID_CARD, LIMIT_EXCEEDED, etc.
     * On timeout/unavailable (retryable): return result with normalizedErrorCode=PROVIDER_TIMEOUT
     *   or PROVIDER_UNAVAILABLE.
     *
     * Never throw exceptions — catch all provider errors and return a FAILED/ERROR result.
     */
    @Override
    public abstract ProviderPaymentResult createPayment(Payment payment,
                                                         PaymentAttempt attempt,
                                                         ProviderCredentials credentials);

    /**
     * Initiate a refund for a previously succeeded payment.
     * providerPaymentRef is from the original PaymentAttempt.
     */
    @Override
    public abstract ProviderRefundResult refund(String providerPaymentRef,
                                                 Long amount,
                                                 String currency,
                                                 ProviderCredentials credentials);

    /**
     * Verify that an incoming webhook is authentic.
     * Use provider's HMAC signature, RSA signature, or shared secret.
     * Return false (do not throw) if verification fails.
     */
    @Override
    public abstract boolean verifyWebhook(Map<String, String> headers,
                                           String rawBody,
                                           ProviderCredentials credentials);

    /**
     * Map a provider status string to an internal PaymentAttemptStatus.
     * Include all possible values from the provider documentation.
     * Default unmapped values: return ERROR.
     */
    @Override
    public abstract PaymentAttemptStatus mapStatus(String providerStatus);

    /**
     * Map a provider error code to an internal PaymentErrorCode.
     * Drives cascade behavior: retryable errors trigger next connector.
     * ALWAYS return UNKNOWN_PROVIDER_ERROR for unrecognized codes — never return null.
     */
    @Override
    public abstract PaymentErrorCode mapErrorCode(String providerErrorCode);

    /**
     * Extract a unique event ID from the webhook payload for deduplication.
     * Return null if the provider does not supply event IDs.
     */
    @Override
    public abstract String extractEventId(Map<String, String> headers, String rawBody);

    /**
     * Extract the provider's payment reference from the webhook body.
     * Must match the value stored in PaymentAttempt.providerPaymentRef.
     */
    @Override
    public abstract String extractProviderPaymentRef(String rawBody);

    /**
     * Extract the raw status string from the webhook body.
     * This will be passed to mapStatus().
     */
    @Override
    public abstract String extractProviderStatus(String rawBody);

    // ── Optional: override if supported ──────────────────────────────────────

    /**
     * Query the provider for the current status of a payment.
     * Used by the Manual Operations Panel (/admin/operations/payments/{id}/refresh-status).
     * Override this if the provider has a status-check API.
     * Default: returns null (not supported).
     */
    @Override
    public ProviderPaymentResult checkPaymentStatus(String providerPaymentRef,
                                                     ProviderCredentials credentials) {
        return null;
    }

    /**
     * Send a withdrawal/payout to the provider.
     * Override if the provider supports payouts.
     * Default: throws UnsupportedOperationException.
     */
    @Override
    public ProviderPaymentResult createWithdrawal(Withdrawal withdrawal,
                                                   WithdrawalAttempt attempt,
                                                   ProviderCredentials credentials) {
        throw new UnsupportedOperationException(
                providerCode() + " does not support withdrawals. Override createWithdrawal() to enable.");
    }
}
