package com.payment.orchestration.checkout.dto;

import com.payment.orchestration.checkoutoption.enums.CheckoutAdditionalFieldType;
import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.payment.enums.CheckoutSessionStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class CheckoutPageResponse {

    private String               token;
    private CheckoutSessionStatus sessionStatus;
    private LocalDateTime        expiresAt;
    private PaymentInfo          payment;
    private ShopInfo             shop;
    private SettingsInfo         settings;
    private List<OptionInfo>     options;

    @Builder public record PaymentInfo(
            UUID   id,
            Long   amount,
            String currency,
            String type,
            String merchantOrderId,
            LocalDateTime createdAt
    ) {}

    @Builder public record ShopInfo(
            UUID   id,
            String name,
            String displayName
    ) {}

    @Builder public record SettingsInfo(
            boolean showLogo,
            boolean showShopInfo,
            boolean showDeclineReason,
            boolean showCreationDate,
            boolean exitIframe,
            boolean cancelButton,
            boolean backToShopButton,
            boolean skipCheckoutPage,
            int     checkoutTimeoutMinutes,
            int     resultPageRedirectTimeoutSec,
            String  checkoutThemeCode
    ) {}

    @Builder public record OptionInfo(
            UUID          id,
            String        name,
            String        customName,
            PaymentMethod paymentMethod,
            String        currency,
            BigDecimal    minAmount,
            BigDecimal    maxAmount,
            BigDecimal    predefinedAmount1,
            BigDecimal    predefinedAmount2,
            BigDecimal    predefinedAmount3,
            BigDecimal    defaultAmount,
            String        footerText,
            String        iconUrl,
            String        description,
            int           sortOrder,
            List<AdditionalFieldInfo> additionalFields
    ) {}

    @Builder public record AdditionalFieldInfo(
            CheckoutAdditionalFieldType fieldType,
            boolean                     required,
            int                         sortOrder
    ) {}
}
