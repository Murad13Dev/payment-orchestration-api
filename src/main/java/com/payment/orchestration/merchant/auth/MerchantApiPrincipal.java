package com.payment.orchestration.merchant.auth;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class MerchantApiPrincipal {

    private final UUID shopId;
    private final UUID apiKeyId;
    private final String shopName;
}
