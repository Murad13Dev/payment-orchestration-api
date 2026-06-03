package com.payment.orchestration.apikey.dto;

import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApiKeyStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private ApiKeyStatus status;
}
