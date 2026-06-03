package com.payment.orchestration.provider.dto;

import com.payment.orchestration.provider.enums.ProviderType;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateProviderRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @Size(max = 100)
    private String registrationNo;

    @NotBlank(message = "Country is required")
    @Size(min = 2, max = 2, message = "Country must be ISO 3166-1 alpha-2 code")
    private String country;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Invalid email format")
    private String contactEmail;

    @Size(max = 50)
    private String contactPhone;

    @NotNull(message = "Provider type is required")
    private ProviderType providerType;
}
