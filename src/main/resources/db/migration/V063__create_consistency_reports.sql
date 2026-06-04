-- Financial consistency check results.
-- Reports are created by FinancialConsistencyJob (daily) and accessible via admin panel.
CREATE TABLE consistency_reports (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    run_at         TIMESTAMP   NOT NULL,
    duration_ms    BIGINT,
    status         VARCHAR(20) NOT NULL DEFAULT 'CLEAN',   -- CLEAN | ISSUES_FOUND
    total_issues   INTEGER     NOT NULL DEFAULT 0,
    critical_count INTEGER     NOT NULL DEFAULT 0,
    warning_count  INTEGER     NOT NULL DEFAULT 0,
    info_count     INTEGER     NOT NULL DEFAULT 0,
    created_at     TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE TABLE consistency_issues (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id    UUID        NOT NULL REFERENCES consistency_reports(id) ON DELETE CASCADE,
    issue_type   VARCHAR(60) NOT NULL,   -- ConsistencyIssueType enum
    severity     VARCHAR(15) NOT NULL,   -- CRITICAL | WARNING | INFO
    entity_id    VARCHAR(36),
    entity_type  VARCHAR(30),
    description  TEXT        NOT NULL,
    created_at   TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX idx_consistency_reports_run_at ON consistency_reports (run_at DESC);
CREATE INDEX idx_consistency_issues_report  ON consistency_issues (report_id, severity);
