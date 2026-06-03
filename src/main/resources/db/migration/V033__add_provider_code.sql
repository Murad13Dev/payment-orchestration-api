ALTER TABLE providers ADD COLUMN IF NOT EXISTS code VARCHAR(50);

CREATE UNIQUE INDEX uq_provider_code ON providers (code) WHERE code IS NOT NULL;
