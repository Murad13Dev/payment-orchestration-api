package com.payment.orchestration.shop.dto;

import com.payment.orchestration.shop.entity.ShopCheckoutSettings;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class CheckoutSettingsResponse {

    private UUID    id;
    private UUID    shopId;
    private boolean exitIframe;
    private boolean backToShopButton;
    private boolean cancelButton;
    private boolean showLogo;
    private boolean showShopInfo;
    private boolean showDeclineReason;
    private boolean showCreationDate;
    private boolean skipCheckoutPage;
    private boolean customerCards;
    private boolean customerProfile;
    private boolean useJwt;
    private boolean preFillCheckoutFields;
    private int     checkoutTimeoutMinutes;
    private int     inProgressTimeoutSec;
    private int     cascadingConfirmationTimeoutSec;
    private int     resultPageRedirectTimeoutSec;
    private String  checkoutUrl;
    private String  checkoutThemeCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CheckoutSettingsResponse from(ShopCheckoutSettings s) {
        return CheckoutSettingsResponse.builder()
                .id(s.getId())
                .shopId(s.getShop().getId())
                .exitIframe(s.isExitIframe())
                .backToShopButton(s.isBackToShopButton())
                .cancelButton(s.isCancelButton())
                .showLogo(s.isShowLogo())
                .showShopInfo(s.isShowShopInfo())
                .showDeclineReason(s.isShowDeclineReason())
                .showCreationDate(s.isShowCreationDate())
                .skipCheckoutPage(s.isSkipCheckoutPage())
                .customerCards(s.isCustomerCards())
                .customerProfile(s.isCustomerProfile())
                .useJwt(s.isUseJwt())
                .preFillCheckoutFields(s.isPreFillCheckoutFields())
                .checkoutTimeoutMinutes(s.getCheckoutTimeoutMinutes())
                .inProgressTimeoutSec(s.getInProgressTimeoutSec())
                .cascadingConfirmationTimeoutSec(s.getCascadingConfirmationTimeoutSec())
                .resultPageRedirectTimeoutSec(s.getResultPageRedirectTimeoutSec())
                .checkoutUrl(s.getCheckoutUrl())
                .checkoutThemeCode(s.getCheckoutThemeCode())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
