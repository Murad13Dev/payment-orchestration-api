package com.payment.orchestration.merchant.dto;

import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateMerchantRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @NotNull(message = "Registration flow is required")
    private RegistrationFlow registrationFlow;

    @NotBlank(message = "Registry name is required")
    @Size(max = 255)
    private String registryName;

    private LocalDate registrationDate;

    @Size(max = 2, min = 2, message = "Country must be ISO 3166-1 alpha-2 code")
    private String country;

    private String registeredAddress;

    @Email(message = "Invalid email format")
    private String businessEmail;

    @Email(message = "Invalid contact email format")
    private String contactEmail;

    @Size(max = 50)
    private String contactPhone;

    @Size(max = 3)
    private String baseCurrency;

    @Size(max = 500)
    private String websiteUrl;

    @Pattern(regexp = "^[0-9]{4}$", message = "MCC must be 4 digits")
    private String mcc;
}
