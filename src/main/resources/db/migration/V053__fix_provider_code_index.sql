-- Provider code is used for adapter lookup, not as a unique business key.
-- Multiple provider records can share the same adapter code (e.g. both Stripe and Adyen use "MOCK" in dev).
DROP INDEX IF EXISTS uq_provider_code;

CREATE INDEX IF NOT EXISTS idx_provider_code ON providers (code) WHERE code IS NOT NULL;
