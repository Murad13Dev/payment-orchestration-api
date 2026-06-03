CREATE TABLE shop_api_keys
(
    id          UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    shop_id     UUID         NOT NULL REFERENCES shops (id),
    name        VARCHAR(255) NOT NULL,
    key_prefix  VARCHAR(20)  NOT NULL,
    secret_hash VARCHAR(64)  NOT NULL,
    status      VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    last_used_at TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_api_keys_secret_hash UNIQUE (secret_hash)
);

CREATE INDEX idx_shop_api_keys_shop_id     ON shop_api_keys (shop_id);
CREATE INDEX idx_shop_api_keys_secret_hash ON shop_api_keys (secret_hash);
CREATE INDEX idx_shop_api_keys_status      ON shop_api_keys (status);

COMMENT ON COLUMN shop_api_keys.key_prefix  IS 'First 12 chars of the key for UI display (e.g. sk_a1b2c3d4)';
COMMENT ON COLUMN shop_api_keys.secret_hash IS 'SHA-256 hex hash of the full API key — plaintext never stored';
