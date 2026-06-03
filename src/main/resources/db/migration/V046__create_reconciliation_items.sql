CREATE TABLE reconciliation_items (
    id                  UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    import_id           UUID         NOT NULL REFERENCES reconciliation_imports(id),
    provider_ref        VARCHAR(255),
    provider_amount     BIGINT,
    provider_currency   VARCHAR(3),
    provider_status     VARCHAR(100),
    internal_payment_id UUID,
    internal_amount     BIGINT,
    internal_status     VARCHAR(30),
    match_status        VARCHAR(30)  NOT NULL,
    review_status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    notes               VARCHAR(1000),
    created_at          TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_recon_items_import       ON reconciliation_items (import_id);
CREATE INDEX idx_recon_items_match_status ON reconciliation_items (import_id, match_status);
