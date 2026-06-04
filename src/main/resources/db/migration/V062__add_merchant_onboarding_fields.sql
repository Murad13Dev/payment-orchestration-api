-- Merchant onboarding status and technical contact fields
ALTER TABLE merchants
    ADD COLUMN IF NOT EXISTS onboarding_status     VARCHAR(30)  NOT NULL DEFAULT 'DRAFT',
    ADD COLUMN IF NOT EXISTS technical_contact_name  VARCHAR(255),
    ADD COLUMN IF NOT EXISTS technical_contact_email VARCHAR(255),
    ADD COLUMN IF NOT EXISTS technical_contact_phone VARCHAR(50),
    ADD COLUMN IF NOT EXISTS webhook_validated_at    TIMESTAMP,
    ADD COLUMN IF NOT EXISTS go_live_at              TIMESTAMP;

CREATE INDEX IF NOT EXISTS idx_merchants_onboarding_status ON merchants (onboarding_status);

-- Shop test mode flag (EPIC 68: test payments route to mock adapter)
ALTER TABLE shops
    ADD COLUMN IF NOT EXISTS test_mode BOOLEAN NOT NULL DEFAULT FALSE;
