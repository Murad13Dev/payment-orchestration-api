package com.payment.orchestration.routing;

import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import lombok.Builder;

import java.util.UUID;

/**
 * Immutable input for the routing engine.
 * Customer email must be plain-text (caller decrypts before constructing).
 */
@Builder
public record RoutingContext(
        UUID          shopId,
        Long          amount,
        String        currency,
        PaymentMethod paymentMethod,
        PaymentType   paymentType,
        String        customerEmailPlain,
        String        customerCountry,
        String        customerIpCountry,   // null when IP geolocation not available
        String        routingGroup
) {}
