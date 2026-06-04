package com.payment.orchestration.incident.runbook;

import com.payment.orchestration.incident.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory registry of operational runbooks.
 * Runbooks are defined in code so they are version-controlled and reviewed via PR.
 * Never store runbooks in the database — they must go through the same change process
 * as the code they describe.
 */
@Component
public class RunbookRegistry {

    private final Map<String, RunbookEntry> runbooks = new LinkedHashMap<>();

    public RunbookRegistry() {
        register(providerDown());
        register(dbOutage());
        register(webhookStorm());
        register(paymentStuck());
        register(settlementMismatch());
        register(fraudSpike());
    }

    public Collection<RunbookEntry> all()              { return runbooks.values(); }
    public Optional<RunbookEntry>   find(String id)    { return Optional.ofNullable(runbooks.get(id)); }

    private void register(RunbookEntry e) { runbooks.put(e.id(), e); }

    // ── Runbook definitions ───────────────────────────────────────────────────

    private static RunbookEntry providerDown() {
        return new RunbookEntry(
                "provider-down",
                "PSP / Payment Provider Unavailable",
                IncidentSeverity.SEV2,
                "Multiple consecutive payment failures for a single provider. Notification: PROVIDER_DOWN. "
                        + "Detection: all attempts via provider return PROVIDER_UNAVAILABLE or ADAPTER_ERROR.",
                List.of(
                        "1. Check provider status page (bookmark in ops wiki).",
                        "2. In Admin Panel → Connectors: disable affected provider's connectors to stop routing.",
                        "3. Verify other active connectors are handling load (check Dashboard metrics).",
                        "4. Check for stuck IN_PROGRESS payments — use /admin/operations/stuck-payments.",
                        "5. Force-fail stuck payments if provider has confirmed they were not processed."
                ),
                List.of(
                        "1. Confirm provider is back: run test payment in sandbox mode.",
                        "2. Re-enable provider connectors in Admin Panel.",
                        "3. Resolve any stuck payments via /admin/operations/refresh-status.",
                        "4. Verify webhook backlog is clearing — check /admin/operations/failed-webhooks.",
                        "5. Resolve this incident with resolution notes."
                ),
                "SEV2: Notify Tech Lead within 15 min. If affects >30% of volume, escalate to CTO.",
                "We are currently experiencing issues with [PROVIDER]. Payments via this method may be temporarily unavailable. "
                        + "Other payment methods remain fully operational. We are working to resolve this.",
                "Disable provider connectors via Admin Panel → Connectors → Status: INACTIVE. "
                        + "No code rollback needed — routing is config-driven."
        );
    }

    private static RunbookEntry dbOutage() {
        return new RunbookEntry(
                "db-outage",
                "Database Outage or Connectivity Loss",
                IncidentSeverity.SEV1,
                "Application cannot reach PostgreSQL. Health check /actuator/health returns DOWN on db component. "
                        + "All API calls return 503 or connection errors in logs.",
                List.of(
                        "1. Verify DB host is reachable: ping/psql from app server.",
                        "2. Check PostgreSQL logs on DB server for crash/OOM/disk-full.",
                        "3. Check connection pool exhaustion — look for HikariCP timeout errors in app logs.",
                        "4. If read-replica issue: verify primary is healthy, failover if needed.",
                        "5. Do NOT attempt DB schema changes during outage."
                ),
                List.of(
                        "1. Restore DB service or fail over to replica.",
                        "2. Restart app if connection pool is exhausted and not self-recovering.",
                        "3. Verify Flyway migrations did not leave schema in partial state.",
                        "4. Check for IN_PROGRESS payments that need status resolution.",
                        "5. Run /admin/privacy/run-retention if retention job was missed."
                ),
                "SEV1: Page on-call engineer immediately. Escalate to CTO within 5 min if not resolved.",
                "We are experiencing a technical issue affecting payment processing. All teams are working to restore service. "
                        + "We will provide an update every 15 minutes.",
                "If DB is unrecoverable: restore from latest backup (see /admin/backup/status). "
                        + "See BACKUP_RESTORE.md in ops repository for full restore procedure."
        );
    }

