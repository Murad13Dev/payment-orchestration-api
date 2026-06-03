package com.payment.orchestration.reconciliation.dto;

import com.payment.orchestration.reconciliation.entity.ReconciliationItem;
import com.payment.orchestration.reconciliation.enums.MatchStatus;
import com.payment.orchestration.reconciliation.enums.ReviewStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ReconciliationItemResponse {

    private UUID         id;
    private String       providerRef;
    private Long         providerAmount;
    private String       providerCurrency;
    private String       providerStatus;
    private UUID         internalPaymentId;
    private Long         internalAmount;
    private String       internalStatus;
    private MatchStatus  matchStatus;
    private ReviewStatus reviewStatus;
    private String       notes;
    private LocalDateTime createdAt;

    public static ReconciliationItemResponse from(ReconciliationItem i) {
        return ReconciliationItemResponse.builder()
                .id(i.getId())
                .providerRef(i.getProviderRef())
                .providerAmount(i.getProviderAmount())
                .providerCurrency(i.getProviderCurrency())
                .providerStatus(i.getProviderStatus())
                .internalPaymentId(i.getInternalPaymentId())
                .internalAmount(i.getInternalAmount())
                .internalStatus(i.getInternalStatus())
                .matchStatus(i.getMatchStatus())
                .reviewStatus(i.getReviewStatus())
                .notes(i.getNotes())
                .createdAt(i.getCreatedAt())
                .build();
    }
}
