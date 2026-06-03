package com.payment.orchestration.report.dto;

import com.payment.orchestration.payment.entity.Refund;
import com.payment.orchestration.payment.enums.RefundStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class RefundReportRow {
    private UUID          refundId;
    private UUID          paymentId;
    private String        merchantOrderId;
    private Long          amount;
    private String        currency;
    private RefundStatus  status;
    private String        reason;
    private LocalDateTime createdAt;

    public static RefundReportRow from(Refund r) {
        return RefundReportRow.builder()
                .refundId(r.getId())
                .paymentId(r.getPayment().getId())
                .merchantOrderId(r.getPayment().getMerchantOrderId())
                .amount(r.getAmount())
                .currency(r.getCurrency())
                .status(r.getStatus())
                .reason(r.getReason())
                .createdAt(r.getCreatedAt())
                .build();
    }

    public String[] toCsvRow() {
        return new String[]{refundId.toString(), paymentId.toString(), merchantOrderId,
                String.valueOf(amount), currency, status.name(),
                reason != null ? reason : "",
                createdAt != null ? createdAt.toString() : ""};
    }

    public static String[] csvHeader() {
        return new String[]{"refund_id", "payment_id", "merchant_order_id",
                "amount", "currency", "status", "reason", "created_at"};
    }
}
