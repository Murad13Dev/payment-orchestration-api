CREATE TABLE disputes (
    id                  UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id          UUID         NOT NULL REFERENCES payments(id),
    shop_id             UUID         NOT NULL REFERENCES shops(id),
    provider_code       VARCHAR(50),
    provider_dispute_ref VARCHAR(255),
    status              VARCHAR(30)  NOT NULL DEFAULT 'OPEN',
    reason              VARCHAR(255),
    amount              BIGINT       NOT NULL,
    currency            VARCHAR(3)   NOT NULL,
    due_date            TIMESTAMP,
    notes               TEXT,
    created_at          TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_disputes_payment ON disputes (payment_id);
CREATE INDEX idx_disputes_status  ON disputes (status);
