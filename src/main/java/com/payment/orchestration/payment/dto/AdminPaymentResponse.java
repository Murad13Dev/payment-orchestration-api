package com.payment.orchestration.payment.dto;

import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.risk.enums.RiskDecision;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class AdminPaymentResponse {

    private UUID          id;
    private String        merchantOrderId;
    private UUID          shopId;
    private String        shopName;
    private Long          amount;
    private String        currency;
    private PaymentStatus status;
    private String        type;
    private String        paymentMethod;
    private RiskDecision  riskDecision;
    private String        customerCountry;
    private String        customerIp;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static AdminPaymentResponse from(Payment p) {
        return AdminPaymentResponse.builder()
                .id(p.getId())
                .merchantOrderId(p.getMerchantOrderId())
                .shopId(p.getShop().getId())
                .shopName(p.getShop().getName())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .status(p.getStatus())
                .type(p.getType() != null ? p.getType().name() : null)
                .paymentMethod(p.getPaymentMethod() != null ? p.getPaymentMethod().name() : null)
                .riskDecision(p.getRiskDecision())
                .customerCountry(p.getCustomerCountry())
                .customerIp(p.getCustomerIp())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
