CREATE TABLE business_entities
(
    id              UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    name            VARCHAR(255)    NOT NULL,
    registration_no VARCHAR(100),
    country         CHAR(2)         NOT NULL,
    contact_email   VARCHAR(255)    NOT NULL,
    contact_phone   VARCHAR(50),
    status          VARCHAR(50)     NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_business_entities_status ON business_entities (status);
CREATE INDEX idx_business_entities_name   ON business_entities (name);