    private static RunbookEntry webhookStorm() {
        return new RunbookEntry(
                "webhook-storm",
                "Webhook Delivery Failures / Dead Letter Backlog",
                IncidentSeverity.SEV3,
                "Large number of FAILED or DEAD_LETTER webhook events. "
                        + "Notification: WEBHOOK_DEAD_LETTER appears repeatedly. "
                        + "/admin/operations/failed-webhooks shows growing backlog.",
                List.of(
                        "1. Check merchant's webhook endpoint — is it returning non-2xx?",
                        "2. Check /admin/operations/failed-webhooks for volume and affected shops.",
                        "3. If merchant endpoint is down: events will auto-retry per retry policy.",
                        "4. If system-side issue: check app logs for delivery errors."
                ),
                List.of(
                        "1. Confirm merchant webhook endpoint is healthy.",
                        "2. Use /admin/webhook-events/{id}/resend to retry dead-lettered events.",
                        "3. Notify affected merchant if backlog exceeds 1h of events.",
                        "4. Clear resolved incidents and verify webhook queue is draining."
                ),
                "SEV3: Notify merchant success team within 1 hour. Escalate if affecting premium merchant.",
                "We detected issues delivering webhook notifications to your endpoint [MERCHANT_WEBHOOK_URL]. "
                        + "Our team is investigating. Please ensure your endpoint is reachable and returns HTTP 2xx.",
                "No rollback needed — webhook events are persisted and can be replayed."
        );
    }

    private static RunbookEntry paymentStuck() {
        return new RunbookEntry(
                "payment-stuck",
                "Payments Stuck in IN_PROGRESS",
                IncidentSeverity.SEV2,
                "Payments remain IN_PROGRESS longer than payment-timeout-minutes (default: 15 min). "
                        + "Visible in /admin/operations/stuck-payments. "
                        + "Typically caused by provider timeout or adapter crash.",
                List.of(
                        "1. Check /admin/operations/stuck-payments for count and affected shops.",
                        "2. For each stuck payment: try /admin/operations/payments/{id}/refresh-status.",
                        "3. If provider confirmed not processed: use force-fail with note.",
                        "4. Check if StuckPaymentJob is running (look for STUCK_PAYMENT_JOB in job_execution_logs)."
                ),
                List.of(
                        "1. Verify StuckPaymentJob is running and completing successfully.",
                        "2. All stuck payments resolved via refresh-status or force-fail.",
                        "3. Notify affected merchants if payments needed to be re-created.",
                        "4. Review attempt raw data (if available) to find root cause."
                ),
                "SEV2: Notify Tech Lead if >10 payments stuck or stuck for >30 min.",
                "Some payments may be experiencing delays. We are investigating and will notify affected customers.",
                "StuckPaymentJob auto-resolves these after timeout. For immediate resolution, use Manual Operations Panel."
        );
    }

    private static RunbookEntry settlementMismatch() {
        return new RunbookEntry(
                "settlement-mismatch",
                "Settlement or Reconciliation Mismatch",
                IncidentSeverity.SEV3,
                "Reconciliation import shows AMOUNT_MISMATCH or MISSING_INTERNAL items. "
                        + "Notification: RECONCILIATION_MISMATCH. "
                        + "Ledger entries do not match provider statement.",
                List.of(
                        "1. Open /admin/reconciliation to identify mismatched items.",
                        "2. Cross-reference with provider's transaction report.",
                        "3. Do NOT adjust ledger manually — contact Finance team first.",
                        "4. Check if duplicate payment_attempt records exist for the payment."
                ),
                List.of(
                        "1. Finance team reviews and approves each mismatch.",
                        "2. Mark reviewed items via /admin/reconciliation/items/{id}/review.",
                        "3. If provider owes funds: raise dispute with provider through their portal.",
                        "4. Update settlement status accordingly after resolution."
                ),
                "SEV3: Notify Finance team within 2 hours. Escalate if mismatch > $1000.",
                "Internal only — do not communicate externally until Finance has reviewed.",
                "Do not modify ledger or settlement records without Finance approval. "
                        + "All changes must be audited."
        );
    }

    private static RunbookEntry fraudSpike() {
        return new RunbookEntry(
                "fraud-spike",
                "High Decline Rate / Fraud Spike",
                IncidentSeverity.SEV2,
                "Payment decline rate exceeds threshold (default 30%) in the last hour. "
                        + "Notification: HIGH_DECLINE_RATE. Detected by HighDeclineRateJob.",
                List.of(
                        "1. Check Dashboard metrics for decline rate trend.",
                        "2. Identify pattern: specific shop, country, IP range, card BIN.",
                        "3. If fraud attack: block emails/IPs/countries via /admin/risk.",
                        "4. Consider increasing velocity limits temporarily.",
                        "5. Alert fraud team if card testing attack suspected."
                ),
                List.of(
                        "1. Decline rate returns below threshold.",
                        "2. Fraudulent accounts blocked in risk rules.",
                        "3. Review velocity limits and tighten if needed.",
                        "4. Document attack pattern for future reference."
                ),
                "SEV2: Notify Risk team immediately. Escalate to CTO if card testing attack confirmed.",
                "Internal only — do not alert merchants unless their specific shop is targeted.",
                "Increase velocity limits or block specific countries/IPs via Admin Panel → Risk Management. "
                        + "Changes take effect immediately without deployment."
        );
    }
}
