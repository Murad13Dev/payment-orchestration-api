package com.payment.orchestration.payment.controller;

import com.payment.orchestration.common.response.ApiResponse;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.payment.dto.AdminPaymentResponse;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.PaymentEvent;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentEventRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.fee.entity.PaymentFee;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.repository.PaymentFeeRepository;
import com.payment.orchestration.payment.dto.RefundResponse;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
@Tag(name = "Admin Payments", description = "Admin view of all payments")
public class AdminPaymentController {

    private final PaymentRepository        paymentRepository;
    private final PaymentAttemptRepository attemptRepository;
    private final PaymentEventRepository   eventRepository;
    private final PaymentFeeRepository     feeRepository;
    private final RefundRepository         refundRepository;

    @GetMapping
    @Operation(summary = "List all payments with optional filters")
    public ApiResponse<PageResponse<AdminPaymentResponse>> list(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) UUID          shopId,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String        currency) {

        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var pg = paymentRepository.findAllForAdmin(shopId, status, currency, pageable);
        return ApiResponse.success(PageResponse.from(pg.map(AdminPaymentResponse::from)));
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
    public ApiResponse<List<PaymentAttempt>> getAttempts(@PathVariable UUID id) {
        return ApiResponse.success(attemptRepository.findByPaymentIdOrderByAttemptNumberAsc(id));
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "Get payment event history")
    public ApiResponse<List<PaymentEvent>> getEvents(@PathVariable UUID id) {
        return ApiResponse.success(eventRepository.findByPaymentIdOrderByCreatedAtAsc(id));
    }

    @GetMapping("/{id}/fees")
    @Operation(summary = "Get fees for a payment")
    public ApiResponse<List<PaymentFee>> getFees(@PathVariable UUID id) {
        return ApiResponse.success(
                feeRepository.findByReferenceIdAndReferenceType(id, FeeReferenceType.PAYMENT));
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
