package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.enums.CheckoutAdditionalFieldType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdditionalFieldRequest {

    @NotNull(message = "Field type is required")
    private CheckoutAdditionalFieldType fieldType;

    private boolean required = false;

    @Min(0)
    private int sortOrder = 0;
}
