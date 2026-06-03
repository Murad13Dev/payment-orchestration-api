package com.payment.orchestration.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    @Value("${app.rate-limit.merchant-api-rpm:100}")
    private int merchantApiRpm;

    @Value("${app.rate-limit.ip-rpm:200}")
    private int ipRpm;

    @Value("${app.rate-limit.login-attempts:10}")
    private int loginAttempts;

    @Value("${app.rate-limit.two-fa-attempts:5}")
    private int twoFaAttempts;

    @Value("${app.rate-limit.checkout-pay-attempts:10}")
    private int checkoutPayAttempts;

    private final RateLimitService rateLimitService;
    private final ObjectMapper     objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                              HttpServletResponse response,
                              Object handler) throws Exception {

        String path = request.getServletPath();
        String ip   = resolveIp(request);

        // 1. Login: 10 attempts / 15 min per IP
        if (path.equals("/admin/auth/login") && "POST".equalsIgnoreCase(request.getMethod())) {
            return enforce(rateLimitService.check("login:" + ip, loginAttempts, 900), response);
        }

        // 2. 2FA verify: 5 attempts / 15 min per IP
        if (path.equals("/admin/auth/2fa/verify") && "POST".equalsIgnoreCase(request.getMethod())) {
            return enforce(rateLimitService.check("2fa:" + ip, twoFaAttempts, 900), response);
        }

        // 3. Checkout pay: 10 attempts / 5 min per token
        if (path.matches("/checkout/[^/]+/pay") && "POST".equalsIgnoreCase(request.getMethod())) {
            String token = extractCheckoutToken(path);
            return enforce(rateLimitService.check("checkout:" + token, checkoutPayAttempts, 300), response);
        }

        // 4. Merchant API: 100 req/min per API key
        if (path.startsWith("/v1/")) {
            String apiKey = request.getHeader("X-Api-Key");
            if (apiKey != null) {
                if (!enforce(rateLimitService.check("merchant:" + apiKey, merchantApiRpm, 60), response)) {
                    return false;
                }
            }
            // Also IP-based for /v1/**
            return enforce(rateLimitService.check("ip_v1:" + ip, ipRpm, 60), response);
        }

        // 5. IP rate limit for checkout endpoints
        if (path.startsWith("/checkout/")) {
            return enforce(rateLimitService.check("ip_checkout:" + ip, ipRpm, 60), response);
        }

        return true;
    }

    // -------------------------------------------------------------------------

    private boolean enforce(RateLimitService.RateLimitResult result,
                              HttpServletResponse response) throws IOException {
        if (result.allowed()) return true;

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
        response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
        response.setHeader("X-RateLimit-Remaining", "0");
        objectMapper.writeValue(response.getWriter(), Map.of(
                "success",           false,
                "errorCode",         "RATE_LIMIT_001",
                "message",           "Too many requests. Please try again later.",
                "retryAfterSeconds", result.retryAfterSeconds()
        ));
        return false;
    }

    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String extractCheckoutToken(String path) {
        // "/checkout/{token}/pay" → token
        String[] parts = path.split("/");
        return parts.length >= 3 ? parts[2] : path;
    }
}
