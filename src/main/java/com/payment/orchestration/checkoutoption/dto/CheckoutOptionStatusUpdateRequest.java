package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckoutOptionStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private CheckoutOptionStatus status;
}
