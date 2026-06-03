package com.payment.orchestration.apikey.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payment.orchestration.apikey.entity.ShopApiKey;
import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiKeyResponse {

    private UUID          id;
    private UUID          shopId;
    private String        shopName;
    private String        name;

    // Always present — first 12 chars + "****" mask
    private String        keyMasked;

    // Only present at creation — null in all subsequent responses
    private String        secretKeyPlaintext;

    private ApiKeyStatus  status;
    private LocalDateTime lastUsedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private static final int PREFIX_LEN = 12;

    public static ApiKeyResponse from(ShopApiKey key, String plaintext) {
        var be = key.getShop().getMerchant().getBusinessEntity();
        return ApiKeyResponse.builder()
                .id(key.getId())
                .shopId(key.getShop().getId())
                .shopName(be.getName())
                .name(key.getName())
                .keyMasked(key.getKeyPrefix() + "****")
                .secretKeyPlaintext(plaintext)
                .status(key.getStatus())
                .lastUsedAt(key.getLastUsedAt())
                .createdAt(key.getCreatedAt())
                .updatedAt(key.getUpdatedAt())
                .build();
    }
}
