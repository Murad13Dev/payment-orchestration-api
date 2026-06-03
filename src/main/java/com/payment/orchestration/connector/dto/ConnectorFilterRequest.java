package com.payment.orchestration.connector.dto;

import com.payment.orchestration.connector.enums.ConnectorFilterType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConnectorFilterRequest {

    @NotNull(message = "Filter type is required")
    private ConnectorFilterType filterType;

    @NotBlank(message = "Filter value is required")
    @Size(max = 255)
    private String filterValue;
}
