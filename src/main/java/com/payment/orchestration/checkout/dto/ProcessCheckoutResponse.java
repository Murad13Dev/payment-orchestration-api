package com.payment.orchestration.checkout.dto;

import com.payment.orchestration.payment.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ProcessCheckoutResponse {

    private UUID          paymentId;
    private PaymentStatus status;
}
