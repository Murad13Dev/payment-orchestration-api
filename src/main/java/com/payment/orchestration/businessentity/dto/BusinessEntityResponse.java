package com.payment.orchestration.businessentity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.businessentity.entity.BusinessEntity;
import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.businessentity.enums.EntityType;
import com.payment.orchestration.businessentity.enums.RegistrationFlow;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.enums.ProviderType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BusinessEntityResponse {

    // ── Common ────────────────────────────────────────────────────────────────
    private UUID                 id;
    private EntityType           entityType;

    // Child entity IDs
    private UUID                 merchantId;
    private UUID                 providerId;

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

    // ── Merchant-specific (null for providers) ────────────────────────────────
    private String               websiteUrl;
    private String               mcc;

    // ── Provider-specific (null for merchants) ────────────────────────────────
    private ProviderType         providerType;
    private String               providerBrand;

    private LocalDateTime        createdAt;
    private LocalDateTime        updatedAt;

    // ── Factory methods ───────────────────────────────────────────────────────

    public static BusinessEntityResponse fromMerchant(Merchant merchant) {
        BusinessEntity be = merchant.getBusinessEntity();
        return BusinessEntityResponse.builder()
                .id(be.getId())
                .entityType(EntityType.MERCHANT)
                .merchantId(merchant.getId())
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
                .websiteUrl(merchant.getWebsiteUrl())
                .mcc(merchant.getMcc())
                .createdAt(merchant.getCreatedAt())
                .updatedAt(merchant.getUpdatedAt())
                .build();
    }

    public static BusinessEntityResponse fromProvider(Provider provider) {
        BusinessEntity be = provider.getBusinessEntity();
        return BusinessEntityResponse.builder()
                .id(be.getId())
                .entityType(EntityType.PROVIDER)
                .providerId(provider.getId())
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
