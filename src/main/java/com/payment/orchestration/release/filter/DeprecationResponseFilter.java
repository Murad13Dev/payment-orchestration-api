package com.payment.orchestration.release.filter;

import com.payment.orchestration.release.annotation.ApiDeprecated;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.IOException;

/**
 * Adds standard RFC 8594 deprecation headers to responses for endpoints
 * annotated with @ApiDeprecated.
 *
 * Headers added:
 *   Deprecation: true
 *   Sunset: <ISO date>       (if sunsetDate provided)
 *   Link: <replacement>      (if replacedBy provided)
 */
@Component
public class DeprecationResponseFilter extends OncePerRequestFilter {

    private final RequestMappingHandlerMapping handlerMapping;

    public DeprecationResponseFilter(
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping) {
        this.handlerMapping = handlerMapping;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            Object handler = handlerMapping.getHandler(request);
            if (handler instanceof org.springframework.web.servlet.HandlerExecutionChain chain2) {
                Object h = chain2.getHandler();
                if (h instanceof HandlerMethod method) {
                    ApiDeprecated deprecated = method.getMethodAnnotation(ApiDeprecated.class);
                    if (deprecated != null) {
                        response.setHeader("Deprecation", "true");
                        if (!deprecated.sunsetDate().isBlank()) {
                            response.setHeader("Sunset", deprecated.sunsetDate());
                        }
                        if (!deprecated.replacedBy().isBlank()) {
                            response.setHeader("Link",
                                    "<" + deprecated.replacedBy() + ">; rel=\"successor-version\"");
                        }
                        if (!deprecated.reason().isBlank()) {
                            response.setHeader("X-Deprecation-Reason", deprecated.reason());
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // Handler resolution failure is not a filter concern
        }
        chain.doFilter(request, response);
    }
}
