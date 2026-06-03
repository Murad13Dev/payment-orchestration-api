package com.payment.orchestration.provider.adapter;

import lombok.Builder;

@Builder
public record ProviderRefundResult(
        boolean success,
        String  providerRefundRef,
        String  providerStatus,
        String  errorCode,
        String  errorMessage,
        String  rawResponse
) {}
