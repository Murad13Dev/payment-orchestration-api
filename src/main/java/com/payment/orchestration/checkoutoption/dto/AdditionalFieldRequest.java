package com.payment.orchestration.checkoutoption.dto;

import com.payment.orchestration.checkoutoption.enums.FieldType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AdditionalFieldRequest {

    @NotBlank(message = "Field name is required")
    @Size(max = 100)
    private String fieldName;

    @NotNull(message = "Field type is required")
    private FieldType fieldType;

    @NotBlank(message = "Label is required")
    @Size(max = 255)
    private String label;

    @Size(max = 255)
    private String placeholder;

    private boolean required = false;

    @Min(0)
    private int sortOrder = 0;

    @Size(max = 500)
    private String validationRegex;
}
