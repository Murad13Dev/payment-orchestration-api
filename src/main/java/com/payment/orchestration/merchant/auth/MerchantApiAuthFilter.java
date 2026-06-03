package com.payment.orchestration.merchant.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.apikey.entity.ShopApiKey;
import com.payment.orchestration.apikey.enums.ApiKeyStatus;
import com.payment.orchestration.apikey.repository.ShopApiKeyRepository;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.shop.enums.ShopStatus;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class MerchantApiAuthFilter extends OncePerRequestFilter {

    private static final String HEADER_API_KEY   = "X-Api-Key";
    private static final String HEADER_SIGNATURE = "X-Signature";
    private static final String HEADER_TIMESTAMP = "X-Timestamp";
    private static final long   CLOCK_SKEW_SEC   = 300; // ±5 minutes

    private static final AntPathRequestMatcher MERCHANT_PATH =
            new AntPathRequestMatcher("/v1/**");

    private final ShopApiKeyRepository  apiKeyRepository;
    private final EncryptionService     encryptionService;
    private final MerchantSignatureService signatureService;
    private final ReplayProtectionService  replayProtection;
    private final ObjectMapper          objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !MERCHANT_PATH.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        byte[] body = request.getInputStream().readAllBytes();
        CachedBodyHttpServletRequest wrapped = new CachedBodyHttpServletRequest(request, body);

        String publicKey    = request.getHeader(HEADER_API_KEY);
        String signature    = request.getHeader(HEADER_SIGNATURE);
        String timestampStr = request.getHeader(HEADER_TIMESTAMP);

        if (publicKey == null || signature == null || timestampStr == null) {
            reject(response, ErrorCode.MERCHANT_API_KEY_INVALID);
            return;
        }

        long timestamp;
        try {
            timestamp = Long.parseLong(timestampStr);
        } catch (NumberFormatException e) {
            reject(response, ErrorCode.MERCHANT_TIMESTAMP_EXPIRED);
            return;
        }

        if (Math.abs(Instant.now().getEpochSecond() - timestamp) > CLOCK_SKEW_SEC) {
            reject(response, ErrorCode.MERCHANT_TIMESTAMP_EXPIRED);
            return;
        }

        ShopApiKey apiKey = apiKeyRepository.findByPublicKeyWithShop(publicKey).orElse(null);
        if (apiKey == null) {
            reject(response, ErrorCode.MERCHANT_API_KEY_INVALID);
            return;
        }

        if (apiKey.getStatus() != ApiKeyStatus.ACTIVE) {
            reject(response, ErrorCode.MERCHANT_API_KEY_DISABLED);
            return;
        }

        if (apiKey.getShop().getStatus() != ShopStatus.ACTIVE) {
            reject(response, ErrorCode.MERCHANT_SHOP_INACTIVE);
            return;
        }

        if (apiKey.getSecretEncrypted() == null) {
            reject(response, ErrorCode.MERCHANT_API_KEY_INVALID);
            return;
        }

        String rawSecret = encryptionService.decrypt(apiKey.getSecretEncrypted());
        if (!signatureService.verify(rawSecret, timestampStr, body, signature)) {
            reject(response, ErrorCode.MERCHANT_SIGNATURE_INVALID);
            return;
        }

        if (replayProtection.isReplay(apiKey.getId(), timestampStr)) {
            reject(response, ErrorCode.MERCHANT_REPLAY_DETECTED);
            return;
        }

        MerchantApiPrincipal principal = new MerchantApiPrincipal(
                apiKey.getShop().getId(),
                apiKey.getId(),
                apiKey.getShop().getName()
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of())
        );

        chain.doFilter(wrapped, response);
    }

    private void reject(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(code.getHttpStatus().value());
        objectMapper.writeValue(response.getWriter(), Map.of(
                "success",   false,
                "message",   code.getMessage(),
                "errorCode", code.getCode()
        ));
    }
}
