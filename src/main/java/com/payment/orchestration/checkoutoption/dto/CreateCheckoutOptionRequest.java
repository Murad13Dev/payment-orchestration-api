package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateCheckoutOptionRequest {

    @NotNull(message = "Shop ID is required")
    private UUID shopId;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @Size(max = 500)
    private String iconUrl;

    @Size(max = 500)
    private String description;

    @Min(0)
    private int sortOrder = 0;
}
