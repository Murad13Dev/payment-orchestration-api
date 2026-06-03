package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.enums.CaptureMode;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateProcessingSettingsRequest {

    @NotBlank(message = "Default currency is required")
    @Size(min = 3, max = 3, message = "Currency must be ISO 4217 3-letter code")
    private String defaultCurrency;

    @DecimalMin(value = "0.00", message = "Min amount must be non-negative")
    @Digits(integer = 15, fraction = 4)
    private BigDecimal minAmount;

    @DecimalMin(value = "0.00", message = "Max amount must be non-negative")
    @Digits(integer = 15, fraction = 4)
    private BigDecimal maxAmount;

    @NotNull(message = "Capture mode is required")
    private CaptureMode captureMode;

    private boolean threeDsEnabled;

    private boolean retryEnabled;

    @Min(value = 1, message = "Retry attempts must be at least 1")
    @Max(value = 10, message = "Retry attempts must not exceed 10")
    private int retryAttempts;

    @Size(max = 255)
    private String descriptor;
}
