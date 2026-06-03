CREATE TABLE withdrawal_attempts (
    id                   UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    withdrawal_id        UUID         NOT NULL REFERENCES withdrawals(id),
    connector_id         UUID         REFERENCES shop_connectors(id),
    terminal_id          UUID         REFERENCES psp_terminals(id),
    provider_code        VARCHAR(50),
    attempt_number       INTEGER      NOT NULL DEFAULT 1,
    status               VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    provider_withdrawal_ref VARCHAR(255),
    provider_status      VARCHAR(100),
    error_code           VARCHAR(100),
    error_message        TEXT,
    raw_response         TEXT,
    started_at           TIMESTAMP,
    ended_at             TIMESTAMP,
    created_at           TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_withdrawal_attempts ON withdrawal_attempts (withdrawal_id);
