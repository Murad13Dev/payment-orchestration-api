package com.payment.orchestration.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Injects correlation_id and request_id into MDC for every request.
 * Picks up X-Correlation-Id from incoming header if present; otherwise generates one.
 * Echoes both IDs back in response headers.
 */
@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    static final String MDC_CORRELATION_ID = "correlationId";
    static final String MDC_REQUEST_ID     = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        String correlationId = request.getHeader("X-Correlation-Id");
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        String requestId = UUID.randomUUID().toString();

        MDC.put(MDC_CORRELATION_ID, correlationId);
        MDC.put(MDC_REQUEST_ID,     requestId);

        response.setHeader("X-Correlation-Id", correlationId);
        response.setHeader("X-Request-Id",     requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}
