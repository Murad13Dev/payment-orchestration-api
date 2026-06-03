CREATE TABLE accounts (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_id    UUID        NOT NULL,
    entity_type  VARCHAR(20) NOT NULL,
    currency     VARCHAR(3)  NOT NULL,
    created_at   TIMESTAMP   NOT NULL DEFAULT now(),

    CONSTRAINT uq_account UNIQUE (entity_id, entity_type, currency)
);

CREATE TABLE ledger_entries (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id      UUID         NOT NULL REFERENCES accounts(id),
    amount          BIGINT       NOT NULL,   -- positive = credit, negative = debit (cents)
    entry_type      VARCHAR(30)  NOT NULL,
    reference_id    UUID,
    reference_type  VARCHAR(20),
    description     VARCHAR(500),
    created_at      TIMESTAMP    NOT NULL DEFAULT now()
    -- NO updated_at: ledger entries are immutable
);

CREATE TABLE balances (
    id           UUID      PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id   UUID      NOT NULL UNIQUE REFERENCES accounts(id),
    balance      BIGINT    NOT NULL DEFAULT 0,
    updated_at   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_ledger_entries_account   ON ledger_entries (account_id, created_at DESC);
CREATE INDEX idx_ledger_entries_reference ON ledger_entries (reference_id, reference_type);
