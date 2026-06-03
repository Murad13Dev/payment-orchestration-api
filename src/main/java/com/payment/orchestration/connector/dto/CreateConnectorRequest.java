package com.payment.orchestration.connector.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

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

    @Min(value = 1, message = "Priority must be at least 1")
    @Max(value = 100, message = "Priority must not exceed 100")
    private int priority = 1;

    @Min(value = 1, message = "Weight must be at least 1")
    @Max(value = 1000, message = "Weight must not exceed 1000")
    private int weight = 100;
}
