package com.payment.orchestration.admin.seeder;

import com.payment.orchestration.checkoutoption.enums.PaymentMethod;
import com.payment.orchestration.checkoutoption.enums.PaymentType;
import com.payment.orchestration.common.util.EncryptionService;
import com.payment.orchestration.connector.entity.ShopConnector;
import com.payment.orchestration.connector.repository.ShopConnectorRepository;
import com.payment.orchestration.dispute.entity.Dispute;
import com.payment.orchestration.dispute.entity.DisputeEvent;
import com.payment.orchestration.dispute.enums.DisputeActor;
import com.payment.orchestration.dispute.enums.DisputeEventType;
import com.payment.orchestration.dispute.enums.DisputeStatus;
import com.payment.orchestration.dispute.repository.DisputeEventRepository;
import com.payment.orchestration.dispute.repository.DisputeRepository;
import com.payment.orchestration.fee.entity.PaymentFee;
import com.payment.orchestration.fee.enums.FeeReferenceType;
import com.payment.orchestration.fee.enums.FeeType;
import com.payment.orchestration.fee.repository.PaymentFeeRepository;
import com.payment.orchestration.notification.entity.Notification;
import com.payment.orchestration.notification.enums.NotificationSeverity;
import com.payment.orchestration.notification.enums.NotificationType;
import com.payment.orchestration.notification.repository.NotificationRepository;
import com.payment.orchestration.payment.entity.Payment;
import com.payment.orchestration.payment.entity.PaymentAttempt;
import com.payment.orchestration.payment.entity.PaymentEvent;
import com.payment.orchestration.payment.entity.Refund;
import com.payment.orchestration.payment.enums.PaymentAttemptStatus;
import com.payment.orchestration.payment.enums.PaymentEventActor;
import com.payment.orchestration.payment.enums.PaymentStatus;
import com.payment.orchestration.payment.enums.RefundStatus;
import com.payment.orchestration.payment.repository.PaymentAttemptRepository;
import com.payment.orchestration.payment.repository.PaymentEventRepository;
import com.payment.orchestration.payment.repository.PaymentRepository;
import com.payment.orchestration.payment.repository.RefundRepository;
import com.payment.orchestration.risk.entity.BlockedCountry;
import com.payment.orchestration.risk.entity.BlockedEmail;
import com.payment.orchestration.risk.entity.VelocityLimit;
import com.payment.orchestration.risk.enums.RiskDecision;
import com.payment.orchestration.risk.enums.VelocityDimension;
import com.payment.orchestration.risk.repository.BlockedCountryRepository;
import com.payment.orchestration.risk.repository.BlockedEmailRepository;
import com.payment.orchestration.risk.repository.VelocityLimitRepository;
import com.payment.orchestration.settlement.entity.Settlement;
import com.payment.orchestration.settlement.entity.SettlementItem;
import com.payment.orchestration.settlement.enums.SettlementItemType;
import com.payment.orchestration.settlement.enums.SettlementStatus;
import com.payment.orchestration.settlement.repository.SettlementItemRepository;
import com.payment.orchestration.settlement.repository.SettlementRepository;
import com.payment.orchestration.shop.entity.Shop;
import com.payment.orchestration.shop.repository.ShopRepository;
import com.payment.orchestration.reconciliation.entity.ReconciliationImport;
import com.payment.orchestration.reconciliation.entity.ReconciliationItem;
import com.payment.orchestration.reconciliation.enums.MatchStatus;
import com.payment.orchestration.reconciliation.enums.ReconciliationImportStatus;
import com.payment.orchestration.reconciliation.enums.ReviewStatus;
import com.payment.orchestration.reconciliation.repository.ReconciliationImportRepository;
import com.payment.orchestration.reconciliation.repository.ReconciliationItemRepository;
import com.payment.orchestration.webhook.merchant.entity.MerchantWebhookEvent;
import com.payment.orchestration.webhook.merchant.enums.MerchantWebhookStatus;
import com.payment.orchestration.webhook.merchant.repository.MerchantWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("!prod")
@Order(20)   // after SampleDataSeeder (order 10)
public class DevDataSeeder implements ApplicationRunner {

