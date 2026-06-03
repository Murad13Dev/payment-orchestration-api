package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.entity.ShopProcessingSettings;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ProcessingSettingsResponse {

    private UUID          id;
    private UUID          shopId;
    private boolean       acceptCardData;
    private boolean       terminalViaApi;
    private boolean       terminalAmountViaApi;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ProcessingSettingsResponse from(ShopProcessingSettings s) {
        return ProcessingSettingsResponse.builder()
                .id(s.getId())
                .shopId(s.getShop().getId())
                .acceptCardData(s.isAcceptCardData())
                .terminalViaApi(s.isTerminalViaApi())
                .terminalAmountViaApi(s.isTerminalAmountViaApi())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
