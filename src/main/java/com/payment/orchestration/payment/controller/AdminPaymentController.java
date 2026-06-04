package com.payment.orchestration.payment.controller;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.repository.PaymentFeeRepository;
import com.payment.orchestration.payment.dto.AdminPaymentResponse;
import com.payment.orchestration.payment.dto.RefundResponse;
import com.payment.orchestration.fee.entity.PaymentFee;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.PaymentEvent;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentEventRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import com.payment.orchestration.common.util.PageUtils;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('PAYMENT_VIEW')")
@Tag(name = "Admin Payments", description = "Admin view of all payments")
public class AdminPaymentController {

    private final PaymentRepository        paymentRepository;
    private final PaymentAttemptRepository attemptRepository;
    private final PaymentEventRepository   eventRepository;
    private final PaymentFeeRepository     feeRepository;
    private final RefundRepository         refundRepository;

    // ── Flat DTOs (no entity refs → no circular serialization) ───────────────

    public record AttemptDto(
            UUID   id, UUID paymentId,
            UUID   connectorId, UUID terminalId, String providerCode,
            int    attemptNumber, String status,
            String providerPaymentRef, String providerStatus,
            String errorCode, String errorMessage,
            LocalDateTime startedAt, LocalDateTime endedAt, LocalDateTime createdAt
    ) {
        static AttemptDto from(PaymentAttempt a) {
            return new AttemptDto(
                    a.getId(), a.getPayment().getId(),
                    a.getConnector() != null ? a.getConnector().getId() : null,
                    a.getTerminal()  != null ? a.getTerminal().getId()  : null,
                    a.getProviderCode(),
                    a.getAttemptNumber(), a.getStatus().name(),
                    a.getProviderPaymentRef(), a.getProviderStatus(),
                    a.getErrorCode(), a.getErrorMessage(),
                    a.getStartedAt(), a.getEndedAt(), a.getCreatedAt()
            );
        }
    }

    public record EventDto(
            UUID   id, UUID paymentId,
            String eventType, String oldStatus, String newStatus,
            String actor, LocalDateTime createdAt
    ) {
        static EventDto from(PaymentEvent e) {
            return new EventDto(
                    e.getId(), e.getPayment().getId(),
                    e.getEventType(),
                    e.getOldStatus() != null ? e.getOldStatus().name() : null,
                    e.getNewStatus() != null ? e.getNewStatus().name() : null,
                    e.getActor().name(), e.getCreatedAt()
            );
        }
    }

    public record FeeDto(
            UUID       id, UUID referenceId, String referenceType,
            UUID       connectorId, String feeType,
            Long       grossAmount, Long feeAmount, Long netAmount,
            BigDecimal feePercent, Long minFeeCents,
            String     currency, LocalDateTime createdAt
    ) {
        static FeeDto from(PaymentFee f) {
            return new FeeDto(
                    f.getId(), f.getReferenceId(),
                    f.getReferenceType() != null ? f.getReferenceType().name() : null,
                    f.getConnectorId(), f.getFeeType().name(),
                    f.getGrossAmount(), f.getFeeAmount(), f.getNetAmount(),
                    f.getFeePercent(), f.getMinFeeCents(),
                    f.getCurrency(), f.getCreatedAt()
            );
        }
    }

    // ── Endpoints ─────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "List all payments")
    public ApiResponse<PageResponse<AdminPaymentResponse>> list(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) UUID          shopId,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String        currency,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            java.time.LocalDateTime dateFrom,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
            java.time.LocalDateTime dateTo) {

        // Safe defaults: when null, use boundary dates so the condition is always true
        java.time.LocalDateTime from = dateFrom != null ? dateFrom : java.time.LocalDateTime.of(2000, 1, 1, 0, 0);
        java.time.LocalDateTime to   = dateTo   != null ? dateTo   : java.time.LocalDateTime.now().plusYears(100);
        var pageable = PageUtils.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ApiResponse.success(
                PageResponse.from(paymentRepository
                        .findAllForAdmin(shopId, status, currency, from, to, pageable)
                        .map(AdminPaymentResponse::from))
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment detail")
    public ApiResponse<AdminPaymentResponse> getById(@PathVariable UUID id) {
        return ApiResponse.success(AdminPaymentResponse.from(
                paymentRepository.findById(id)
                        .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND))
        ));
    }

    @GetMapping("/{id}/attempts")
    @Operation(summary = "Get payment attempts")
    public ApiResponse<List<AttemptDto>> getAttempts(@PathVariable UUID id) {
        return ApiResponse.success(
                attemptRepository.findByPaymentIdOrderByAttemptNumberAsc(id)
                        .stream().map(AttemptDto::from).toList()
        );
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "Get payment event history")
    public ApiResponse<List<EventDto>> getEvents(@PathVariable UUID id) {
        return ApiResponse.success(
                eventRepository.findByPaymentIdOrderByCreatedAtAsc(id)
                        .stream().map(EventDto::from).toList()
        );
    }

    @GetMapping("/{id}/fees")
    @Operation(summary = "Get fees for a payment")
    public ApiResponse<List<FeeDto>> getFees(@PathVariable UUID id) {
        return ApiResponse.success(
                feeRepository.findByReferenceIdAndReferenceType(id, FeeReferenceType.PAYMENT)
                        .stream().map(FeeDto::from).toList()
        );
    }

    @GetMapping("/{id}/refunds")
    @Operation(summary = "Get refunds for a payment")
    public ApiResponse<List<RefundResponse>> getRefunds(@PathVariable UUID id) {
        return ApiResponse.success(
                refundRepository.findByPaymentIdOrderByCreatedAtDesc(id)
                        .stream().map(RefundResponse::from).toList()
        );
    }
}