    private static final String[] COUNTRIES = {"US", "DE", "GB", "FR", "TR", "AZ", "NL", "CA"};
    private static final String[] CURRENCIES = {"USD", "EUR", "USD", "USD", "GBP", "USD", "EUR", "USD"};

    private final PaymentRepository             paymentRepository;
    private final PaymentAttemptRepository      attemptRepository;
    private final PaymentEventRepository        eventRepository;
    private final PaymentFeeRepository          feeRepository;
    private final RefundRepository              refundRepository;
    private final SettlementRepository          settlementRepository;
    private final SettlementItemRepository      settlementItemRepository;
    private final DisputeRepository             disputeRepository;
    private final DisputeEventRepository        disputeEventRepository;
    private final NotificationRepository        notificationRepository;
    private final BlockedEmailRepository        blockedEmailRepository;
    private final BlockedCountryRepository      blockedCountryRepository;
    private final VelocityLimitRepository       velocityLimitRepository;
    private final MerchantWebhookEventRepository    webhookRepository;
    private final ShopRepository                    shopRepository;
    private final ShopConnectorRepository           connectorRepository;
    private final ReconciliationImportRepository    reconImportRepository;
    private final ReconciliationItemRepository      reconItemRepository;
    private final EncryptionService                 encryptionService;
    private final JdbcTemplate                      jdbc;

    private final Random rng = new Random(42L);
    private int orderCounter = 1;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (paymentRepository.count() > 0) {
            log.info("Dev payment data already present — skipping");
            return;
        }

        List<Shop> shops = shopRepository.findAll();
        if (shops.isEmpty()) {
            log.warn("No shops found — run SampleDataSeeder first");
            return;
        }

        List<ShopConnector> connectors = connectorRepository.findAll();
        if (connectors.isEmpty()) {
            log.warn("No connectors found — skipping dev data seeding");
            return;
        }

        log.info("Seeding dev data...");

        // ── Payments: today (visible on dashboard) ────────────────────────────
        List<Payment> todaySucceeded = new ArrayList<>();
        seedPayments(shops, connectors, 12, 0, PaymentStatus.SUCCEEDED,   todaySucceeded);
        seedPayments(shops, connectors, 4,  0, PaymentStatus.FAILED,       null);
        seedPayments(shops, connectors, 3,  0, PaymentStatus.DECLINED,     null);
        seedPayments(shops, connectors, 2,  0, PaymentStatus.PENDING,      null);
        seedPayments(shops, connectors, 1,  0, PaymentStatus.IN_PROGRESS,  null);

        // ── Payments: last 30 days (historical) ───────────────────────────────
        List<Payment> historicSucceeded = new ArrayList<>();
        seedPayments(shops, connectors, 35, 30, PaymentStatus.SUCCEEDED,  historicSucceeded);
        seedPayments(shops, connectors, 10, 30, PaymentStatus.FAILED,      null);
        seedPayments(shops, connectors, 6,  30, PaymentStatus.DECLINED,    null);
        seedPayments(shops, connectors, 3,  30, PaymentStatus.CANCELLED,   null);
        seedPayments(shops, connectors, 2,  30, PaymentStatus.REFUNDED,    null);

        // ── Refunds for 4 succeeded payments ─────────────────────────────────
        List<Payment> refundable = new ArrayList<>(todaySucceeded.subList(0, Math.min(2, todaySucceeded.size())));
        refundable.addAll(historicSucceeded.subList(0, Math.min(2, historicSucceeded.size())));
        for (Payment p : refundable) {
            long refundAmt = p.getAmount() / 2;
            refundRepository.save(Refund.builder()
                    .payment(p)
                    .amount(refundAmt)
                    .currency(p.getCurrency())
                    .status(RefundStatus.SUCCEEDED)
                    .reason("Customer request")
                    .build());
        }

