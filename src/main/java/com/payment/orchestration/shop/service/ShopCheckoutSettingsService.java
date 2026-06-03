package com.payment.orchestration.shop.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.shop.dto.CheckoutSettingsResponse;
import com.payment.orchestration.shop.dto.UpdateCheckoutSettingsRequest;
import com.payment.orchestration.shop.entity.ShopCheckoutSettings;
import com.payment.orchestration.shop.repository.ShopCheckoutSettingsRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShopCheckoutSettingsService {

    private final ShopCheckoutSettingsRepository settingsRepository;
    private final ShopRepository                 shopRepository;

    @Transactional(readOnly = true)
    public CheckoutSettingsResponse getByShopId(UUID shopId) {
        assertShopExists(shopId);
        return CheckoutSettingsResponse.from(findOrThrow(shopId));
    }

    @Transactional
    public CheckoutSettingsResponse update(UUID shopId, UpdateCheckoutSettingsRequest request) {
        assertShopExists(shopId);
        ShopCheckoutSettings settings = findOrThrow(shopId);

        settings.setAllowedPaymentMethods(request.getAllowedPaymentMethods());
        settings.setDefaultLanguage(request.getDefaultLanguage());
        settings.setSuccessUrl(request.getSuccessUrl());
        settings.setCancelUrl(request.getCancelUrl());
        settings.setWebhookUrl(request.getWebhookUrl());
        settings.setLogoUrl(request.getLogoUrl());
        settings.setThemeColor(request.getThemeColor());

        return CheckoutSettingsResponse.from(settingsRepository.save(settings));
    }

    private ShopCheckoutSettings findOrThrow(UUID shopId) {
        return settingsRepository.findByShopId(shopId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));
    }

    private void assertShopExists(UUID shopId) {
        if (!shopRepository.existsById(shopId)) {
            throw new BusinessException(ErrorCode.SHOP_NOT_FOUND);
        }
    }
}
