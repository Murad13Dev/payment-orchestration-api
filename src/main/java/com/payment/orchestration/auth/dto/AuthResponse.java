package com.payment.orchestration.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private final boolean requiresTwoFa;

    // Present only when requiresTwoFa = true
    private final String tempToken;

    // Present only when requiresTwoFa = false
    private final String accessToken;
    private final String refreshToken;
    private final String tokenType;

    // Seconds until access token expires
    private final Long expiresIn;
}
