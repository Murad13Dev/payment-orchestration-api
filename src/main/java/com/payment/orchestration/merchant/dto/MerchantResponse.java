package com.payment.orchestration.merchant.dto;

import com.payment.orchestration.businessentity.enums.BusinessEntityStatus;
import com.payment.orchestration.merchant.entity.Merchant;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class MerchantResponse {

    private UUID                 id;
    private UUID                 businessEntityId;
    private String               name;
    private String               registrationNo;
    private String               country;
    private String               contactEmail;
    private String               contactPhone;
    private BusinessEntityStatus status;
    private String               websiteUrl;
    private String               mcc;
    private LocalDateTime        createdAt;
    private LocalDateTime        updatedAt;

    public static MerchantResponse from(Merchant merchant) {
        var be = merchant.getBusinessEntity();
        return MerchantResponse.builder()
                .id(merchant.getId())
                .businessEntityId(be.getId())
                .name(be.getName())
                .registrationNo(be.getRegistrationNo())
                .country(be.getCountry())
                .contactEmail(be.getContactEmail())
                .contactPhone(be.getContactPhone())
                .status(be.getStatus())
                .websiteUrl(merchant.getWebsiteUrl())
                .mcc(merchant.getMcc())
                .createdAt(merchant.getCreatedAt())
                .updatedAt(merchant.getUpdatedAt())
                .build();
    }
}
