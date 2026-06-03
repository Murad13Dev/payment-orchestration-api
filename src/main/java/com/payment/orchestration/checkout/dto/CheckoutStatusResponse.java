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
}
