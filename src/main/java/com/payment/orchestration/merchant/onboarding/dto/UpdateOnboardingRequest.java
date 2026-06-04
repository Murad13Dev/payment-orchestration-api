package com.payment.orchestration.merchant.onboarding.dto;

import com.payment.orchestration.merchant.enums.MerchantOnboardingStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateOnboardingRequest(
        MerchantOnboardingStatus status,

        @Size(max = 255) String technicalContactName,
        @Email @Size(max = 255) String technicalContactEmail,
        @Size(max = 50) String technicalContactPhone
) {}
