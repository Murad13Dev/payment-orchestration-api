CREATE TABLE payment_fees (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_id     UUID          NOT NULL,
    reference_type   VARCHAR(20)   NOT NULL,
    connector_id     UUID          REFERENCES shop_connectors(id),
    fee_type         VARCHAR(5)    NOT NULL,
    gross_amount     BIGINT        NOT NULL,
    fee_amount       BIGINT        NOT NULL,
    net_amount       BIGINT        NOT NULL,
    fee_percent      DECIMAL(7,4),
    min_fee_cents    BIGINT,
    currency         VARCHAR(3)    NOT NULL,
    created_at       TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_payment_fees_reference ON payment_fees (reference_id, reference_type);
