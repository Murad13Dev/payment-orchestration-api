package com.payment.orchestration.merchant.idempotency;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.merchant.auth.CachedBodyHttpServletRequest;
import com.payment.orchestration.merchant.auth.MerchantApiPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {

    private static final String HEADER_IDEMPOTENCY_KEY = "X-Idempotency-Key";

    private static final AntPathRequestMatcher MERCHANT_PATH =
            new AntPathRequestMatcher("/v1/**");

    private final IdempotencyService idempotencyService;
    private final ObjectMapper       objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Only POST requests on /v1/** require idempotency
        return !MERCHANT_PATH.matches(request)
                || !HttpMethod.POST.name().equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String idempotencyKey = request.getHeader(HEADER_IDEMPOTENCY_KEY);
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "IDEMPOTENCY_001", "X-Idempotency-Key header is required");
            return;
        }

        MerchantApiPrincipal principal = extractPrincipal();
        if (principal == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "MAUTH_001", "Invalid or missing API key");
            return;
        }

        byte[] body = readBody(request);

        IdempotencyService.CheckOutcome outcome = idempotencyService.checkOrCreate(
                principal.getApiKeyId(),
                principal.getShopId(),
                idempotencyKey,
                body
        );

        switch (outcome.result()) {
            case HASH_MISMATCH -> {
                writeError(response, 422,
                        "IDEMPOTENCY_002",
                        "Idempotency key already used with a different request body");
                return;
            }
            case IN_PROGRESS -> {
                writeError(response, HttpServletResponse.SC_CONFLICT,
                        "IDEMPOTENCY_003",
                        "A request with this idempotency key is already being processed");
                return;
            }
            case RETURN_CACHED -> {
                IdempotencyKey record = outcome.record();
                response.setStatus(record.getResponseStatus());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(record.getResponseBody());
                response.setHeader("X-Idempotent-Replayed", "true");
                return;
            }
            case PROCEED -> {
                // Fall through — proceed with actual request
            }
        }

        // Wrap response to capture body for storage
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        // Rebuild the cached-body request so downstream can re-read body
        HttpServletRequest finalRequest = (request instanceof CachedBodyHttpServletRequest)
                ? request
                : new CachedBodyHttpServletRequest(request, body);

        chain.doFilter(finalRequest, wrappedResponse);

        // Capture and persist response snapshot
        String responseBody = new String(wrappedResponse.getContentAsByteArray());
        idempotencyService.complete(outcome.record().getId(), wrappedResponse.getStatus(), responseBody);

        wrappedResponse.copyBodyToResponse();
    }

    private MerchantApiPrincipal extractPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof MerchantApiPrincipal p) {
            return p;
        }
        return null;
    }

    private byte[] readBody(HttpServletRequest request) throws IOException {
        if (request instanceof CachedBodyHttpServletRequest cached) {
            return cached.getCachedBody();
        }
        return request.getInputStream().readAllBytes();
    }

    private void writeError(HttpServletResponse response, int status,
                             String code, String message) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(status);
        objectMapper.writeValue(response.getWriter(), Map.of(
                "success",   false,
                "errorCode", code,
                "message",   message
        ));
    }
}
