package com.payment.orchestration.apikey.service;

import com.payment.orchestration.apikey.dto.ApiKeyResponse;
import com.payment.orchestration.apikey.dto.ApiKeyStatusUpdateRequest;
import com.payment.orchestration.apikey.dto.CreateApiKeyRequest;
import com.payment.orchestration.apikey.entity.ShopApiKey;
import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import com.payment.orchestration.apikey.repository.ShopApiKeyRepository;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private static final int    KEY_BYTES   = 32;
    private static final String SECRET_PFX  = "sk_";
    private static final String PUBLIC_PFX  = "pk_";
    private static final int    PREFIX_LEN  = 12;
    private static final int    SUFFIX_LEN  = 4;

    private final ShopApiKeyRepository apiKeyRepository;
    private final ShopRepository       shopRepository;
    private final AuditLogService      auditLogService;
    private final EncryptionService    encryptionService;
    private final SecureRandom         secureRandom = new SecureRandom();

    @Transactional
    public ApiKeyResponse create(CreateApiKeyRequest request) {
        var shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        String secretKey = generateKey(SECRET_PFX);
        String publicKey = generateKey(PUBLIC_PFX);
        String prefix    = secretKey.substring(0, PREFIX_LEN);
        String suffix    = secretKey.substring(secretKey.length() - SUFFIX_LEN);
        String hash      = sha256Hex(secretKey);

        ShopApiKey apiKey = ShopApiKey.builder()
                .shop(shop)
                .name(request.getName())
                .publicKey(publicKey)
                .keyPrefix(prefix)
                .keySuffix(suffix)
                .secretHash(hash)
                .secretEncrypted(encryptionService.encrypt(secretKey))
                .status(ApiKeyStatus.ACTIVE)
                .build();

        ApiKeyResponse response = ApiKeyResponse.from(apiKeyRepository.save(apiKey), secretKey);
        auditLogService.log(AuditEntityType.API_KEY, apiKey.getId(),
                AuditAction.CREATE, "API key created: " + request.getName());
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<ApiKeyResponse> list(UUID shopId, ApiKeyStatus status, Pageable pageable) {
        var page = shopId != null
                ? apiKeyRepository.findAllByShopWithFilters(shopId, status, pageable)
                : apiKeyRepository.findAllWithFilters(status, pageable);
        return PageResponse.from(page.map(k -> ApiKeyResponse.from(k, null)));
    }

    @Transactional(readOnly = true)
    public ApiKeyResponse getById(UUID id) {
        return ApiKeyResponse.from(findOrThrow(id), null);
    }

    @Transactional
    public ApiKeyResponse updateStatus(UUID id, ApiKeyStatusUpdateRequest request) {
        ShopApiKey key = findOrThrow(id);
        key.setStatus(request.getStatus());
        ApiKeyResponse response = ApiKeyResponse.from(apiKeyRepository.save(key), null);
        auditLogService.log(AuditEntityType.API_KEY, id,
                AuditAction.STATUS_CHANGED, "API key status changed to: " + request.getStatus());
        return response;
    }

    private ShopApiKey findOrThrow(UUID id) {
        return apiKeyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.API_KEY_NOT_FOUND));
    }

    private String generateKey(String prefix) {
        byte[] bytes = new byte[KEY_BYTES];
        secureRandom.nextBytes(bytes);
        return prefix + HexFormat.of().formatHex(bytes);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
