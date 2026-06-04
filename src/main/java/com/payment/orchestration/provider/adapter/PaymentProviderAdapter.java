package com.payment.orchestration.provider.adapter;

import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.Withdrawal;
import com.payment.orchestration.payment.entity.WithdrawalAttempt;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;

import java.util.Map;

/**
 * Contract every PSP adapter must implement.
 * Core payment logic never depends on a concrete adapter — only on this interface.
 */
public interface PaymentProviderAdapter {

    /** Unique code matching the Provider.code field in the database. */
    String providerCode();

    /**
     * Sends the payment to the provider and returns the outcome.
     * The adapter receives the full payment and attempt context.
     */
    ProviderPaymentResult createPayment(Payment payment,
                                        PaymentAttempt attempt,
                                        ProviderCredentials credentials);

    /**
     * Initiates a refund for a previously succeeded payment.
     *
     * @param providerPaymentRef the provider's reference from the original attempt
     * @param amount             refund amount in smallest currency unit
     * @param currency           ISO 4217 currency code
     */
    ProviderRefundResult refund(String providerPaymentRef,
                                Long amount,
                                String currency,
                                ProviderCredentials credentials);

    /**
     * Verifies the signature/authenticity of an incoming provider webhook.
     *
     * @param headers  raw request headers
     * @param rawBody  raw request body as string
     * @return true if the webhook is authentic
     */
    boolean verifyWebhook(Map<String, String> headers,
                          String rawBody,
                          ProviderCredentials credentials);

    /**
     * Maps a provider-specific status string to an internal {@link PaymentAttemptStatus}.
     */
    PaymentAttemptStatus mapStatus(String providerStatus);

    /**
     * Maps a provider-specific error code to an internal {@link PaymentErrorCode}.
     * Return {@link PaymentErrorCode#UNKNOWN_PROVIDER_ERROR} if the code is unrecognized.
     * Never return null.
     */
    PaymentErrorCode mapErrorCode(String providerErrorCode);

    /**
     * Queries the provider for the current status of a previously submitted payment.
     * Used by the Manual Operations Panel to refresh stuck payments.
     *
     * @return the current result from the provider, or null if this provider does not
     *         support status queries (the operation is then a no-op).
     */
    default ProviderPaymentResult checkPaymentStatus(String providerPaymentRef,
                                                     ProviderCredentials credentials) {
        return null; // not supported by default; adapters override if PSP provides a status API
    }

    /**
     * Sends a withdrawal/payout request to the provider.
     */
    ProviderPaymentResult createWithdrawal(Withdrawal withdrawal,
                                            WithdrawalAttempt attempt,
                                            ProviderCredentials credentials);

    /**
     * Extracts a unique event identifier from the webhook payload for deduplication.
     * Return null if the provider does not supply event IDs.
     */
    String extractEventId(Map<String, String> headers, String rawBody);

    /**
     * Extracts the provider's payment reference from the webhook body.
     * Must match the value stored in {@code PaymentAttempt.providerPaymentRef}.
     */
    String extractProviderPaymentRef(String rawBody);

    /**
     * Extracts the raw status string from the webhook body.
     */
    String extractProviderStatus(String rawBody);
}
