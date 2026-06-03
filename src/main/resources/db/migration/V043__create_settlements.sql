CREATE TABLE settlements (
    id                  UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id             UUID          NOT NULL REFERENCES shops(id),
    currency            VARCHAR(3)    NOT NULL,
    status              VARCHAR(20)   NOT NULL DEFAULT 'DRAFT',
    period_from         TIMESTAMP     NOT NULL,
    period_to           TIMESTAMP     NOT NULL,
    total_gross_amount  BIGINT        NOT NULL DEFAULT 0,
    total_fees          BIGINT        NOT NULL DEFAULT 0,
    total_refunds       BIGINT        NOT NULL DEFAULT 0,
    net_amount          BIGINT        NOT NULL DEFAULT 0,
    payment_count       INTEGER       NOT NULL DEFAULT 0,
    notes               VARCHAR(1000),
    created_by          UUID,
    confirmed_at        TIMESTAMP,
    paid_at             TIMESTAMP,
    cancelled_at        TIMESTAMP,
    created_at          TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_settlements_shop ON settlements (shop_id, status);
