-- Provider onboarding checklist.
-- One row per (provider_id, checklist_item). Items are auto-created when a provider is added.
-- All REQUIRED items must be PASSED before the provider can go live.
CREATE TABLE provider_checklists (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id      UUID         NOT NULL REFERENCES providers(id) ON DELETE CASCADE,
    checklist_item   VARCHAR(60)  NOT NULL,  -- ProviderChecklistItem enum
    status           VARCHAR(15)  NOT NULL DEFAULT 'NOT_CHECKED', -- NOT_CHECKED | PASSED | FAILED | NA
    notes            TEXT,
    checked_at       TIMESTAMP,
    checked_by       VARCHAR(255),
    created_at       TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT now(),

    CONSTRAINT uq_provider_checklist_item UNIQUE (provider_id, checklist_item)
);

CREATE INDEX idx_provider_checklists_provider ON provider_checklists (provider_id, status);
