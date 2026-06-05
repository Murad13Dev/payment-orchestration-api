package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.enums.ShopStatus;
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

    @Size(max = 255)
    private String displayName;

    private ShopStatus status = ShopStatus.ACTIVE;

    @Size(max = 500)
    private String url;

    @Size(min = 2, max = 2)
    private String addressCountry;

    @Size(max = 500)
    private String returnUrl;

    @Size(max = 500)
    private String webhookUrl;
}
