package com.payment.orchestration.checkoutoption.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.checkoutoption.entity.CheckoutOption;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CheckoutOptionResponse {

    private UUID                shopId;
    private UUID                id;
    private String              shopName;
    private String              name;
    private PaymentMethod       paymentMethod;
    private String              iconUrl;
    private String              description;
    private int                 sortOrder;
    private CheckoutOptionStatus status;

    // Populated in detail and after additional fields update; null in list
    private List<AdditionalFieldResponse> additionalFields;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CheckoutOptionResponse from(CheckoutOption o, boolean includeFields) {
        var be = o.getShop().getMerchant().getBusinessEntity();
        return CheckoutOptionResponse.builder()
                .id(o.getId())
                .shopId(o.getShop().getId())
                .shopName(be.getName())
                .name(o.getName())
                .paymentMethod(o.getPaymentMethod())
                .iconUrl(o.getIconUrl())
                .description(o.getDescription())
                .sortOrder(o.getSortOrder())
                .status(o.getStatus())
                .additionalFields(includeFields
                        ? o.getAdditionalFields().stream().map(AdditionalFieldResponse::from).toList()
                        : null)
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .build();
    }
}
