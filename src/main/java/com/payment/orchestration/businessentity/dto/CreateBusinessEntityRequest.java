package com.payment.orchestration.businessentity.dto;

import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import com.payment.orchestration.provider.enums.ProviderType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateBusinessEntityRequest {

    @NotNull(message = "Entity type is required")
    private EntityType entityType;

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    @NotNull(message = "Registration flow is required")
    private RegistrationFlow registrationFlow;

    @NotBlank(message = "Registry name is required")
    @Size(max = 255)
    private String registryName;

    private LocalDate registrationDate;

    @Size(min = 2, max = 2, message = "Country must be ISO 3166-1 alpha-2 code")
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

    // ── MERCHANT-specific (only when entityType = MERCHANT) ────────────────────
    @Size(max = 500)
    private String websiteUrl;

    @Pattern(regexp = "^[0-9]{4}$", message = "MCC must be 4 digits")
    private String mcc;

    // ── PROVIDER-specific (only when entityType = PROVIDER) ───────────────────
    private ProviderType providerType;

    @Size(max = 255)
    private String providerBrand;
}
