package com.payment.orchestration.shop.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.enums.ShopStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ShopResponse {

    private UUID       id;
    private UUID       merchantId;
    private String     merchantName;
    private String     name;
    private String     displayName;
    private String     url;
    private String     addressCountry;
    private String     returnUrl;
    private String     webhookUrl;
    private ShopStatus status;

    /** e.g. "sk_a1b2c3d4****" — prefix is always plain text, encrypted key is never sent */
    private String signingKeyMasked;

    /** Only present at creation and regeneration time */
    private String signingKeyPlaintext;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ShopResponse from(Shop shop, String signingKeyPlaintext) {
        var be = shop.getMerchant().getBusinessEntity();
        return ShopResponse.builder()
                .id(shop.getId())
                .merchantId(shop.getMerchant().getId())
                .merchantName(be.getName())
                .name(shop.getName())
                .displayName(shop.getDisplayName())
                .url(shop.getUrl())
                .addressCountry(shop.getAddressCountry())
                .returnUrl(shop.getReturnUrl())
                .webhookUrl(shop.getWebhookUrl())
                .status(shop.getStatus())
                .signingKeyMasked(maskFromPrefix(shop.getSigningKeyPrefix()))
                .signingKeyPlaintext(signingKeyPlaintext)
                .createdAt(shop.getCreatedAt())
                .updatedAt(shop.getUpdatedAt())
                .build();
    }

    private static String maskFromPrefix(String prefix) {
        return (prefix != null ? prefix : "sk_") + "****";
    }
}
