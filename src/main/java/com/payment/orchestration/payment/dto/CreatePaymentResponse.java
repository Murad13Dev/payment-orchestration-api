package com.payment.orchestration.payment.dto;

import com.payment.orchestration.payment.entity.CheckoutSession;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class CreatePaymentResponse {

    private UUID          paymentId;
    private String        merchantOrderId;
    private PaymentStatus status;
    private Long          amount;
    private String        currency;
    private String        checkoutUrl;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    public static CreatePaymentResponse from(Payment payment, CheckoutSession session, String checkoutUrl) {
        return CreatePaymentResponse.builder()
                .paymentId(payment.getId())
                .merchantOrderId(payment.getMerchantOrderId())
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .checkoutUrl(checkoutUrl)
                .expiresAt(session.getExpiresAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
