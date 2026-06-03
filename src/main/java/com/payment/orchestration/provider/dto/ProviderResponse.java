package com.payment.orchestration.provider.dto;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.provider.entity.Provider;
import com.payment.orchestration.provider.enums.ProviderType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ProviderResponse {

    private UUID                 id;
    private UUID                 businessEntityId;
    private String               name;
    private String               registrationNo;
    private String               country;
    private String               contactEmail;
    private String               contactPhone;
    private BusinessEntityStatus status;
    private ProviderType         providerType;
    private LocalDateTime        createdAt;
    private LocalDateTime        updatedAt;

    public static ProviderResponse from(Provider provider) {
        var be = provider.getBusinessEntity();
        return ProviderResponse.builder()
                .id(provider.getId())
                .businessEntityId(be.getId())
                .name(be.getName())
                .registrationNo(be.getRegistrationNo())
                .country(be.getCountry())
                .contactEmail(be.getContactEmail())
                .contactPhone(be.getContactPhone())
                .status(be.getStatus())
                .providerType(provider.getProviderType())
                .createdAt(provider.getCreatedAt())
                .updatedAt(provider.getUpdatedAt())
                .build();
    }
}
