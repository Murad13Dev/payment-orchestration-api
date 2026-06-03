package com.payment.orchestration.report.dto;

import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class PaymentReportRow {
    private UUID          paymentId;
    private String        merchantOrderId;
    private UUID          shopId;
    private String        shopName;
    private Long          amount;
    private String        currency;
    private PaymentStatus status;
    private String        type;
    private LocalDateTime createdAt;

    public static PaymentReportRow from(Payment p) {
        return PaymentReportRow.builder()
                .paymentId(p.getId())
                .merchantOrderId(p.getMerchantOrderId())
                .shopId(p.getShop().getId())
                .shopName(p.getShop().getName())
                .amount(p.getAmount())
                .currency(p.getCurrency())
                .status(p.getStatus())
                .type(p.getType().name())
                .createdAt(p.getCreatedAt())
                .build();
    }

    public String[] toCsvRow() {
        return new String[]{
                paymentId.toString(), merchantOrderId, shopId.toString(), shopName,
                String.valueOf(amount), currency, status.name(), type,
                createdAt != null ? createdAt.toString() : ""
        };
    }

    public static String[] csvHeader() {
        return new String[]{"payment_id", "merchant_order_id", "shop_id", "shop_name",
                "amount", "currency", "status", "type", "created_at"};
    }
}
