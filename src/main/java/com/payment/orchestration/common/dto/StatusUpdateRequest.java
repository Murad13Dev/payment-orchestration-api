package com.payment.orchestration.common.dto;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private BusinessEntityStatus status;
}
