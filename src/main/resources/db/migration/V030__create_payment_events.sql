CREATE TABLE payment_events (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id  UUID        NOT NULL REFERENCES payments(id),
    event_type  VARCHAR(50) NOT NULL,
    old_status  VARCHAR(30),
    new_status  VARCHAR(30),
    actor       VARCHAR(20) NOT NULL DEFAULT 'SYSTEM',
    metadata    JSONB,
    created_at  TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_events_payment ON payment_events (payment_id);
