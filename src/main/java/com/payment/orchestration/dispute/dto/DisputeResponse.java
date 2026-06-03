package com.payment.orchestration.dispute.dto;

import com.payment.orchestration.dispute.entity.Dispute;
import com.payment.orchestration.dispute.enums.DisputeStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class DisputeResponse {

    private UUID          id;
    private UUID          paymentId;
    private UUID          shopId;
    private String        providerCode;
    private String        providerDisputeRef;
    private DisputeStatus status;
    private String        reason;
    private Long          amount;
    private String        currency;
    private LocalDateTime dueDate;
    private String        notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DisputeResponse from(Dispute d) {
        return DisputeResponse.builder()
                .id(d.getId())
                .paymentId(d.getPayment().getId())
                .shopId(d.getShop().getId())
                .providerCode(d.getProviderCode())
                .providerDisputeRef(d.getProviderDisputeRef())
                .status(d.getStatus())
                .reason(d.getReason())
                .amount(d.getAmount())
                .currency(d.getCurrency())
                .dueDate(d.getDueDate())
                .notes(d.getNotes())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
