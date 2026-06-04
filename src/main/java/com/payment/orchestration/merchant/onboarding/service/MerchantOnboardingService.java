package com.payment.orchestration.merchant.onboarding.service;

import com.payment.orchestration.apikey.repository.ShopApiKeyRepository;
import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.auth.security.AdminPrincipal;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.merchant.dto.MerchantResponse;
import com.payment.orchestration.merchant.entity.Merchant;
import com.payment.orchestration.merchant.enums.MerchantOnboardingStatus;
import com.payment.orchestration.merchant.onboarding.dto.IntegrationGuide;
import com.payment.orchestration.merchant.onboarding.dto.UpdateOnboardingRequest;
import com.payment.orchestration.merchant.onboarding.dto.WebhookValidationResult;
import com.payment.orchestration.merchant.repository.MerchantRepository;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantOnboardingService {

    @Value("${app.checkout.base-url:http://localhost:8080/api}")
    private String checkoutBaseUrl;

    private final MerchantRepository  merchantRepository;
    private final ShopRepository      shopRepository;
    private final ShopApiKeyRepository apiKeyRepository;
    private final AuditLogService     auditLogService;

    @Qualifier("webhookRestClient")
    private final RestClient          webhookRestClient;

    @Transactional
    public MerchantResponse updateOnboarding(UUID merchantId,
                                              UpdateOnboardingRequest request,
                                              AdminPrincipal actor) {
        Merchant merchant = findOrThrow(merchantId);

        if (request.status() != null) merchant.setOnboardingStatus(request.status());
        if (request.technicalContactName()  != null) merchant.setTechnicalContactName(request.technicalContactName());
        if (request.technicalContactEmail() != null) merchant.setTechnicalContactEmail(request.technicalContactEmail());
        if (request.technicalContactPhone() != null) merchant.setTechnicalContactPhone(request.technicalContactPhone());

        merchantRepository.save(merchant);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.MERCHANT, merchantId,
                AuditAction.UPDATE,
                "Onboarding updated: status=" + merchant.getOnboardingStatus()
                        + " by " + actor.getEmail());

        return MerchantResponse.from(merchant);
    }

    @Transactional
    public WebhookValidationResult validateWebhook(UUID merchantId, AdminPrincipal actor) {
        Merchant merchant = findOrThrow(merchantId);

        var shops = shopRepository.findByMerchantId(merchantId);
        String webhookUrl = shops.stream()
                .map(Shop::getWebhookUrl)
                .filter(url -> url != null && !url.isBlank())
                .findFirst()
                .orElse(null);

        if (webhookUrl == null) {
            return new WebhookValidationResult(null, false, null,
                    "No webhook URL configured on any shop for this merchant.");
        }

        boolean reachable = false;
        Integer httpStatus = null;
        String  message;

        try {
            var response = webhookRestClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Test-Ping", "true")
                    .header("X-Merchant-Id", merchantId.toString())
                    .body("{\"eventType\":\"PING\",\"merchantId\":\"" + merchantId + "\"}")
                    .retrieve()
                    .toEntity(String.class);

            httpStatus = response.getStatusCode().value();
            reachable  = response.getStatusCode().is2xxSuccessful();
            message    = reachable
                    ? "Webhook URL is reachable and returned " + httpStatus
                    : "Webhook URL returned non-2xx: " + httpStatus;
        } catch (Exception e) {
            message = "Webhook URL unreachable: " + e.getMessage();
        }

        if (reachable) {
            merchant.setWebhookValidatedAt(LocalDateTime.now());
            merchantRepository.save(merchant);
        }

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.MERCHANT, merchantId,
                AuditAction.UPDATE,
                "Webhook validation: url=" + webhookUrl + " reachable=" + reachable);

        return new WebhookValidationResult(webhookUrl, reachable, httpStatus, message);
    }

    @Transactional
    public MerchantResponse setTestMode(UUID shopId, boolean testMode, AdminPrincipal actor) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        shop.setTestMode(testMode);
        shopRepository.save(shop);

        Merchant merchant = shop.getMerchant();
        if (testMode && merchant.getOnboardingStatus() == MerchantOnboardingStatus.CONFIGURED) {
            merchant.setOnboardingStatus(MerchantOnboardingStatus.TESTING);
            merchantRepository.save(merchant);
        }

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.MERCHANT, merchant.getId(),
                AuditAction.UPDATE,
                "Shop " + shopId + " testMode=" + testMode + " set by " + actor.getEmail());

        return MerchantResponse.from(merchant);
    }

    @Transactional
    public MerchantResponse goLive(UUID merchantId, AdminPrincipal actor) {
        Merchant merchant = findOrThrow(merchantId);

        var shops = shopRepository.findByMerchantId(merchantId);

        if (shops.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Merchant must have at least one shop before going live.");
        }

        boolean hasWebhook = shops.stream()
                .anyMatch(s -> s.getWebhookUrl() != null && !s.getWebhookUrl().isBlank());
        if (!hasWebhook) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "At least one shop must have a webhook URL configured.");
        }

        if (merchant.getWebhookValidatedAt() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Webhook URL must be validated before going live. "
                            + "Call POST /admin/merchants/{id}/validate-webhook first.");
        }

        boolean hasActiveApiKey = shops.stream()
                .anyMatch(s -> apiKeyRepository.existsByShopIdAndStatus(
                        s.getId(),
                        com.payment.orchestration.apikey.enums.ApiKeyStatus.ACTIVE));
        if (!hasActiveApiKey) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "At least one active API key must exist for a shop.");
        }

        // Disable test mode on all shops
        shops.forEach(s -> {
            s.setTestMode(false);
            shopRepository.save(s);
        });

        merchant.setOnboardingStatus(MerchantOnboardingStatus.LIVE);
        merchant.setGoLiveAt(LocalDateTime.now());
        merchantRepository.save(merchant);

        auditLogService.log(actor.getId(), actor.getEmail(),
                AuditEntityType.MERCHANT, merchantId,
                AuditAction.STATUS_CHANGED,
                "Merchant activated for live processing by " + actor.getEmail());

        log.info("Merchant {} went live, approved by {}", merchantId, actor.getEmail());
        return MerchantResponse.from(merchant);
    }

    public IntegrationGuide integrationGuide(UUID merchantId) {
        Merchant merchant = findOrThrow(merchantId);
        var shops = shopRepository.findByMerchantId(merchantId);
        UUID shopId = shops.isEmpty() ? null : shops.get(0).getId();

        String mid = merchantId.toString();
        String sid = shopId != null ? shopId.toString() : "<shop-id>";

        return new IntegrationGuide(
                mid, sid,
                List.of(
                        new IntegrationGuide.Step(1, "Create a shop",
                                "POST /api/admin/shops with merchantId=" + mid),
                        new IntegrationGuide.Step(2, "Generate an API key",
                                "POST /api/admin/api-keys with shopId=<shop-id>. Store the secret — it will not be shown again."),
                        new IntegrationGuide.Step(3, "Configure webhook URL",
                                "PATCH /api/admin/shops/<shop-id> with webhookUrl=<your-endpoint>"),
                        new IntegrationGuide.Step(4, "Validate webhook",
                                "POST /api/admin/merchants/" + mid + "/validate-webhook — we will send a test ping"),
                        new IntegrationGuide.Step(5, "Enable test mode",
                                "POST /api/admin/merchants/" + mid + "/shops/<shop-id>/test-mode?enabled=true"),
                        new IntegrationGuide.Step(6, "Create a test payment",
                                "POST /api/v1/payments using your API key. Payment will route to mock adapter."),
                        new IntegrationGuide.Step(7, "Go live",
                                "POST /api/admin/merchants/" + mid + "/go-live after all tests pass.")
                ),
                createPaymentSample(sid),
                webhookVerificationSample(),
                List.of("https://github.com/payment-orchestration/sdk-java",
                        "https://github.com/payment-orchestration/sdk-node"),
                checkoutBaseUrl.replace("/api", ""),
                checkoutBaseUrl
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Merchant findOrThrow(UUID id) {
        return merchantRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MERCHANT_NOT_FOUND));
    }

    private String createPaymentSample(String shopId) {
        return """
                POST /api/v1/payments
                Authorization: Bearer <your-api-key>
                X-Idempotency-Key: <unique-key>
                Content-Type: application/json

                {
                  "merchantOrderId": "ORDER-001",
                  "amount": 1000,
                  "currency": "USD",
                  "type": "DEPOSIT",
                  "customer": {
                    "email": "customer@example.com",
                    "country": "US"
                  },
                  "returnUrl": "https://yoursite.com/return",
                  "webhookUrl": "https://yoursite.com/webhook"
                }
                """;
    }

    private String webhookVerificationSample() {
        return """
                // Java — verify X-Signature header
                import javax.crypto.Mac;
                import javax.crypto.spec.SecretKeySpec;

                public boolean verifySignature(String signingKey, String payload, String signature) {
                    try {
                        Mac mac = Mac.getInstance("HmacSHA256");
                        mac.init(new SecretKeySpec(signingKey.getBytes(), "HmacSHA256"));
                        byte[] hash = mac.doFinal(payload.getBytes());
                        String expected = HexFormat.of().formatHex(hash);
                        return expected.equals(signature);
                    } catch (Exception e) { return false; }
                }

                // JavaScript (Node.js)
                const crypto = require('crypto');
                function verifySignature(signingKey, payload, signature) {
                  const expected = crypto.createHmac('sha256', signingKey)
                    .update(payload).digest('hex');
                  return crypto.timingSafeEqual(
                    Buffer.from(expected), Buffer.from(signature));
                }
                """;
    }
}
