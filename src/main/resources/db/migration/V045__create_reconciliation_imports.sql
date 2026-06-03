CREATE TABLE reconciliation_imports (
    id                      UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_code           VARCHAR(50)  NOT NULL,
    file_name               VARCHAR(500) NOT NULL,
    file_size               BIGINT,
    status                  VARCHAR(20)  NOT NULL DEFAULT 'UPLOADED',
    period_from             TIMESTAMP,
    period_to               TIMESTAMP,
    total_records           INTEGER      NOT NULL DEFAULT 0,
    matched_count           INTEGER      NOT NULL DEFAULT 0,
    mismatch_count          INTEGER      NOT NULL DEFAULT 0,
    missing_internal_count  INTEGER      NOT NULL DEFAULT 0,
    missing_provider_count  INTEGER      NOT NULL DEFAULT 0,
    error_message           TEXT,
    created_by              UUID,
    created_at              TIMESTAMP    NOT NULL DEFAULT now(),
    completed_at            TIMESTAMP
);

CREATE INDEX idx_recon_imports_provider ON reconciliation_imports (provider_code, created_at DESC);
