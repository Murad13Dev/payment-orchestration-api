package com.payment.orchestration.checkoutoption.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.checkoutoption.entity.CheckoutOption;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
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
    private String              customName;
    private PaymentMethod       paymentMethod;
    private PaymentType         paymentType;
    private String              currency;
    private BigDecimal          minAmount;
    private BigDecimal          maxAmount;
    private BigDecimal          predefinedAmount1;
    private BigDecimal          predefinedAmount2;
    private BigDecimal          predefinedAmount3;
    private BigDecimal          defaultAmount;
    private String              customerCountry;
    private String              routingGroup;
    private String              footerText;
    private String              iconUrl;
    private boolean             exitIframe;
    private int                 sortOrder;
    private UUID                connectorId;
    private CheckoutOptionStatus status;
    private List<AdditionalFieldResponse> additionalFields;
    private LocalDateTime       createdAt;
    private LocalDateTime       updatedAt;

    public static CheckoutOptionResponse from(CheckoutOption o, boolean includeFields) {
        var be = o.getShop().getMerchant().getBusinessEntity();
        return CheckoutOptionResponse.builder()
                .id(o.getId())
                .shopId(o.getShop().getId())
                .shopName(be.getName())
                .name(o.getName())
                .customName(o.getCustomName())
                .paymentMethod(o.getPaymentMethod())
                .paymentType(o.getPaymentType())
                .currency(o.getCurrency())
                .minAmount(o.getMinAmount())
                .maxAmount(o.getMaxAmount())
                .predefinedAmount1(o.getPredefinedAmount1())
                .predefinedAmount2(o.getPredefinedAmount2())
                .predefinedAmount3(o.getPredefinedAmount3())
                .defaultAmount(o.getDefaultAmount())
                .customerCountry(o.getCustomerCountry())
                .routingGroup(o.getRoutingGroup())
                .footerText(o.getFooterText())
                .iconUrl(o.getIconUrl())
                .exitIframe(o.isExitIframe())
                .sortOrder(o.getSortOrder())
                .connectorId(o.getConnector() != null ? o.getConnector().getId() : null)
                .status(o.getStatus())
                .additionalFields(includeFields
                        ? o.getAdditionalFields().stream().map(AdditionalFieldResponse::from).toList()
                        : null)
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .build();
    }
}
