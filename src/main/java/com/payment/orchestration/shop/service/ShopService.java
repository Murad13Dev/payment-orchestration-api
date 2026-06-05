package com.payment.orchestration.shop.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.merchant.repository.MerchantRepository;
import com.payment.orchestration.shop.dto.CreateShopRequest;
import com.payment.orchestration.shop.dto.ShopResponse;
import com.payment.orchestration.shop.dto.ShopStatusUpdateRequest;
import com.payment.orchestration.shop.dto.UpdateShopRequest;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.enums.ShopStatus;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.shop.entity.ShopCheckoutSettings;
import com.payment.orchestration.shop.entity.ShopProcessingSettings;
import com.payment.orchestration.shop.repository.ShopCheckoutSettingsRepository;
import com.payment.orchestration.shop.repository.ShopProcessingSettingsRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShopService {

    private final ShopRepository                   shopRepository;
    private final MerchantRepository               merchantRepository;
    private final ShopProcessingSettingsRepository processingSettingsRepository;
    private final ShopCheckoutSettingsRepository   checkoutSettingsRepository;
    private final AuditLogService                  auditLogService;
    private final EncryptionService                encryptionService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public ShopResponse create(CreateShopRequest request) {
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MERCHANT_NOT_FOUND));

        String plainKey   = generateSigningKey();
        String prefix     = plainKey.substring(0, 12);
        String encrypted  = encryptionService.encrypt(plainKey);

        Shop shop = shopRepository.save(Shop.builder()
                .merchant(merchant)
                .name(request.getName())
                .displayName(request.getDisplayName())
                .url(request.getUrl())
                .addressCountry(request.getAddressCountry())
                .returnUrl(request.getReturnUrl())
                .webhookUrl(request.getWebhookUrl())
                .signingKey(encrypted)
                .signingKeyPrefix(prefix)
                .status(request.getStatus() != null ? request.getStatus() : ShopStatus.ACTIVE)
                .build());

        processingSettingsRepository.save(ShopProcessingSettings.defaultFor(shop));
        checkoutSettingsRepository.save(ShopCheckoutSettings.defaultFor(shop));

        auditLogService.log(AuditEntityType.SHOP, shop.getId(),
                AuditAction.CREATE, "Shop created: " + request.getName());
        return ShopResponse.from(shop, plainKey);
    }

    @Transactional(readOnly = true)
    public PageResponse<ShopResponse> list(UUID merchantId, ShopStatus status,
                                           String search, Pageable pageable) {
        String pattern = "%" + (search != null ? search.toLowerCase() : "") + "%";
        var page = merchantId != null
                ? shopRepository.findAllByMerchantWithFilters(merchantId, status, pattern, pageable)
                : shopRepository.findAllWithFilters(status, pattern, pageable);
        return PageResponse.from(page.map(s -> ShopResponse.from(s, null)));
    }

    @Transactional(readOnly = true)
    public ShopResponse getById(UUID id) {
        return ShopResponse.from(findOrThrow(id), null);
    }

    @Transactional
    public ShopResponse update(UUID id, UpdateShopRequest request) {
        Shop shop = findOrThrow(id);
        shop.setName(request.getName());
        shop.setDisplayName(request.getDisplayName());
        shop.setUrl(request.getUrl());
        shop.setAddressCountry(request.getAddressCountry());
        shop.setReturnUrl(request.getReturnUrl());
        shop.setWebhookUrl(request.getWebhookUrl());
        ShopResponse response = ShopResponse.from(shopRepository.save(shop), null);
        auditLogService.log(AuditEntityType.SHOP, id, AuditAction.UPDATE, "Shop updated: " + request.getName());
        return response;
    }

    @Transactional
    public ShopResponse updateStatus(UUID id, ShopStatusUpdateRequest request) {
        Shop shop = findOrThrow(id);
        shop.setStatus(request.getStatus());
        ShopResponse response = ShopResponse.from(shopRepository.save(shop), null);
        auditLogService.log(AuditEntityType.SHOP, id,
                AuditAction.STATUS_CHANGED, "Shop status changed to: " + request.getStatus());
        return response;
    }

    @Transactional
    public ShopResponse regenerateSigningKey(UUID id) {
        Shop shop = findOrThrow(id);
        String plainKey  = generateSigningKey();
        String prefix    = plainKey.substring(0, 12);
        String encrypted = encryptionService.encrypt(plainKey);
        shop.setSigningKey(encrypted);
        shop.setSigningKeyPrefix(prefix);
        shopRepository.save(shop);
        auditLogService.log(AuditEntityType.SHOP, id,
                AuditAction.SIGNING_KEY_REGENERATED, "Signing key regenerated for shop: " + shop.getName());
        return ShopResponse.from(shop, plainKey);
    }

    private Shop findOrThrow(UUID id) {
        return shopRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));
    }

    private String generateSigningKey() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return "sk_" + HexFormat.of().formatHex(bytes);
    }
}
