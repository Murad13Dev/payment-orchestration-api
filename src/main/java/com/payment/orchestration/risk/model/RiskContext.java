package com.payment.orchestration.risk.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record RiskContext(
        UUID   shopId,
        Long   amount,
        String currency,
        String customerEmailPlain,
        String customerCountry,
        String customerIp
) {}
