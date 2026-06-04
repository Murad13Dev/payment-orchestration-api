package com.payment.orchestration.checkout.dto;

import com.payment.orchestration.payment.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class CheckoutStatusResponse {

    private UUID          paymentId;
    private PaymentStatus status;
    private boolean       terminal;
    private String        redirectUrl;

    /** Normalized internal error code — null on success. Safe to expose to merchant. */
    private String        errorCode;

    /** Customer-safe error message derived from normalized code. Never contains provider internals. */
    private String        errorMessage;
}
