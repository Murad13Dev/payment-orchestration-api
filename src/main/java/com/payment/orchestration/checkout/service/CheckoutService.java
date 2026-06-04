package com.payment.orchestration.checkout.service;

import com.payment.orchestration.checkout.dto.*;
import com.payment.orchestration.checkoutoption.enums.CheckoutOptionStatus;
import com.payment.orchestration.checkoutoption.repository.CheckoutOptionRepository;
import org.springframework.data.domain.Pageable;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.payment.entity.CheckoutSession;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.enums.CheckoutSessionStatus;
import com.payment.orchestration.payment.enums.PaymentErrorCode;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.CheckoutSessionRepository;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.service.CascadeService;
import com.payment.orchestration.shop.repository.ShopCheckoutSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private static final Set<PaymentStatus> TERMINAL_STATUSES = Set.of(
            PaymentStatus.SUCCEEDED, PaymentStatus.FAILED, PaymentStatus.DECLINED,
            PaymentStatus.CANCELLED, PaymentStatus.EXPIRED, PaymentStatus.REFUNDED,
            PaymentStatus.PARTIALLY_REFUNDED
    );

    private final CheckoutSessionRepository      sessionRepository;
    private final PaymentRepository              paymentRepository;
    private final PaymentAttemptRepository       attemptRepository;
    private final ShopCheckoutSettingsRepository settingsRepository;
    private final CheckoutOptionRepository       optionRepository;
    private final CascadeService                 cascadeService;
    private final EncryptionService              encryptionService;

    @Transactional
    public CheckoutPageResponse getCheckoutPage(String token) {
        CheckoutSession session = loadActiveSession(token);
        Payment payment = session.getPayment();
        var shop = payment.getShop();

        var settings = settingsRepository.findByShopId(shop.getId()).orElseThrow();

        var options = optionRepository
                .findAllByShopWithFilters(shop.getId(), CheckoutOptionStatus.ENABLED, Pageable.unpaged())
                .getContent()
                .stream()
                .map(opt -> CheckoutPageResponse.OptionInfo.builder()
                        .id(opt.getId())
                        .name(opt.getName())
                        .customName(opt.getCustomName())
                        .paymentMethod(opt.getPaymentMethod())
                        .currency(opt.getCurrency())
                        .minAmount(opt.getMinAmount())
                        .maxAmount(opt.getMaxAmount())
                        .predefinedAmount1(opt.getPredefinedAmount1())
                        .predefinedAmount2(opt.getPredefinedAmount2())
                        .predefinedAmount3(opt.getPredefinedAmount3())
                        .defaultAmount(opt.getDefaultAmount())
                        .footerText(opt.getFooterText())
                        .iconUrl(opt.getIconUrl())
                        .description(opt.getDescription())
                        .sortOrder(opt.getSortOrder())
                        .additionalFields(opt.getAdditionalFields().stream()
                                .map(f -> CheckoutPageResponse.AdditionalFieldInfo.builder()
                                        .fieldType(f.getFieldType())
                                        .required(f.isRequired())
                                        .sortOrder(f.getSortOrder())
                                        .build())
                                .toList())
                        .build())
                .toList();

        return CheckoutPageResponse.builder()
                .token(session.getToken())
                .sessionStatus(session.getStatus())
                .expiresAt(session.getExpiresAt())
                .payment(CheckoutPageResponse.PaymentInfo.builder()
                        .id(payment.getId())
                        .amount(payment.getAmount())
                        .currency(payment.getCurrency())
                        .type(payment.getType().name())
                        .merchantOrderId(payment.getMerchantOrderId())
                        .createdAt(payment.getCreatedAt())
                        .build())
                .shop(CheckoutPageResponse.ShopInfo.builder()
                        .id(shop.getId())
                        .name(shop.getName())
                        .displayName(shop.getDisplayName())
                        .build())
                .settings(CheckoutPageResponse.SettingsInfo.builder()
                        .showLogo(settings.isShowLogo())
                        .showShopInfo(settings.isShowShopInfo())
                        .showDeclineReason(settings.isShowDeclineReason())
                        .showCreationDate(settings.isShowCreationDate())
                        .exitIframe(settings.isExitIframe())
                        .cancelButton(settings.isCancelButton())
                        .backToShopButton(settings.isBackToShopButton())
                        .skipCheckoutPage(settings.isSkipCheckoutPage())
                        .checkoutTimeoutMinutes(settings.getCheckoutTimeoutMinutes())
                        .resultPageRedirectTimeoutSec(settings.getResultPageRedirectTimeoutSec())
                        .checkoutThemeCode(settings.getCheckoutThemeCode())
                        .build())
                .options(options)
                .build();
    }

    @Transactional
    public ProcessCheckoutResponse processPayment(String token, ProcessCheckoutRequest request) {
        CheckoutSession session = loadActiveSession(token);
        Payment payment = session.getPayment();

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Payment is already being processed (status: " + payment.getStatus() + ")");
        }

        var option = optionRepository.findById(request.getCheckoutOptionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND));

        if (!option.getShop().getId().equals(payment.getShop().getId())
                || option.getStatus() != CheckoutOptionStatus.ENABLED) {
            throw new BusinessException(ErrorCode.CHECKOUT_OPTION_NOT_FOUND);
        }

        // Merge customer data from checkout form into payment
        var customer = request.getCustomer();
        if (customer != null) {
            if (customer.getEmail() != null && payment.getCustomerEmail() == null) {
                payment.setCustomerEmail(encryptionService.encrypt(customer.getEmail()));
            }
            if (customer.getPhone() != null && payment.getCustomerPhone() == null) {
                payment.setCustomerPhone(encryptionService.encrypt(customer.getPhone()));
            }
            if (customer.getCountry() != null && payment.getCustomerCountry() == null) {
                payment.setCustomerCountry(customer.getCountry());
            }
        }
        payment.setCheckoutOption(option);
        paymentRepository.save(payment);

        cascadeService.execute(payment.getId());

        // Reload to get final status after cascade
        payment = paymentRepository.findById(payment.getId()).orElseThrow();

        if (payment.getStatus() == PaymentStatus.SUCCEEDED) {
            session.setStatus(CheckoutSessionStatus.COMPLETED);
            sessionRepository.save(session);
        }

        return ProcessCheckoutResponse.builder()
                .paymentId(payment.getId())
                .status(payment.getStatus())
                .build();
    }

    @Transactional(readOnly = true)
    public CheckoutStatusResponse getStatus(String token) {
        CheckoutSession session = sessionRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        Payment payment = session.getPayment();
        boolean isTerminal = TERMINAL_STATUSES.contains(payment.getStatus());

        String redirectUrl = null;
        if (isTerminal && payment.getReturnUrl() != null) {
            redirectUrl = payment.getReturnUrl();
        }

        String errorCode    = null;
        String errorMessage = null;
        if (payment.getStatus() == PaymentStatus.FAILED
                || payment.getStatus() == PaymentStatus.DECLINED) {
            var lastAttempt = attemptRepository
                    .findTopByPaymentIdOrderByAttemptNumberDesc(payment.getId());
            if (lastAttempt.isPresent()) {
                PaymentErrorCode normalized = lastAttempt.get().getNormalizedErrorCode();
                if (normalized != null) {
                    errorCode    = normalized.name();
                    errorMessage = normalized.customerMessage();
                }
            }
        }

        return CheckoutStatusResponse.builder()
                .paymentId(payment.getId())
                .status(payment.getStatus())
                .terminal(isTerminal)
                .redirectUrl(redirectUrl)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
    }

    // -------------------------------------------------------------------------

    private CheckoutSession loadActiveSession(String token) {
        CheckoutSession session = sessionRepository.findByToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        if (session.isExpired()) {
            if (session.getStatus() == CheckoutSessionStatus.ACTIVE) {
                session.setStatus(CheckoutSessionStatus.EXPIRED);
                sessionRepository.save(session);
            }
            throw new ResponseStatusException(HttpStatus.GONE, "Checkout session has expired");
        }
        return session;
    }
}
