package com.payment.orchestration.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRefundRequest {

    @NotNull
    @Positive
    private Long amount;

    @Size(max = 500)
    private String reason;
}
