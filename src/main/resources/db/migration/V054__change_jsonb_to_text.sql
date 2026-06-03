-- Hibernate 6 + @Convert(JsonMapConverter) is incompatible with JSONB column type
-- (binds String as VARCHAR, PostgreSQL rejects type mismatch even for NULLs).
-- TEXT stores JSON strings without type enforcement — functionally equivalent for our use case.

ALTER TABLE payments ALTER COLUMN metadata TYPE TEXT USING metadata::TEXT;
ALTER TABLE payment_events ALTER COLUMN metadata TYPE TEXT USING metadata::TEXT;
ALTER TABLE withdrawals ALTER COLUMN metadata TYPE TEXT USING metadata::TEXT;
ALTER TABLE risk_checks ALTER COLUMN triggered_rules TYPE TEXT USING triggered_rules::TEXT;
