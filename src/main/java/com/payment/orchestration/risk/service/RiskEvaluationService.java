package com.payment.orchestration.risk.service;

import com.payment.orchestration.risk.entity.RiskCheck;
import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.risk.enums.VelocityDimension;
import com.payment.orchestration.risk.model.RiskContext;
import com.payment.orchestration.risk.repository.BlockedCountryRepository;
import com.payment.orchestration.risk.repository.BlockedEmailRepository;
import com.payment.orchestration.risk.repository.RiskCheckRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskEvaluationService {

    private final BlockedEmailRepository   blockedEmailRepository;
    private final BlockedCountryRepository blockedCountryRepository;
    private final VelocityService          velocityService;
    private final RiskCheckRepository      riskCheckRepository;

    /**
     * Evaluates all risk rules for a payment context.
     * Returns the most severe RiskDecision found.
     * Does NOT persist — call saveCheck() after payment is created.
     */
    public RiskDecision evaluate(RiskContext ctx) {
        Map<String, String> triggered = new LinkedHashMap<>();
        RiskDecision result = RiskDecision.ALLOW;

        // 1. Blocked email check
        if (ctx.customerEmailPlain() != null) {
            boolean blocked = blockedEmailRepository.isBlocked(ctx.customerEmailPlain(), ctx.shopId());
            if (blocked) {
                result = result.max(RiskDecision.BLOCK);
                triggered.put("EMAIL_BLOCKED", ctx.customerEmailPlain());
            }
        }

        // 2. Blocked country check
        if (ctx.customerCountry() != null) {
            boolean blocked = blockedCountryRepository.existsByCountryCode(
                    ctx.customerCountry().toUpperCase());
            if (blocked) {
                result = result.max(RiskDecision.BLOCK);
                triggered.put("COUNTRY_BLOCKED", ctx.customerCountry());
            }
        }

        // 3. Velocity — email dimension
        if (ctx.customerEmailPlain() != null) {
            RiskDecision emailVelocity = velocityService.check(
                    ctx.shopId(), VelocityDimension.EMAIL, ctx.customerEmailPlain());
            if (emailVelocity != RiskDecision.ALLOW) {
                result = result.max(emailVelocity);
                triggered.put("EMAIL_VELOCITY", emailVelocity.name());
            }
        }

        // 4. Velocity — IP dimension
        if (ctx.customerIp() != null) {
            RiskDecision ipVelocity = velocityService.check(
                    ctx.shopId(), VelocityDimension.IP, ctx.customerIp());
            if (ipVelocity != RiskDecision.ALLOW) {
                result = result.max(ipVelocity);
                triggered.put("IP_VELOCITY", ipVelocity.name());
            }
        }

        if (result != RiskDecision.ALLOW) {
            log.warn("Risk evaluation: shopId={} decision={} triggered={}",
                    ctx.shopId(), result, triggered);
        }

        return result;
    }

    @Transactional
    public void saveCheck(UUID paymentId, UUID shopId, RiskDecision decision,
                           Map<String, Object> triggeredRules) {
        riskCheckRepository.save(RiskCheck.builder()
                .paymentId(paymentId)
                .shopId(shopId)
                .riskDecision(decision)
                .triggeredRules(triggeredRules)
                .build());
    }
}
