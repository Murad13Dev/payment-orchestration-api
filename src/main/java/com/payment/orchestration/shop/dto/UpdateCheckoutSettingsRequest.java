package com.payment.orchestration.shop.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class UpdateCheckoutSettingsRequest {

    @NotEmpty(message = "At least one payment method is required")
    private List<String> allowedPaymentMethods;

    @NotBlank(message = "Default language is required")
    @Size(min = 2, max = 2, message = "Language must be ISO 639-1 2-letter code")
    private String defaultLanguage;

    @Size(max = 500)
    private String successUrl;

    @Size(max = 500)
    private String cancelUrl;

    @Size(max = 500)
    private String webhookUrl;

    @Size(max = 500)
    private String logoUrl;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Theme color must be a valid hex code (e.g. #4A90E2)")
    private String themeColor;
}
