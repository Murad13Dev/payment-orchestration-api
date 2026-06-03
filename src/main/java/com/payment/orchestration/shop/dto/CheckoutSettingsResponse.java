package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.entity.ShopCheckoutSettings;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class CheckoutSettingsResponse {

    private UUID          id;
    private UUID          shopId;
    private List<String>  allowedPaymentMethods;
    private String        defaultLanguage;
    private String        successUrl;
    private String        cancelUrl;
    private String        webhookUrl;
    private String        logoUrl;
    private String        themeColor;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CheckoutSettingsResponse from(ShopCheckoutSettings s) {
        return CheckoutSettingsResponse.builder()
                .id(s.getId())
                .shopId(s.getShop().getId())
                .allowedPaymentMethods(s.getAllowedPaymentMethods())
                .defaultLanguage(s.getDefaultLanguage())
                .successUrl(s.getSuccessUrl())
                .cancelUrl(s.getCancelUrl())
                .webhookUrl(s.getWebhookUrl())
                .logoUrl(s.getLogoUrl())
                .themeColor(s.getThemeColor())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
