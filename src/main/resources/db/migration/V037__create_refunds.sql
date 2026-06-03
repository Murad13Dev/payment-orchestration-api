CREATE TABLE refunds (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id  UUID         NOT NULL REFERENCES payments(id),
    amount      BIGINT       NOT NULL,
    currency    VARCHAR(3)   NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'CREATED',
    reason      VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_refunds_payment ON refunds (payment_id);
