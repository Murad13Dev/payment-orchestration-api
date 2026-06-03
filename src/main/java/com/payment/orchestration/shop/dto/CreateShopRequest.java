package com.payment.orchestration.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateShopRequest {

    @NotNull(message = "Merchant ID is required")
    private UUID merchantId;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 500)
    private String description;

    @Size(max = 500)
    private String url;
}
