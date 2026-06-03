CREATE TABLE refund_attempts (
    id                  UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    refund_id           UUID         NOT NULL REFERENCES refunds(id),
    connector_id        UUID         REFERENCES shop_connectors(id),
    terminal_id         UUID         REFERENCES psp_terminals(id),
    provider_code       VARCHAR(50),
    provider_refund_ref VARCHAR(255),
    provider_status     VARCHAR(100),
    status              VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    error_code          VARCHAR(100),
    error_message       TEXT,
    raw_response        TEXT,
    started_at          TIMESTAMP,
    ended_at            TIMESTAMP,
    created_at          TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_refund_attempts_refund ON refund_attempts (refund_id);
