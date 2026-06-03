package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.entity.CheckoutOptionAdditionalField;
import com.payment.orchestration.checkoutoption.enums.CheckoutAdditionalFieldType;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class AdditionalFieldResponse {

    private UUID                      id;
    private CheckoutAdditionalFieldType fieldType;
    private boolean                   required;
    private int                       sortOrder;

    public static AdditionalFieldResponse from(CheckoutOptionAdditionalField f) {
        return AdditionalFieldResponse.builder()
                .id(f.getId())
                .fieldType(f.getFieldType())
                .required(f.isRequired())
                .sortOrder(f.getSortOrder())
                .build();
    }
}
