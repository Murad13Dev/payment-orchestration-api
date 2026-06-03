package com.payment.orchestration.shop.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.shop.dto.ProcessingSettingsResponse;
import com.payment.orchestration.shop.dto.UpdateProcessingSettingsRequest;
import com.payment.orchestration.shop.entity.ShopProcessingSettings;
import com.payment.orchestration.shop.repository.ShopProcessingSettingsRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShopProcessingSettingsService {

    private final ShopProcessingSettingsRepository settingsRepository;
    private final ShopRepository                   shopRepository;

    @Transactional(readOnly = true)
    public ProcessingSettingsResponse getByShopId(UUID shopId) {
        assertShopExists(shopId);
        return ProcessingSettingsResponse.from(findOrThrow(shopId));
    }

    @Transactional
    public ProcessingSettingsResponse update(UUID shopId, UpdateProcessingSettingsRequest request) {
        assertShopExists(shopId);
        ShopProcessingSettings settings = findOrThrow(shopId);

        settings.setDefaultCurrency(request.getDefaultCurrency().toUpperCase());
        settings.setMinAmount(request.getMinAmount());
        settings.setMaxAmount(request.getMaxAmount());
        settings.setCaptureMode(request.getCaptureMode());
        settings.setThreeDsEnabled(request.isThreeDsEnabled());
        settings.setRetryEnabled(request.isRetryEnabled());
        settings.setRetryAttempts(request.getRetryAttempts());
        settings.setDescriptor(request.getDescriptor());

        return ProcessingSettingsResponse.from(settingsRepository.save(settings));
    }

    private ShopProcessingSettings findOrThrow(UUID shopId) {
        return settingsRepository.findByShopId(shopId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));
    }

    private void assertShopExists(UUID shopId) {
        if (!shopRepository.existsById(shopId)) {
            throw new BusinessException(ErrorCode.SHOP_NOT_FOUND);
        }
    }
}