        // ── Settlements ───────────────────────────────────────────────────────
        Shop s0 = shops.get(0);
        seedSettlement(s0, SettlementStatus.PAID,      45, 15,  historicSucceeded, 0, 10);
        seedSettlement(s0, SettlementStatus.CONFIRMED, 14,  1,  historicSucceeded, 10, 20);
        seedSettlement(s0, SettlementStatus.DRAFT,      0,  0,  todaySucceeded,    0,  5);

        // ── Notifications ─────────────────────────────────────────────────────
        saveNotification(NotificationType.SETTLEMENT_COMPLETED, NotificationSeverity.INFO,
                "Settlement Paid", "Monthly settlement for Acme Main Store has been marked as paid. Net: $4,280.00", false);
        saveNotification(NotificationType.HIGH_DECLINE_RATE, NotificationSeverity.WARNING,
                "High Decline Rate Detected", "Payment decline rate in the last hour is 32.4% (threshold: 30%).", false);
        saveNotification(NotificationType.WEBHOOK_DEAD_LETTER, NotificationSeverity.CRITICAL,
                "Webhook Dead-Lettered", "Merchant webhook for Acme Mobile App exceeded max retries (3). Manual resend required.", false);
        saveNotification(NotificationType.RECONCILIATION_MISMATCH, NotificationSeverity.WARNING,
                "Reconciliation Mismatches Found", "3 transactions have discrepancies in the latest Stripe reconciliation import.", true);
        saveNotification(NotificationType.PROVIDER_DOWN, NotificationSeverity.CRITICAL,
                "Provider Alert: Adyen", "Multiple consecutive payment failures detected for Adyen terminals. Consider routing to Stripe.", true);

        // ── Risk data ─────────────────────────────────────────────────────────
        blockedEmailRepository.save(BlockedEmail.builder().email("fraud@example.com").reason("Chargebacks").build());
        blockedEmailRepository.save(BlockedEmail.builder().email("scammer@test.org").reason("Multiple fraud attempts").build());
        blockedEmailRepository.save(BlockedEmail.builder().email("blocked@spam.net").reason("Suspicious activity").build());

        blockedCountryRepository.save(BlockedCountry.builder().countryCode("KP").reason("Sanctions").build());
        blockedCountryRepository.save(BlockedCountry.builder().countryCode("IR").reason("Compliance restrictions").build());

        velocityLimitRepository.save(VelocityLimit.builder()
                .dimension(VelocityDimension.EMAIL).maxAttempts(5).windowMinutes(60)
                .riskDecision(RiskDecision.BLOCK).isActive(true).build());
        velocityLimitRepository.save(VelocityLimit.builder()
                .dimension(VelocityDimension.IP).maxAttempts(10).windowMinutes(60)
                .riskDecision(RiskDecision.REVIEW).isActive(true).build());

        // ── Disputes ──────────────────────────────────────────────────────────
        if (!historicSucceeded.isEmpty()) {
            seedDispute(historicSucceeded.get(0), DisputeStatus.EVIDENCE_REQUIRED,
                    "Customer claims non-delivery", "CHG-20260512-001");
            seedDispute(historicSucceeded.get(1), DisputeStatus.OPEN,
                    "Unauthorized transaction", "CHG-20260518-002");
            seedDispute(historicSucceeded.get(2), DisputeStatus.UNDER_REVIEW,
                    "Duplicate charge", "CHG-20260520-003");
        }

        // ── Dead-letter webhook events (use real payment IDs) ─────────────────
        List<Payment> wbPayments = new ArrayList<>(historicSucceeded.subList(0,
                Math.min(3, historicSucceeded.size())));
        for (Payment wp : wbPayments) {
            webhookRepository.save(MerchantWebhookEvent.builder()
                    .paymentId(wp.getId())
                    .shopId(s0.getId())
                    .eventType("PAYMENT_SUCCEEDED")
                    .webhookUrl("https://acme.com/webhook")
                    .payload("{\"eventType\":\"PAYMENT_SUCCEEDED\",\"paymentId\":\"" + wp.getId() + "\"}")
                    .status(MerchantWebhookStatus.DEAD_LETTER)
                    .attemptCount(3).maxAttempts(3)
                    .build());
        }

