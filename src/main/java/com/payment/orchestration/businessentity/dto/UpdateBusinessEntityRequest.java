package com.payment.orchestration.businessentity.dto;

import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateBusinessEntityRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255)
    private String name;

    private RegistrationFlow registrationFlow;

    @Size(max = 255)
    private String registryName;

    private LocalDate registrationDate;

    @Size(min = 2, max = 2)
    private String country;

    private String registeredAddress;

    @Email private String businessEmail;
    @Email private String contactEmail;

    @Size(max = 50)
    private String contactPhone;

    @Size(max = 3)
    private String baseCurrency;
}
