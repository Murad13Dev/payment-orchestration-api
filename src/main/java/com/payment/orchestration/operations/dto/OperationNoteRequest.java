package com.payment.orchestration.operations.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OperationNoteRequest(
        @NotBlank
        @Size(min = 5, max = 500)
        String note
) {}
