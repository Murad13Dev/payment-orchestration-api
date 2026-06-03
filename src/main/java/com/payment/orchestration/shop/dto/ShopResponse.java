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
    private String     description;
    private String     url;
    private ShopStatus status;

    // Masked key shown in list/detail (e.g. "sk_a1b2c3d4****")
    private String signingKeyMasked;

    // Full key — only set at creation and regeneration, null otherwise
    private String signingKeyPlaintext;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private static final int MASK_VISIBLE_CHARS = 12;

    public static ShopResponse from(Shop shop, String signingKeyPlaintext) {
        var be = shop.getMerchant().getBusinessEntity();
        String masked = maskKey(shop.getSigningKey());
        return ShopResponse.builder()
                .id(shop.getId())
                .merchantId(shop.getMerchant().getId())
                .merchantName(be.getName())
                .name(shop.getName())
                .description(shop.getDescription())
                .url(shop.getUrl())
                .status(shop.getStatus())
                .signingKeyMasked(masked)
                .signingKeyPlaintext(signingKeyPlaintext)
                .createdAt(shop.getCreatedAt())
                .updatedAt(shop.getUpdatedAt())
                .build();
    }

    private static String maskKey(String key) {
        if (key == null || key.length() <= MASK_VISIBLE_CHARS) return key;
        return key.substring(0, MASK_VISIBLE_CHARS) + "****";
    }
}
