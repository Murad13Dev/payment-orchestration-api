package com.payment.orchestration.shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCheckoutSettingsRequest {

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

    @Min(1) private int checkoutTimeoutMinutes;
    @Min(1) private int inProgressTimeoutSec;
    @Min(1) private int cascadingConfirmationTimeoutSec;
    @Min(1) private int resultPageRedirectTimeoutSec;

    @Size(max = 500)
    private String checkoutUrl;

    @Size(max = 100)
    private String checkoutThemeCode;
}
