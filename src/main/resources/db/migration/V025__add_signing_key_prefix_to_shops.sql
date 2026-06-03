-- Store first 12 chars of signing key in plain text for masked display.
-- The full signing_key column now stores AES-256-GCM encrypted value.
ALTER TABLE shops
    ADD COLUMN signing_key_prefix VARCHAR(20);

-- Backfill prefix from existing plain-text keys (if any)
UPDATE shops
SET signing_key_prefix = LEFT(signing_key, 12)
WHERE signing_key_prefix IS NULL AND signing_key IS NOT NULL;

COMMENT ON COLUMN shops.signing_key        IS 'AES-256-GCM encrypted signing key (base64 encoded)';
COMMENT ON COLUMN shops.signing_key_prefix IS 'First 12 chars of key — safe to display, never changes after generation';
