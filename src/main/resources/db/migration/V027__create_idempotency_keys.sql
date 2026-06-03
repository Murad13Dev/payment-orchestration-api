CREATE TABLE idempotency_keys (
    id             UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    api_key_id     UUID         NOT NULL REFERENCES shop_api_keys(id),
    shop_id        UUID         NOT NULL REFERENCES shops(id),
    idempotency_key VARCHAR(255) NOT NULL,
    request_hash   VARCHAR(64)  NOT NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'PROCESSING',
    response_status INTEGER,
    response_body  TEXT,
    created_at     TIMESTAMP    NOT NULL DEFAULT now(),
    expires_at     TIMESTAMP    NOT NULL,

    CONSTRAINT uq_idempotency_per_api_key UNIQUE (api_key_id, idempotency_key)
);

CREATE INDEX idx_idempotency_lookup ON idempotency_keys (api_key_id, idempotency_key);
