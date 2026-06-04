package com.payment.orchestration.operations.dto;

import com.payment.orchestration.payment.enums.PaymentStatus;

import java.util.UUID;

public record RefreshStatusResponse(
        UUID          paymentId,
        PaymentStatus status,
        boolean       providerQueried,
        String        providerStatus,
        String        message
) {}
