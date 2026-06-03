CREATE TABLE payment_attempts (
    id                   UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id           UUID         NOT NULL REFERENCES payments(id),
    connector_id         UUID         REFERENCES shop_connectors(id),
    terminal_id          UUID         REFERENCES psp_terminals(id),
    provider_code        VARCHAR(50),
    attempt_number       INTEGER      NOT NULL DEFAULT 1,
    status               VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    provider_payment_ref VARCHAR(255),
    provider_status      VARCHAR(100),
    error_code           VARCHAR(100),
    error_message        TEXT,
    raw_request          TEXT,
    raw_response         TEXT,
    started_at           TIMESTAMP,
    ended_at             TIMESTAMP,
    created_at           TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_attempts_payment ON payment_attempts (payment_id);
