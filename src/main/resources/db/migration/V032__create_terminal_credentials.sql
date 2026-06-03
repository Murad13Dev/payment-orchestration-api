CREATE TABLE terminal_credentials (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    terminal_id      UUID         NOT NULL REFERENCES psp_terminals(id),
    environment      VARCHAR(20)  NOT NULL DEFAULT 'SANDBOX',
    encrypted_config TEXT         NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    rotated_at       TIMESTAMP,
    created_at       TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT now()
);

-- Only one ACTIVE credential per (terminal, environment) at a time
CREATE UNIQUE INDEX uq_active_terminal_credential
    ON terminal_credentials (terminal_id, environment)
    WHERE status = 'ACTIVE';

CREATE INDEX idx_terminal_credentials_terminal ON terminal_credentials (terminal_id);
