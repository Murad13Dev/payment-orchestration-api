package com.payment.orchestration.release.annotation;

import java.lang.annotation.*;

/**
 * Marks an API endpoint as deprecated.
 *
 * The DeprecationResponseFilter adds standard HTTP deprecation headers to responses:
 *   Deprecation: true
 *   Sunset: <sunsetDate>
 *   Link: <replacedBy>; rel="successor-version"
 *
 * Usage:
 *   @ApiDeprecated(sunsetDate = "2027-01-01", replacedBy = "/api/v2/payments")
 *   @GetMapping("/payments")
 *   public ... oldEndpoint() { ... }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiDeprecated {

    /** ISO date when the endpoint will be removed: "2027-01-01" */
    String sunsetDate() default "";

    /** Path of the replacement endpoint */
    String replacedBy() default "";

    /** Human-readable reason for deprecation */
    String reason() default "";
}
