package com.payment.orchestration.connector.dto;

import com.payment.orchestration.connector.enums.ConnectorStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConnectorStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private ConnectorStatus status;
}
