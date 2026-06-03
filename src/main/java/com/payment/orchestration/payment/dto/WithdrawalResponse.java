package com.payment.orchestration.payment.dto;

import com.payment.orchestration.payment.entity.Withdrawal;
import com.payment.orchestration.payment.enums.WithdrawalStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class WithdrawalResponse {

    private UUID             withdrawalId;
    private String           merchantWithdrawalId;
    private Long             amount;
    private String           currency;
    private WithdrawalStatus status;
    private String           description;
    private LocalDateTime    createdAt;

    public static WithdrawalResponse from(Withdrawal w) {
        return WithdrawalResponse.builder()
                .withdrawalId(w.getId())
                .merchantWithdrawalId(w.getMerchantWithdrawalId())
                .amount(w.getAmount())
                .currency(w.getCurrency())
                .status(w.getStatus())
                .description(w.getDescription())
                .createdAt(w.getCreatedAt())
                .build();
    }
}
