package com.payment.orchestration.connector.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateConnectorRequest {

    @NotNull(message = "Shop ID is required")
    private UUID shopId;

    @NotNull(message = "PSP Terminal ID is required")
    private UUID pspTerminalId;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    private String paymentMethod;

    @Size(max = 3)
    private String terminalCurrency;

    @Min(value = 1) @Max(value = 100)
    private int priority = 1;

    @Min(value = 1) @Max(value = 1000)
    private int weight = 100;

    @DecimalMin("0.00") private BigDecimal dpMinCommission;
    @DecimalMin("0.00") private BigDecimal dpCommissionPercent;
    @DecimalMin("0.00") private BigDecimal wdMinCommission;
    @DecimalMin("0.00") private BigDecimal wdCommissionPercent;
}
