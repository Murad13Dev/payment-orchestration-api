package com.payment.orchestration.settlement.dto;

import com.payment.orchestration.settlement.entity.Settlement;
import com.payment.orchestration.settlement.enums.SettlementStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class SettlementResponse {

    private UUID             id;
    private UUID             shopId;
    private String           currency;
    private SettlementStatus status;
    private LocalDateTime    periodFrom;
    private LocalDateTime    periodTo;
    private Long             totalGrossAmount;
    private Long             totalFees;
    private Long             totalRefunds;
    private Long             netAmount;
    private int              paymentCount;
    private String           notes;
    private LocalDateTime    confirmedAt;
    private LocalDateTime    paidAt;
    private LocalDateTime    createdAt;

    public static SettlementResponse from(Settlement s) {
        return SettlementResponse.builder()
                .id(s.getId())
                .shopId(s.getShop().getId())
                .currency(s.getCurrency())
                .status(s.getStatus())
                .periodFrom(s.getPeriodFrom())
                .periodTo(s.getPeriodTo())
                .totalGrossAmount(s.getTotalGrossAmount())
                .totalFees(s.getTotalFees())
                .totalRefunds(s.getTotalRefunds())
                .netAmount(s.getNetAmount())
                .paymentCount(s.getPaymentCount())
                .notes(s.getNotes())
                .confirmedAt(s.getConfirmedAt())
                .paidAt(s.getPaidAt())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
