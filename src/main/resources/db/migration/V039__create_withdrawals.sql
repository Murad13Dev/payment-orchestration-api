CREATE TABLE withdrawals (
    id                       UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id                  UUID          NOT NULL REFERENCES shops(id),
    merchant_withdrawal_id   VARCHAR(255)  NOT NULL,
    amount                   BIGINT        NOT NULL,
    currency                 VARCHAR(3)    NOT NULL,
    status                   VARCHAR(20)   NOT NULL DEFAULT 'CREATED',
    description              VARCHAR(500),
    beneficiary_name         VARCHAR(255),
    beneficiary_account      TEXT,                           -- AES-256-GCM encrypted
    webhook_url              VARCHAR(1000),
    routing_group            VARCHAR(100),
    selected_connector_id    UUID          REFERENCES shop_connectors(id),
    selected_terminal_id     UUID          REFERENCES psp_terminals(id),
    metadata                 JSONB,
    created_at               TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at               TIMESTAMP     NOT NULL DEFAULT now(),

    CONSTRAINT uq_withdrawal_merchant_id UNIQUE (shop_id, merchant_withdrawal_id)
);

CREATE INDEX idx_withdrawals_shop   ON withdrawals (shop_id);
CREATE INDEX idx_withdrawals_status ON withdrawals (status);
