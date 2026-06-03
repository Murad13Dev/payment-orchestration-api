CREATE TABLE psp_terminals
(
    id          UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    provider_id UUID         NOT NULL REFERENCES providers (id),
    name        VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    credentials TEXT         NOT NULL,
    status      VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_psp_terminals_provider_id ON psp_terminals (provider_id);
CREATE INDEX idx_psp_terminals_status      ON psp_terminals (status);
