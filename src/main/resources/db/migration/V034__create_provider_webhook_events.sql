CREATE TABLE provider_webhook_events (
    id                  UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_code       VARCHAR(50)  NOT NULL,
    provider_event_id   VARCHAR(255),
    payment_id          UUID         REFERENCES payments(id),
    payment_attempt_id  UUID         REFERENCES payment_attempts(id),
    raw_headers         TEXT         NOT NULL,
    raw_body            TEXT         NOT NULL,
    status              VARCHAR(20)  NOT NULL DEFAULT 'RECEIVED',
    processing_error    TEXT,
    received_at         TIMESTAMP    NOT NULL DEFAULT now(),
    processed_at        TIMESTAMP,

    CONSTRAINT uq_provider_event_id UNIQUE (provider_code, provider_event_id)
);

CREATE INDEX idx_webhook_events_provider ON provider_webhook_events (provider_code, status);
CREATE INDEX idx_webhook_events_payment  ON provider_webhook_events (payment_id);
