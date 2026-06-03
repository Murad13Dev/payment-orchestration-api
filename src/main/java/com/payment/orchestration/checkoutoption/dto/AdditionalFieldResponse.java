package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.entity.CheckoutOptionAdditionalField;
import com.payment.orchestration.checkoutoption.enums.FieldType;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class AdditionalFieldResponse {

    private UUID      id;
    private String    fieldName;
    private FieldType fieldType;
    private String    label;
    private String    placeholder;
    private boolean   required;
    private int       sortOrder;
    private String    validationRegex;

    public static AdditionalFieldResponse from(CheckoutOptionAdditionalField f) {
        return AdditionalFieldResponse.builder()
                .id(f.getId())
                .fieldName(f.getFieldName())
                .fieldType(f.getFieldType())
                .label(f.getLabel())
                .placeholder(f.getPlaceholder())
                .required(f.isRequired())
                .sortOrder(f.getSortOrder())
                .validationRegex(f.getValidationRegex())
                .build();
    }
}
