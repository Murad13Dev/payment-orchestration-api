-- Incident tracking table.
-- Incidents are higher-level than notifications — they track active operational problems.
-- Each incident references a runbook by ID (see RunbookRegistry in application code).
CREATE TABLE incidents (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_type      VARCHAR(40)  NOT NULL,    -- IncidentType enum
    severity           VARCHAR(10)  NOT NULL,    -- SEV1 | SEV2 | SEV3 | SEV4
    title              VARCHAR(255) NOT NULL,
    description        TEXT,
    status             VARCHAR(20)  NOT NULL DEFAULT 'OPEN',  -- OPEN | ACKNOWLEDGED | RESOLVED
    runbook_id         VARCHAR(80),              -- RunbookRegistry key
    timeline           TEXT,                    -- append-only JSON log
    created_by_admin_id UUID,
    created_by_email   VARCHAR(255),
    acknowledged_at    TIMESTAMP,
    acknowledged_by    VARCHAR(255),
    resolved_at        TIMESTAMP,
    resolved_by        VARCHAR(255),
    resolution_notes   TEXT,
    created_at         TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at         TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_incidents_status_severity ON incidents (status, severity, created_at DESC);
CREATE INDEX idx_incidents_type            ON incidents (incident_type, created_at DESC);
