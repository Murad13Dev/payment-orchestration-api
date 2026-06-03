package com.payment.orchestration.privacy.service;

import com.payment.orchestration.auditlog.enums.AuditAction;
import com.payment.orchestration.auditlog.enums.AuditEntityType;
import com.payment.orchestration.auditlog.service.AuditLogService;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.privacy.dto.AnonymizeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataPrivacyService {

    @Value("${app.privacy.retention-days:365}")
    private int retentionDays;

    private static final String ANONYMIZED_SENTINEL = "ANONYMIZED";

    private final PaymentRepository paymentRepository;
    private final EncryptionService encryptionService;
    private final AuditLogService   auditLogService;

    /**
     * Anonymizes PII fields on a payment record.
     * Idempotent — safe to call multiple times.
     * Does NOT delete the payment (required for financial audit trail).
     */
    @Transactional
    public AnonymizeResponse anonymize(UUID paymentId) {
        var payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        if (payment.getCustomerEmail() != null) {
            payment.setCustomerEmail(encryptionService.encrypt(ANONYMIZED_SENTINEL));
        }
        if (payment.getCustomerPhone() != null) {
            payment.setCustomerPhone(encryptionService.encrypt(ANONYMIZED_SENTINEL));
        }
        if (payment.getCustomerIp() != null) {
            payment.setCustomerIp("0.0.0.0");
        }
        if (payment.getCustomerCountry() != null) {
            payment.setCustomerCountry("XX");
        }

        paymentRepository.save(payment);
        auditLogService.log(AuditEntityType.PAYMENT, paymentId, AuditAction.UPDATE,
                "PII fields anonymized per data retention/GDPR request");

        log.info("Payment PII anonymized: paymentId={}", paymentId);
        return AnonymizeResponse.builder()
                .paymentId(paymentId)
                .anonymized(true)
                .anonymizedAt(LocalDateTime.now())
                .message("Customer PII fields have been anonymized")
                .build();
    }

    /**
     * Bulk anonymization for payments older than the configured retention period.
     * Called by DataRetentionJob.
     */
    @Transactional
    public int runRetention() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        List<UUID> ids = paymentRepository.findPiiRetentionCandidates(cutoff)
                .stream().map(p -> p.getId()).toList();

        int count = 0;
        for (UUID id : ids) {
            try {
                anonymize(id);
                count++;
            } catch (Exception e) {
                log.warn("Failed to anonymize payment {}: {}", id, e.getMessage());
            }
        }
        log.info("Data retention: anonymized {} payments older than {} days", count, retentionDays);
        return count;
    }
}
