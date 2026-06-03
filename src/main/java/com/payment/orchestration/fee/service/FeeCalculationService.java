package com.payment.orchestration.fee.service;

import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.fee.entity.PaymentFee;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.enums.FeeType;
import com.payment.orchestration.fee.repository.PaymentFeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeeCalculationService {

    /** Multiplier to convert base currency unit to cents (e.g. $1.50 → 150 cents) */
    private static final BigDecimal CENTS_MULTIPLIER = BigDecimal.valueOf(100);
    private static final BigDecimal HUNDRED          = BigDecimal.valueOf(100);

    private final PaymentFeeRepository repository;

    /**
     * Calculates the fee for a payment or withdrawal and persists it.
     *
     * Formula:
     *   feeFromPercent = ceil(grossAmount * commissionPercent / 100)
     *   minFeeCents    = ceil(minCommission * 100)
     *   fee            = max(minFeeCents, feeFromPercent)
     *   net            = grossAmount - fee
     *
     * All amounts are in smallest currency unit (e.g. cents for USD).
     * minCommission on the connector is stored in base currency unit (e.g. 0.50 = $0.50).
     */
    @Transactional
    public PaymentFee calculate(UUID referenceId,
                                 FeeReferenceType referenceType,
                                 ShopConnector connector,
                                 Long grossAmount,
                                 String currency,
                                 FeeType feeType) {

        BigDecimal percent    = feeType == FeeType.DP
                ? connector.getDpCommissionPercent()
                : connector.getWdCommissionPercent();
        BigDecimal minBase    = feeType == FeeType.DP
                ? connector.getDpMinCommission()
                : connector.getWdMinCommission();

        BigDecimal gross      = BigDecimal.valueOf(grossAmount);

        // Percentage-based fee (ceiling)
        long feeFromPercent   = gross.multiply(percent)
                .divide(HUNDRED, 0, RoundingMode.CEILING)
                .longValue();

        // Minimum fee converted to cents (ceiling)
        long minFeeCents      = minBase.multiply(CENTS_MULTIPLIER)
                .setScale(0, RoundingMode.CEILING)
                .longValue();

        long feeAmount        = Math.max(minFeeCents, feeFromPercent);
        long netAmount        = grossAmount - feeAmount;

        PaymentFee fee = repository.save(PaymentFee.builder()
                .referenceId(referenceId)
                .referenceType(referenceType)
                .connectorId(connector.getId())
                .feeType(feeType)
                .grossAmount(grossAmount)
                .feeAmount(feeAmount)
                .netAmount(netAmount)
                .feePercent(percent)
                .minFeeCents(minFeeCents)
                .currency(currency)
                .build());

        log.debug("Fee calculated: ref={} type={} gross={} fee={} net={} currency={}",
                referenceId, feeType, grossAmount, feeAmount, netAmount, currency);

        return fee;
    }
}
