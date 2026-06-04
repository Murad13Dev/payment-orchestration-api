package com.payment.orchestration.provider.adapter;

import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;
import lombok.Builder;

/**
 * Result returned by {@link PaymentProviderAdapter#createPayment}.
 *
 * normalizedErrorCode drives retryability — adapters must not set retryable manually.
 * retryable is derived from normalizedErrorCode.isRetryable() in CascadeService.
 */
@Builder
public record ProviderPaymentResult(
        boolean              success,
        String               providerPaymentRef,
        String               providerStatus,
        PaymentAttemptStatus mappedStatus,
        String               errorCode,          // raw provider error code (stored for admin view)
        String               errorMessage,        // raw provider message (stored for admin view, never shown to customer)
        PaymentErrorCode     normalizedErrorCode, // nullable on success; drives retryability + customer message
        String               rawResponse
) {
    /** Convenience: retryability driven by the normalized code. */
    public boolean retryable() {
        return normalizedErrorCode != null && normalizedErrorCode.isRetryable();
    }
}