        // ── Reconciliation imports ────────────────────────────────────────────
        seedReconciliation(historicSucceeded, s0.getId());

        log.info("Dev data seeded: 78 payments, 4 refunds, 3 settlements, 5 notifications, 3 disputes, 2 velocity limits, 2 reconciliation imports");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void seedPayments(List<Shop> shops, List<ShopConnector> connectors,
                               int count, int maxDaysAgo, PaymentStatus status,
                               List<Payment> collector) {
        PaymentMethod[] methods = PaymentMethod.values();

        for (int i = 0; i < count; i++) {
            Shop shop       = shops.get(rng.nextInt(shops.size()));
            ShopConnector conn = connectors.get(rng.nextInt(connectors.size()));
            String currency = pick(CURRENCIES);
            long amount     = (50 + rng.nextInt(9950)) * 10L;   // $5 – $995.00 in cents
            String country  = pick(COUNTRIES);
            String email    = "customer" + rng.nextInt(1000) + "@example.com";

            Payment p = paymentRepository.save(Payment.builder()
                    .shop(shop)
                    .merchantOrderId("ORD-" + String.format("%06d", orderCounter++))
                    .amount(amount)
                    .currency(currency)
                    .status(status)
                    .type(PaymentType.DEPOSIT)
                    .paymentMethod(methods[rng.nextInt(methods.length)])
                    .selectedConnector(status == PaymentStatus.SUCCEEDED ? conn : null)
                    .selectedTerminal(status == PaymentStatus.SUCCEEDED ? conn.getPspTerminal() : null)
                    .customerEmail(encryptionService.encrypt(email))
                    .customerIp("192.168." + rng.nextInt(255) + "." + rng.nextInt(255))
                    .customerCountry(country)
                    .build());

            // Backdate if historical
            if (maxDaysAgo > 0) {
                int daysAgo = 1 + rng.nextInt(maxDaysAgo);
                LocalDateTime past = LocalDateTime.now().minusDays(daysAgo)
                        .minusHours(rng.nextInt(24)).minusMinutes(rng.nextInt(60));
                jdbc.update("UPDATE payments SET created_at = ?, updated_at = ? WHERE id = ?",
                        past, past, p.getId());
            }

            // Attempt
            PaymentAttemptStatus attStatus = switch (status) {
                case SUCCEEDED -> PaymentAttemptStatus.SUCCEEDED;
                case FAILED    -> PaymentAttemptStatus.FAILED;
                case DECLINED  -> PaymentAttemptStatus.DECLINED;
                default        -> PaymentAttemptStatus.PENDING;
            };

            PaymentAttempt attempt = attemptRepository.save(PaymentAttempt.builder()
                    .payment(p)
                    .connector(conn)
                    .terminal(conn.getPspTerminal())
                    .providerCode(conn.getPspTerminal().getProvider().getCode())
                    .attemptNumber(1)
                    .status(attStatus)
                    .providerPaymentRef(status == PaymentStatus.SUCCEEDED
                            ? "MOCK-" + UUID.randomUUID() : null)
                    .startedAt(LocalDateTime.now().minusSeconds(rng.nextInt(30) + 2))
                    .endedAt(LocalDateTime.now().minusSeconds(1))
                    .build());

            // Fee for succeeded payments (2.5% DP)
            if (status == PaymentStatus.SUCCEEDED) {
                long fee = Math.max(50, (long)(amount * 0.025));
                feeRepository.save(PaymentFee.builder()
                        .referenceId(p.getId())
                        .referenceType(FeeReferenceType.PAYMENT)
                        .connectorId(conn.getId())
                        .feeType(FeeType.DP)
                        .grossAmount(amount)
                        .feeAmount(fee)
                        .netAmount(amount - fee)
                        .feePercent(new BigDecimal("2.5"))
                        .minFeeCents(50L)
                        .currency(currency)
                        .build());
            }

            // Status-change event
            eventRepository.save(PaymentEvent.builder()
                    .payment(p)
                    .eventType("STATUS_CHANGED")
                    .oldStatus(PaymentStatus.PENDING)
                    .newStatus(status)
                    .actor(PaymentEventActor.SYSTEM)
                    .build());

            if (collector != null) collector.add(p);
        }
    }

