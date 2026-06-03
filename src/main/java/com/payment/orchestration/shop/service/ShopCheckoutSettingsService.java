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
        ShopCheckoutSettings s = findOrThrow(shopId);

        s.setExitIframe(request.isExitIframe());
        s.setBackToShopButton(request.isBackToShopButton());
        s.setCancelButton(request.isCancelButton());
        s.setShowLogo(request.isShowLogo());
        s.setShowShopInfo(request.isShowShopInfo());
        s.setShowDeclineReason(request.isShowDeclineReason());
        s.setShowCreationDate(request.isShowCreationDate());
        s.setSkipCheckoutPage(request.isSkipCheckoutPage());
        s.setCustomerCards(request.isCustomerCards());
        s.setCustomerProfile(request.isCustomerProfile());
        s.setUseJwt(request.isUseJwt());
        s.setPreFillCheckoutFields(request.isPreFillCheckoutFields());
        s.setCheckoutTimeoutMinutes(request.getCheckoutTimeoutMinutes());
        s.setInProgressTimeoutSec(request.getInProgressTimeoutSec());
        s.setCascadingConfirmationTimeoutSec(request.getCascadingConfirmationTimeoutSec());
        s.setResultPageRedirectTimeoutSec(request.getResultPageRedirectTimeoutSec());
        s.setCheckoutUrl(request.getCheckoutUrl());
        s.setCheckoutThemeCode(request.getCheckoutThemeCode());

        return CheckoutSettingsResponse.from(settingsRepository.save(s));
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
