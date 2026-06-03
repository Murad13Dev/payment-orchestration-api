-- Blocked emails list
CREATE TABLE blocked_emails (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    email       VARCHAR(255) NOT NULL,
    shop_id     UUID         REFERENCES shops(id),     -- NULL = global
    reason      VARCHAR(500),
    created_by  UUID,
    created_at  TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT uq_blocked_email UNIQUE (email, shop_id)
);

-- Blocked countries list
CREATE TABLE blocked_countries (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code VARCHAR(2)  NOT NULL UNIQUE,
    reason       VARCHAR(500),
    created_by   UUID,
    created_at   TIMESTAMP   NOT NULL DEFAULT now()
);

-- Velocity limits: max N transactions per window per dimension
CREATE TABLE velocity_limits (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id         UUID        REFERENCES shops(id),   -- NULL = global
    dimension       VARCHAR(20) NOT NULL,               -- EMAIL, IP
    max_attempts    INTEGER     NOT NULL DEFAULT 10,
    window_minutes  INTEGER     NOT NULL DEFAULT 60,
    risk_decision   VARCHAR(20) NOT NULL DEFAULT 'BLOCK',
    is_active       BOOLEAN     NOT NULL DEFAULT true,
    created_at      TIMESTAMP   NOT NULL DEFAULT now()
);

-- Risk check log per payment
CREATE TABLE risk_checks (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id      UUID        NOT NULL REFERENCES payments(id),
    shop_id         UUID        NOT NULL REFERENCES shops(id),
    risk_decision   VARCHAR(20) NOT NULL,
    triggered_rules JSONB,
    created_at      TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_risk_checks_payment ON risk_checks (payment_id);
