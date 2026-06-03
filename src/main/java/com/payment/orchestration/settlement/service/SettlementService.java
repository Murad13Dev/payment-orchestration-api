package com.payment.orchestration.settlement.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.common.response.PageResponse;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.repository.PaymentFeeRepository;
import com.payment.orchestration.ledger.service.LedgerService;
import com.payment.orchestration.notification.service.NotificationService;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.settlement.dto.GenerateSettlementRequest;
import com.payment.orchestration.settlement.dto.SettlementResponse;
import com.payment.orchestration.settlement.entity.Settlement;
import com.payment.orchestration.settlement.entity.SettlementItem;
import com.payment.orchestration.settlement.enums.SettlementItemType;
import com.payment.orchestration.settlement.enums.SettlementStatus;
import com.payment.orchestration.settlement.repository.SettlementItemRepository;
import com.payment.orchestration.settlement.repository.SettlementRepository;
import com.payment.orchestration.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRepository     settlementRepository;
    private final SettlementItemRepository itemRepository;
    private final PaymentRepository        paymentRepository;
    private final RefundRepository         refundRepository;
    private final PaymentFeeRepository     feeRepository;
    private final ShopRepository           shopRepository;
    private final LedgerService            ledgerService;
    private final NotificationService      notificationService;

    @Transactional
    public SettlementResponse generate(GenerateSettlementRequest request, UUID adminUserId) {
        var shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SHOP_NOT_FOUND));

        LocalDateTime from = request.getPeriodFrom().atStartOfDay();
        LocalDateTime to   = request.getPeriodTo().atTime(23, 59, 59);

        List<Payment> payments = paymentRepository.findUnsettled(
                shop.getId(), request.getCurrency().toUpperCase(), from, to);

        if (payments.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "No unsettled payments found for the given period and currency");
        }

        long totalGross = 0, totalFees = 0, totalRefunds = 0;

        Settlement settlement = settlementRepository.save(Settlement.builder()
                .shop(shop)
                .currency(request.getCurrency().toUpperCase())
                .status(SettlementStatus.DRAFT)
                .periodFrom(from)
                .periodTo(to)
                .notes(request.getNotes())
                .createdBy(adminUserId)
                .paymentCount(payments.size())
                .build());

        for (Payment payment : payments) {
            long gross    = payment.getAmount();
            long fee      = feeRepository
                    .findFirstByReferenceIdAndReferenceType(payment.getId(), FeeReferenceType.PAYMENT)
                    .map(f -> f.getFeeAmount())
                    .orElse(0L);
            long refunds  = refundRepository.sumSucceededByPaymentId(payment.getId());
            long net      = gross - fee - refunds;

            itemRepository.save(SettlementItem.builder()
                    .settlement(settlement)
                    .referenceId(payment.getId())
                    .referenceType(SettlementItemType.PAYMENT)
                    .grossAmount(gross)
                    .feeAmount(fee)
                    .refundAmount(refunds)
                    .netAmount(net)
                    .currency(payment.getCurrency())
                    .build());

            totalGross   += gross;
            totalFees    += fee;
            totalRefunds += refunds;
        }

        settlement.setTotalGrossAmount(totalGross);
        settlement.setTotalFees(totalFees);
        settlement.setTotalRefunds(totalRefunds);
        settlement.setNetAmount(totalGross - totalFees - totalRefunds);
        settlementRepository.save(settlement);

        log.info("Settlement DRAFT generated: id={} shop={} payments={} net={}",
                settlement.getId(), shop.getId(), payments.size(), settlement.getNetAmount());
        return SettlementResponse.from(settlement);
    }

    @Transactional
    public SettlementResponse confirm(UUID id) {
        Settlement s = findOrThrow(id);
        assertStatus(s, SettlementStatus.DRAFT);
        s.setStatus(SettlementStatus.CONFIRMED);
        s.setConfirmedAt(LocalDateTime.now());
        return SettlementResponse.from(settlementRepository.save(s));
    }

    @Transactional
    public SettlementResponse markPaid(UUID id) {
        Settlement s = findOrThrow(id);
        assertStatus(s, SettlementStatus.CONFIRMED);
        s.setStatus(SettlementStatus.PAID);
        s.setPaidAt(LocalDateTime.now());
        settlementRepository.save(s);
        ledgerService.recordSettlementPaid(
                s.getId(), s.getShop().getId(), s.getCurrency(), s.getNetAmount());
        notificationService.notifySettlementCompleted(s.getId());
        return SettlementResponse.from(s);
    }

    @Transactional
    public SettlementResponse cancel(UUID id) {
        Settlement s = findOrThrow(id);
        if (s.getStatus() == SettlementStatus.PAID) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION,
                    "Cannot cancel a PAID settlement");
        }
        s.setStatus(SettlementStatus.CANCELLED);
        s.setCancelledAt(LocalDateTime.now());
        return SettlementResponse.from(settlementRepository.save(s));
    }

    @Transactional(readOnly = true)
    public SettlementResponse getById(UUID id) {
        return SettlementResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<SettlementResponse> list(UUID shopId, SettlementStatus status,
                                                  String currency, Pageable pageable) {
        return PageResponse.from(
                settlementRepository.findWithFilters(shopId, status, currency, pageable)
                        .map(SettlementResponse::from));
    }

    /** CSV export of settlement items */
    @Transactional(readOnly = true)
    public String exportCsv(UUID id) {
        Settlement s = findOrThrow(id);
        List<SettlementItem> items = itemRepository.findBySettlementIdOrderByCreatedAtAsc(id);

        StringBuilder csv = new StringBuilder();
        csv.append("reference_id,reference_type,gross_amount,fee_amount,refund_amount,net_amount,currency\n");
        for (SettlementItem item : items) {
            csv.append(item.getReferenceId()).append(",")
               .append(item.getReferenceType()).append(",")
               .append(item.getGrossAmount()).append(",")
               .append(item.getFeeAmount()).append(",")
               .append(item.getRefundAmount()).append(",")
               .append(item.getNetAmount()).append(",")
               .append(item.getCurrency()).append("\n");
        }
        return csv.toString();
    }

    // -------------------------------------------------------------------------

    private Settlement findOrThrow(UUID id) {
        return settlementRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND,
                        "Settlement not found"));
    }

    private void assertStatus(Settlement s, SettlementStatus required) {
        if (s.getStatus() != required) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION,
                    "Expected status " + required + " but was " + s.getStatus());
        }
    }
}
