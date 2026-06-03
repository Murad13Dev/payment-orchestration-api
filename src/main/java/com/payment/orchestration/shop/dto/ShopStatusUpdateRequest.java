package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.enums.ShopStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ShopStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private ShopStatus status;
}
