package com.payment.orchestration.provider.dto;

import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import com.payment.orchestration.provider.enums.ProviderType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateProviderRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @NotNull(message = "Registration flow is required")
    private RegistrationFlow registrationFlow;

    @NotBlank(message = "Registry name is required")
    @Size(max = 255)
    private String registryName;

    private LocalDate registrationDate;

    @Size(min = 2, max = 2)
    private String country;

    private String registeredAddress;

    @Email
    private String businessEmail;

    @Email
    private String contactEmail;

    @Size(max = 50)
    private String contactPhone;

    @Size(max = 3)
    private String baseCurrency;

    @NotNull(message = "Provider type is required")
    private ProviderType providerType;

    @Size(max = 255)
    private String providerBrand;
}
