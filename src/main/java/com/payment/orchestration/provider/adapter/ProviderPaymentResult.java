package com.payment.orchestration.provider.adapter;

import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import lombok.Builder;

/**
 * Result returned by {@link PaymentProviderAdapter#createPayment}.
 *
 * retryable=true  → cascade may try the next connector on failure
 * retryable=false → hard decline / fraud block — stop cascade immediately
 */
@Builder
public record ProviderPaymentResult(
        boolean              success,
        String               providerPaymentRef,
        String               providerStatus,
        PaymentAttemptStatus mappedStatus,
        String               errorCode,
        String               errorMessage,
        boolean              retryable,
        String               rawResponse
) {}
