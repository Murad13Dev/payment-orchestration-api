package com.payment.orchestration.connector.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.enums.ConnectorStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConnectorResponse {

    private UUID            id;
    private UUID            shopId;
    private String          shopName;
    private UUID            pspTerminalId;
    private String          pspTerminalName;
    private String          providerName;
    private String          name;
    private String          paymentMethod;
    private String          terminalCurrency;
    private int             priority;
    private int             weight;
    private BigDecimal      dpMinCommission;
    private BigDecimal      dpCommissionPercent;
    private BigDecimal      wdMinCommission;
    private BigDecimal      wdCommissionPercent;
    private ConnectorStatus status;
    private List<ConnectorFilterResponse> filters;
    private LocalDateTime   createdAt;
    private LocalDateTime   updatedAt;

    public static ConnectorResponse from(ShopConnector c, boolean includeFilters) {
        var shopBe     = c.getShop().getMerchant().getBusinessEntity();
        var providerBe = c.getPspTerminal().getProvider().getBusinessEntity();

        return ConnectorResponse.builder()
                .id(c.getId())
                .shopId(c.getShop().getId())
                .shopName(shopBe.getName())
                .pspTerminalId(c.getPspTerminal().getId())
                .pspTerminalName(c.getPspTerminal().getName())
                .providerName(providerBe.getName())
                .name(c.getName())
                .paymentMethod(c.getPaymentMethod())
                .terminalCurrency(c.getTerminalCurrency())
                .priority(c.getPriority())
                .weight(c.getWeight())
                .dpMinCommission(c.getDpMinCommission())
                .dpCommissionPercent(c.getDpCommissionPercent())
                .wdMinCommission(c.getWdMinCommission())
                .wdCommissionPercent(c.getWdCommissionPercent())
                .status(c.getStatus())
                .filters(includeFilters
                        ? c.getFilters().stream().map(ConnectorFilterResponse::from).toList()
                        : null)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
