package com.payment.orchestration.connector.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UpdateConnectorFiltersRequest {

    @NotNull
    @Valid
    private List<ConnectorFilterRequest> filters;
}
