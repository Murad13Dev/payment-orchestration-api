CREATE TABLE merchant_webhook_events (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id       UUID         NOT NULL REFERENCES payments(id),
    shop_id          UUID         NOT NULL REFERENCES shops(id),
    event_type       VARCHAR(50)  NOT NULL,
    webhook_url      VARCHAR(1000) NOT NULL,
    payload          TEXT         NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    attempt_count    INTEGER      NOT NULL DEFAULT 0,
    max_attempts     INTEGER      NOT NULL DEFAULT 3,
    last_attempt_at  TIMESTAMP,
    next_retry_at    TIMESTAMP,
    response_status  INTEGER,
    response_body    TEXT,
    created_at       TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_merchant_webhooks_payment ON merchant_webhook_events (payment_id);
CREATE INDEX idx_merchant_webhooks_retry   ON merchant_webhook_events (status, next_retry_at)
    WHERE status IN ('PENDING', 'FAILED');
