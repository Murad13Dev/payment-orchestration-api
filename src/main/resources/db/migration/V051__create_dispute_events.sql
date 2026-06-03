CREATE TABLE dispute_events (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    dispute_id  UUID        NOT NULL REFERENCES disputes(id),
    event_type  VARCHAR(50) NOT NULL,
    old_status  VARCHAR(30),
    new_status  VARCHAR(30),
    actor       VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    description VARCHAR(1000),
    created_at  TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_dispute_events_dispute ON dispute_events (dispute_id);