    private void seedSettlement(Shop shop, SettlementStatus status,
                                 int fromDaysAgo, int toDaysAgo,
                                 List<Payment> payments, int fromIdx, int toIdx) {
        if (payments.isEmpty()) return;
        toIdx = Math.min(toIdx, payments.size());
        fromIdx = Math.min(fromIdx, toIdx);
        if (fromIdx >= toIdx) return;

        List<Payment> slice = payments.subList(fromIdx, toIdx);
        long gross    = slice.stream().mapToLong(Payment::getAmount).sum();
        long fees     = (long)(gross * 0.025);
        long refunds  = gross / 20;
        long net      = gross - fees - refunds;

        LocalDateTime from = LocalDateTime.now().minusDays(fromDaysAgo + 14);
        LocalDateTime to   = LocalDateTime.now().minusDays(toDaysAgo);

        Settlement s = settlementRepository.save(Settlement.builder()
                .shop(shop)
                .currency("USD")
                .status(status)
                .periodFrom(from).periodTo(to)
                .totalGrossAmount(gross)
                .totalFees(fees)
                .totalRefunds(refunds)
                .netAmount(net)
                .paymentCount(slice.size())
                .confirmedAt(status == SettlementStatus.CONFIRMED || status == SettlementStatus.PAID
                        ? LocalDateTime.now().minusDays(2) : null)
                .paidAt(status == SettlementStatus.PAID ? LocalDateTime.now().minusDays(1) : null)
                .build());

        for (Payment p : slice) {
            long pFee = (long)(p.getAmount() * 0.025);
            settlementItemRepository.save(SettlementItem.builder()
                    .settlement(s)
                    .referenceId(p.getId())
                    .referenceType(SettlementItemType.PAYMENT)
                    .grossAmount(p.getAmount())
                    .feeAmount(pFee)
                    .refundAmount(0L)
                    .netAmount(p.getAmount() - pFee)
                    .currency(p.getCurrency())
                    .build());
        }
    }

    private void seedDispute(Payment payment, DisputeStatus status, String reason, String providerRef) {
        Dispute d = disputeRepository.save(Dispute.builder()
                .payment(payment)
                .shop(payment.getShop())
                .providerCode("MOCK")
                .providerDisputeRef(providerRef)
                .status(status)
                .reason(reason)
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .dueDate(LocalDateTime.now().plusDays(7))
                .build());

        disputeEventRepository.save(DisputeEvent.builder()
                .dispute(d)
                .eventType(DisputeEventType.CREATED)
                .newStatus(status)
                .actor(DisputeActor.ADMIN)
                .description("Dispute opened: " + reason)
                .build());
    }

    private void saveNotification(NotificationType type, NotificationSeverity severity,
                                   String title, String body, boolean read) {
        notificationRepository.save(Notification.builder()
                .type(type).severity(severity).title(title).body(body).isRead(read)
                .build());
    }

