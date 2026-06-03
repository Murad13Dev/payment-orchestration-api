package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.entity.ShopProcessingSettings;
import com.payment.orchestration.shop.enums.CaptureMode;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ProcessingSettingsResponse {

    private UUID          id;
    private UUID          shopId;
    private String        defaultCurrency;
    private BigDecimal    minAmount;
    private BigDecimal    maxAmount;
    private CaptureMode   captureMode;
    private boolean       threeDsEnabled;
    private boolean       retryEnabled;
    private int           retryAttempts;
    private String        descriptor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ProcessingSettingsResponse from(ShopProcessingSettings s) {
        return ProcessingSettingsResponse.builder()
                .id(s.getId())
                .shopId(s.getShop().getId())
                .defaultCurrency(s.getDefaultCurrency())
                .minAmount(s.getMinAmount())
                .maxAmount(s.getMaxAmount())
                .captureMode(s.getCaptureMode())
                .threeDsEnabled(s.isThreeDsEnabled())
                .retryEnabled(s.isRetryEnabled())
                .retryAttempts(s.getRetryAttempts())
                .descriptor(s.getDescriptor())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
