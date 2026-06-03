package com.payment.orchestration.checkoutoption.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCheckoutOptionRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 500)
    private String iconUrl;

    @Size(max = 500)
    private String description;

    @Min(0)
    private int sortOrder;
}
