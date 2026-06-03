package com.payment.orchestration.terminal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;
import java.util.UUID;

@Data
public class CreateTerminalRequest {

    @NotNull(message = "Provider ID is required")
    private UUID providerId;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 500)
    private String description;

    @NotEmpty(message = "Credentials must not be empty")
    private Map<String, Object> credentials;
}
