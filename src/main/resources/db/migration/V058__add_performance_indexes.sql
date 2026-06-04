-- ============================================================
-- EPIC 64: Database Performance & Partitioning
-- Adds missing composite and partial indexes on high-growth tables.
--
-- NOTE for production deployments with large existing data:
--   Run each CREATE INDEX with CONCURRENTLY outside a transaction:
--   e.g.  SET session_replication_role = replica;
--         CREATE INDEX CONCURRENTLY <name> ON <table> (...);
--   This migration omits CONCURRENTLY because it is safe for fresh installs.
-- ============================================================

-- ── payments ─────────────────────────────────────────────────────────────────
-- Admin list: shop_id + status + created_at covers the common combo filter
CREATE INDEX IF NOT EXISTS idx_payments_shop_status_created
    ON payments (shop_id, status, created_at DESC);

-- Stuck-payment detection: partial index covers only IN_PROGRESS rows
CREATE INDEX IF NOT EXISTS idx_payments_in_progress_updated
    ON payments (updated_at)
    WHERE status = 'IN_PROGRESS';

-- ── payment_attempts ──────────────────────────────────────────────────────────
-- Provider performance reports (EPIC 59 + reconciliation)
CREATE INDEX IF NOT EXISTS idx_attempts_provider_created
    ON payment_attempts (provider_code, created_at DESC);

-- Stuck-attempt detection: partial index for PROCESSING only
CREATE INDEX IF NOT EXISTS idx_attempts_processing_started
    ON payment_attempts (started_at)
    WHERE status = 'PROCESSING';

-- Normalized error code (EPIC 59) — supports error-pattern queries
CREATE INDEX IF NOT EXISTS idx_attempts_normalized_error
    ON payment_attempts (normalized_error_code)
    WHERE normalized_error_code IS NOT NULL;

-- ── payment_events ────────────────────────────────────────────────────────────
-- Timeline queries need created_at ordering independent of payment_id
CREATE INDEX IF NOT EXISTS idx_events_created
    ON payment_events (created_at DESC);

-- ── merchant_webhook_events ───────────────────────────────────────────────────
-- EPIC 61 /failed-webhooks: status + created_at page query
CREATE INDEX IF NOT EXISTS idx_merchant_webhooks_status_created
    ON merchant_webhook_events (status, created_at DESC);

-- Shop-level webhook history
CREATE INDEX IF NOT EXISTS idx_merchant_webhooks_shop_created
    ON merchant_webhook_events (shop_id, created_at DESC);

-- ── provider_webhook_events ───────────────────────────────────────────────────
-- Retention cleanup (EPIC 63) uses received_at
CREATE INDEX IF NOT EXISTS idx_provider_webhooks_received
    ON provider_webhook_events (received_at DESC);

-- ── refunds ───────────────────────────────────────────────────────────────────
-- EPIC 61 /failed-refunds list
CREATE INDEX IF NOT EXISTS idx_refunds_status_created
    ON refunds (status, created_at DESC);

-- ── audit_logs ────────────────────────────────────────────────────────────────
-- Composite for common filter: actor + time range
CREATE INDEX IF NOT EXISTS idx_audit_logs_actor_created
    ON audit_logs (actor_id, created_at DESC);

-- ── ledger_entries ────────────────────────────────────────────────────────────
-- Already well-indexed. Reference type coverage for EPIC 69 consistency checks:
CREATE INDEX IF NOT EXISTS idx_ledger_reference_type_created
    ON ledger_entries (reference_type, created_at DESC);
