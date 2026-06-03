package com.payment.orchestration.payment.service;

import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.payment.service.CascadeService;
import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.risk.model.RiskContext;
import com.payment.orchestration.risk.service.RiskEvaluationService;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import com.payment.orchestration.checkoutoption.repository.CheckoutOptionRepository;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import com.payment.orchestration.payment.dto.CreatePaymentRequest;
import com.payment.orchestration.payment.dto.CreatePaymentResponse;
import com.payment.orchestration.payment.entity.CheckoutSession;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.CheckoutSessionStatus;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.CheckoutSessionRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.shop.repository.ShopCheckoutSettingsRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final int    DEFAULT_CHECKOUT_TIMEOUT_MINUTES = 30;
    private static final int    TOKEN_BYTES                      = 32;

    @Value("${app.checkout.base-url:http://localhost:8080/api}")
    private String checkoutBaseUrl;

    private final PaymentRepository            paymentRepository;
    private final CheckoutSessionRepository    sessionRepository;
    private final ShopRepository               shopRepository;
    private final ShopCheckoutSettingsRepository checkoutSettingsRepository;
    private final CheckoutOptionRepository     checkoutOptionRepository;
    private final PaymentStateMachineService   stateMachine;
    private final EncryptionService            encryptionService;
    private final CascadeService               cascadeService;
    private final RiskEvaluationService        riskEvaluationService;
    private final SecureRandom                 secureRandom = new SecureRandom();

    @Transactional
    public CreatePaymentResponse create(CreatePaymentRequest request, MerchantApiPrincipal principal) {

        var shop = shopRepository.findById(principal.getShopId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        if (paymentRepository.findByShopIdAndMerchantOrderId(shop.getId(), request.getMerchantOrderId()).isPresent()) {
            throw new BusinessException(ErrorCode.PAYMENT_DUPLICATE_ORDER);
        }

        // Risk evaluation — runs before payment record is created
        var customer = request.getCustomer();
        RiskDecision riskDecision = riskEvaluationService.evaluate(RiskContext.builder()
                .shopId(shop.getId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .customerEmailPlain(customer != null ? customer.getEmail() : null)
                .customerCountry(customer != null ? customer.getCountry() : null)
                .customerIp(customer != null ? customer.getIp() : null)
                .build());

        if (riskDecision == RiskDecision.BLOCK) {
            throw new BusinessException(ErrorCode.RISK_BLOCKED);
        }

        var checkoutOption = resolveCheckoutOption(request, principal.getShopId());

        var payment = Payment.builder()
                .shop(shop)
                .merchantOrderId(request.getMerchantOrderId())
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .type(request.getType() != null ? request.getType() : PaymentType.DEPOSIT)
                .paymentMethod(request.getPaymentMethod())
                .description(request.getDescription())
                .returnUrl(request.getReturnUrl())
                .webhookUrl(request.getWebhookUrl() != null ? request.getWebhookUrl() : shop.getWebhookUrl())
                .checkoutOption(checkoutOption)
                .routingGroup(request.getRoutingGroup())
                .customerEmail(customer != null && customer.getEmail() != null
                        ? encryptionService.encrypt(customer.getEmail()) : null)
                .customerPhone(customer != null && customer.getPhone() != null
                        ? encryptionService.encrypt(customer.getPhone()) : null)
                .customerIp(customer != null ? customer.getIp() : null)
                .customerCountry(customer != null ? customer.getCountry() : null)
                .metadata(request.getMetadata())
                .riskDecision(riskDecision)
                .build();

        payment = paymentRepository.save(payment);
        riskEvaluationService.saveCheck(payment.getId(), shop.getId(), riskDecision, null);
        payment = stateMachine.transition(payment, PaymentStatus.PENDING, PaymentEventActor.MERCHANT);

        int timeoutMinutes = checkoutSettingsRepository
                .findByShopId(shop.getId())
                .map(s -> s.getCheckoutTimeoutMinutes())
                .orElse(DEFAULT_CHECKOUT_TIMEOUT_MINUTES);

        var session = sessionRepository.save(CheckoutSession.builder()
                .payment(payment)
                .token(generateToken())
                .status(CheckoutSessionStatus.ACTIVE)
                .expiresAt(LocalDateTime.now().plusMinutes(timeoutMinutes))
                .build());

        String checkoutUrl = checkoutBaseUrl + "/checkout/" + session.getToken();

        // Auto-execute cascade if merchant configured skipCheckoutPage
        boolean skipCheckout = checkoutSettingsRepository
                .findByShopId(shop.getId())
                .map(s -> s.isSkipCheckoutPage())
                .orElse(false);
        if (skipCheckout) {
            cascadeService.execute(payment.getId());
        }

        return CreatePaymentResponse.from(payment, session, checkoutUrl);
    }

    @Transactional(readOnly = true)
    public Payment findById(java.util.UUID id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
    }

    private com.payment.orchestration.checkoutoption.entity.CheckoutOption resolveCheckoutOption(
            CreatePaymentRequest request, java.util.UUID shopId) {

        if (request.getCheckoutOptionId() == null) return null;

        var option = checkoutOptionRepository.findById(request.getCheckoutOptionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND));

        if (!option.getShop().getId().equals(shopId)) {
            throw new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND);
        }
        if (option.getStatus() != CheckoutOptionStatus.ENABLED) {
            throw new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND,
                    "Checkout option is not active");
        }
        return option;
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
