CREATE TABLE checkout_sessions (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id  UUID         NOT NULL UNIQUE REFERENCES payments(id),
    token       VARCHAR(255) NOT NULL UNIQUE,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    expires_at  TIMESTAMP    NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_checkout_sessions_token ON checkout_sessions (token);
