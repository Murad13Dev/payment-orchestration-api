package com.payment.orchestration.provider.dto;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.enums.ProviderType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ProviderResponse {

    private UUID                 id;
    private UUID                 businessEntityId;
    private String               name;
    private RegistrationFlow     registrationFlow;
    private String               registryName;
    private LocalDate            registrationDate;
    private String               country;
    private String               registeredAddress;
    private String               businessEmail;
    private String               contactEmail;
    private String               contactPhone;
    private String               baseCurrency;
    private BusinessEntityStatus status;
    private ProviderType         providerType;
    private String               providerBrand;
    private LocalDateTime        createdAt;
    private LocalDateTime        updatedAt;

    public static ProviderResponse from(Provider provider) {
        var be = provider.getBusinessEntity();
        return ProviderResponse.builder()
                .id(provider.getId())
                .businessEntityId(be.getId())
                .name(be.getName())
                .registrationFlow(be.getRegistrationFlow())
                .registryName(be.getRegistryName())
                .registrationDate(be.getRegistrationDate())
                .country(be.getCountry())
                .registeredAddress(be.getRegisteredAddress())
                .businessEmail(be.getBusinessEmail())
                .contactEmail(be.getContactEmail())
                .contactPhone(be.getContactPhone())
                .baseCurrency(be.getBaseCurrency())
                .status(be.getStatus())
                .providerType(provider.getProviderType())
                .providerBrand(provider.getProviderBrand())
                .createdAt(provider.getCreatedAt())
                .updatedAt(provider.getUpdatedAt())
                .build();
    }
}
