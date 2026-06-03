CREATE TABLE settlement_items (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    settlement_id   UUID         NOT NULL REFERENCES settlements(id),
    reference_id    UUID         NOT NULL,
    reference_type  VARCHAR(20)  NOT NULL,
    gross_amount    BIGINT       NOT NULL DEFAULT 0,
    fee_amount      BIGINT       NOT NULL DEFAULT 0,
    refund_amount   BIGINT       NOT NULL DEFAULT 0,
    net_amount      BIGINT       NOT NULL DEFAULT 0,
    currency        VARCHAR(3)   NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_settlement_items_settlement  ON settlement_items (settlement_id);
CREATE INDEX idx_settlement_items_reference   ON settlement_items (reference_id, reference_type);
