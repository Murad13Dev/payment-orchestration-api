package com.payment.orchestration.reconciliation.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.notification.service.NotificationService;
import com.payment.orchestration.provider.adapter.ProviderAdapterRegistry;
import com.payment.orchestration.reconciliation.dto.ReconciliationImportResponse;
import com.payment.orchestration.reconciliation.dto.ReconciliationItemResponse;
import com.payment.orchestration.reconciliation.entity.ReconciliationImport;
import com.payment.orchestration.reconciliation.entity.ReconciliationItem;
import com.payment.orchestration.reconciliation.enums.MatchStatus;
import com.payment.orchestration.reconciliation.enums.ReconciliationImportStatus;
import com.payment.orchestration.reconciliation.enums.ReviewStatus;
import com.payment.orchestration.reconciliation.repository.ReconciliationImportRepository;
import com.payment.orchestration.reconciliation.repository.ReconciliationItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationService {

    private final ReconciliationImportRepository importRepository;
    private final ReconciliationItemRepository   itemRepository;
    private final PaymentAttemptRepository       attemptRepository;
    private final ProviderAdapterRegistry        adapterRegistry;
    private final NotificationService            notificationService;

    /**
     * Parses and reconciles a provider CSV file.
     *
     * Expected CSV format (header required):
     * provider_ref,amount,currency,status
     */
    @Transactional
    public ReconciliationImportResponse upload(String providerCode,
                                                MultipartFile file,
                                                LocalDate periodFrom,
                                                LocalDate periodTo,
                                                UUID adminUserId) {
        LocalDateTime from = periodFrom != null ? periodFrom.atStartOfDay() : null;
        LocalDateTime to   = periodTo   != null ? periodTo.atTime(23, 59, 59) : null;

        ReconciliationImport recon = importRepository.save(ReconciliationImport.builder()
                .providerCode(providerCode.toUpperCase())
                .fileName(file.getOriginalFilename())
                .fileSize(file.getSize())
                .status(ReconciliationImportStatus.PROCESSING)
                .periodFrom(from)
                .periodTo(to)
                .createdBy(adminUserId)
                .build());

        try {
            List<CsvRow> rows = parseCsv(file);
            Set<String>  processedRefs = new HashSet<>();

            int matched = 0, mismatch = 0, missingInternal = 0;

            for (CsvRow row : rows) {
                processedRefs.add(row.providerRef());
                MatchStatus matchStatus;
                PaymentAttempt attempt = attemptRepository
                        .findByProviderPaymentRefWithPayment(row.providerRef())
                        .orElse(null);

                Long   internalAmount = null;
                String internalStatus = null;
                UUID   internalPaymentId = null;

                if (attempt == null) {
                    matchStatus = MatchStatus.MISSING_INTERNAL;
                    missingInternal++;
                } else {
                    internalPaymentId = attempt.getPayment().getId();
                    internalAmount    = attempt.getPayment().getAmount();
                    internalStatus    = attempt.getStatus().name();

                    boolean amountMatch = Objects.equals(internalAmount, row.amount());
                    boolean statusMatch = adapterRegistry.supports(providerCode) &&
                            adapterRegistry.get(providerCode).mapStatus(row.providerStatus())
                                    .name().equals(attempt.getStatus().name());

                    if (amountMatch && statusMatch) {
                        matchStatus = MatchStatus.MATCHED;
                        matched++;
                    } else if (!amountMatch) {
                        matchStatus = MatchStatus.AMOUNT_MISMATCH;
                        mismatch++;
                    } else {
                        matchStatus = MatchStatus.STATUS_MISMATCH;
                        mismatch++;
                    }
                }

                itemRepository.save(ReconciliationItem.builder()
                        .reconciliationImport(recon)
                        .providerRef(row.providerRef())
                        .providerAmount(row.amount())
                        .providerCurrency(row.currency())
                        .providerStatus(row.providerStatus())
                        .internalPaymentId(internalPaymentId)
                        .internalAmount(internalAmount)
                        .internalStatus(internalStatus)
                        .matchStatus(matchStatus)
                        .reviewStatus(matchStatus == MatchStatus.MATCHED
                                ? ReviewStatus.REVIEWED : ReviewStatus.PENDING)
                        .build());
            }

            // Detect MISSING_PROVIDER: internal SUCCEEDED attempts not in provider file
            int missingProvider = 0;
            if (from != null && to != null) {
                List<PaymentAttempt> internal = attemptRepository
                        .findSucceededByProviderCodeInPeriod(providerCode.toUpperCase(), from, to);
                for (PaymentAttempt att : internal) {
                    if (att.getProviderPaymentRef() != null
                            && !processedRefs.contains(att.getProviderPaymentRef())) {
                        itemRepository.save(ReconciliationItem.builder()
                                .reconciliationImport(recon)
                                .providerRef(att.getProviderPaymentRef())
                                .internalPaymentId(att.getPayment().getId())
                                .internalAmount(att.getPayment().getAmount())
                                .internalStatus(att.getStatus().name())
                                .matchStatus(MatchStatus.MISSING_PROVIDER)
                                .reviewStatus(ReviewStatus.PENDING)
                                .build());
                        missingProvider++;
                    }
                }
            }

            recon.setStatus(ReconciliationImportStatus.COMPLETED);
            recon.setTotalRecords(rows.size());
            recon.setMatchedCount(matched);
            recon.setMismatchCount(mismatch);
            recon.setMissingInternalCount(missingInternal);
            recon.setMissingProviderCount(missingProvider);
            recon.setCompletedAt(LocalDateTime.now());

            log.info("Reconciliation completed: importId={} total={} matched={} mismatch={} missingInternal={} missingProvider={}",
                    recon.getId(), rows.size(), matched, mismatch, missingInternal, missingProvider);
            int totalMismatches = mismatch + missingInternal + missingProvider;
            if (totalMismatches > 0) {
                notificationService.notifyReconciliationMismatch(recon.getId(), totalMismatches);
            }

        } catch (Exception e) {
            recon.setStatus(ReconciliationImportStatus.FAILED);
            recon.setErrorMessage(e.getMessage());
            log.error("Reconciliation failed for import {}: {}", recon.getId(), e.getMessage());
        } finally {
            importRepository.save(recon);
        }

        return ReconciliationImportResponse.from(recon);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReconciliationImportResponse> listImports(Pageable pageable) {
        return PageResponse.from(
                importRepository.findAllByOrderByCreatedAtDesc(pageable)
                        .map(ReconciliationImportResponse::from));
    }

    @Transactional(readOnly = true)
    public ReconciliationImportResponse getById(UUID id) {
        return ReconciliationImportResponse.from(findImportOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReconciliationItemResponse> listItems(UUID importId,
                                                               MatchStatus matchStatus,
                                                               Pageable pageable) {
        return PageResponse.from(
                itemRepository.findByImport(importId, matchStatus, pageable)
                        .map(ReconciliationItemResponse::from));
    }

    @Transactional
    public ReconciliationItemResponse reviewItem(UUID itemId, ReviewStatus reviewStatus, String notes) {
        ReconciliationItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Reconciliation item not found"));
        item.setReviewStatus(reviewStatus);
        if (notes != null) item.setNotes(notes);
        return ReconciliationItemResponse.from(itemRepository.save(item));
    }

    // -------------------------------------------------------------------------

    private List<CsvRow> parseCsv(MultipartFile file) throws Exception {
        List<CsvRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] cols = line.split(",", -1);
                if (cols.length < 4) continue;
                rows.add(new CsvRow(
                        cols[0].trim(),
                        parseLong(cols[1].trim()),
                        cols[2].trim().toUpperCase(),
                        cols[3].trim()
                ));
            }
        }
        return rows;
    }

    private Long parseLong(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return null; }
    }

    private ReconciliationImport findImportOrThrow(UUID id) {
        return importRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Reconciliation import not found"));
    }

    private record CsvRow(String providerRef, Long amount, String currency, String providerStatus) {}
}
