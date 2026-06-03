package com.payment.orchestration.checkoutoption.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class UpdateAdditionalFieldsRequest {

    @NotNull
    @Valid
    private List<AdditionalFieldRequest> fields;
}
