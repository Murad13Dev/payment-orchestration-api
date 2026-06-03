package com.payment.orchestration.payment.dto;

import com.payment.orchestration.payment.entity.Refund;
import com.payment.orchestration.payment.enums.RefundStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class RefundResponse {

    private UUID          refundId;
    private UUID          paymentId;
    private Long          amount;
    private String        currency;
    private RefundStatus  status;
    private String        reason;
    private LocalDateTime createdAt;

    public static RefundResponse from(Refund r) {
        return RefundResponse.builder()
                .refundId(r.getId())
                .paymentId(r.getPayment().getId())
                .amount(r.getAmount())
                .currency(r.getCurrency())
                .status(r.getStatus())
                .reason(r.getReason())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
