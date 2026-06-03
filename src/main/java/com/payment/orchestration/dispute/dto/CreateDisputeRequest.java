package com.payment.orchestration.dispute.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
public class CreateDisputeRequest {

    @NotNull
    private UUID paymentId;

    @Size(max = 50)
    private String providerCode;

    @Size(max = 255)
    private String providerDisputeRef;

    @Size(max = 255)
    private String reason;

    @NotNull
    @Positive
    private Long amount;

    private LocalDateTime dueDate;

    @Size(max = 2000)
    private String notes;
}