    private void seedReconciliation(List<Payment> succeeded, UUID shopId) {
        // ── Import 1: Completed, some mismatches ─────────────────────────────
        ReconciliationImport imp1 = reconImportRepository.save(ReconciliationImport.builder()
                .providerCode("MOCK")
                .fileName("stripe_reconciliation_may2026.csv")
                .fileSize(8192L)
                .status(ReconciliationImportStatus.COMPLETED)
                .periodFrom(LocalDateTime.now().minusDays(35))
                .periodTo(LocalDateTime.now().minusDays(16))
                .totalRecords(20)
                .matchedCount(15)
                .mismatchCount(3)
                .missingInternalCount(1)
                .missingProviderCount(1)
                .completedAt(LocalDateTime.now().minusDays(15))
                .build());

        int itemCount = Math.min(15, succeeded.size());
        for (int i = 0; i < itemCount; i++) {
            Payment p = succeeded.get(i);
            reconItemRepository.save(ReconciliationItem.builder()
                    .reconciliationImport(imp1)
                    .providerRef(p.getId().toString().substring(0, 8).toUpperCase() + "-STRIPE")
                    .providerAmount(p.getAmount())
                    .providerCurrency(p.getCurrency())
                    .providerStatus("SUCCESS")
                    .internalPaymentId(p.getId())
                    .internalAmount(p.getAmount())
                    .internalStatus("SUCCEEDED")
                    .matchStatus(MatchStatus.MATCHED)
                    .reviewStatus(ReviewStatus.REVIEWED)
                    .build());
        }

        // Amount mismatch items
        if (succeeded.size() > 15) {
            for (int i = 15; i < Math.min(18, succeeded.size()); i++) {
                Payment p = succeeded.get(i);
                reconItemRepository.save(ReconciliationItem.builder()
                        .reconciliationImport(imp1)
                        .providerRef(p.getId().toString().substring(0, 8).toUpperCase() + "-STRIPE")
                        .providerAmount(p.getAmount() + 100)   // provider shows +$1 difference
                        .providerCurrency(p.getCurrency())
                        .providerStatus("SUCCESS")
                        .internalPaymentId(p.getId())
                        .internalAmount(p.getAmount())
                        .internalStatus("SUCCEEDED")
                        .matchStatus(MatchStatus.AMOUNT_MISMATCH)
                        .reviewStatus(ReviewStatus.PENDING)
                        .build());
            }
        }

        // Missing internal (provider has it, we don't)
        reconItemRepository.save(ReconciliationItem.builder()
                .reconciliationImport(imp1)
                .providerRef("STRIPE-MISSING-" + rng.nextInt(99999))
                .providerAmount(15000L)
                .providerCurrency("USD")
                .providerStatus("SUCCESS")
                .matchStatus(MatchStatus.MISSING_INTERNAL)
                .reviewStatus(ReviewStatus.PENDING)
                .build());

        // Missing provider (we have it, provider doesn't)
        if (!succeeded.isEmpty()) {
            Payment mp = succeeded.get(succeeded.size() - 1);
            reconItemRepository.save(ReconciliationItem.builder()
                    .reconciliationImport(imp1)
                    .providerRef(null)
                    .internalPaymentId(mp.getId())
                    .internalAmount(mp.getAmount())
                    .internalStatus("SUCCEEDED")
                    .matchStatus(MatchStatus.MISSING_PROVIDER)
                    .reviewStatus(ReviewStatus.PENDING)
                    .build());
        }

        // ── Import 2: Recent, fully matched ──────────────────────────────────
        ReconciliationImport imp2 = reconImportRepository.save(ReconciliationImport.builder()
                .providerCode("MOCK")
                .fileName("stripe_reconciliation_june2026.csv")
                .fileSize(5120L)
                .status(ReconciliationImportStatus.COMPLETED)
                .periodFrom(LocalDateTime.now().minusDays(14))
                .periodTo(LocalDateTime.now().minusDays(1))
                .totalRecords(8)
                .matchedCount(8)
                .mismatchCount(0)
                .missingInternalCount(0)
                .missingProviderCount(0)
                .completedAt(LocalDateTime.now().minusHours(2))
                .build());

        List<Payment> recent = succeeded.subList(Math.max(0, succeeded.size() - 8), succeeded.size());
        for (Payment p : recent) {
            reconItemRepository.save(ReconciliationItem.builder()
                    .reconciliationImport(imp2)
                    .providerRef(p.getId().toString().substring(0, 8).toUpperCase() + "-STR")
                    .providerAmount(p.getAmount())
                    .providerCurrency(p.getCurrency())
                    .providerStatus("SUCCESS")
                    .internalPaymentId(p.getId())
                    .internalAmount(p.getAmount())
                    .internalStatus("SUCCEEDED")
                    .matchStatus(MatchStatus.MATCHED)
                    .reviewStatus(ReviewStatus.REVIEWED)
                    .build());
        }
    }

    private <T> T pick(T[] arr) { return arr[rng.nextInt(arr.length)]; }
}
