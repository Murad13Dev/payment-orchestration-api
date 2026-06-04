-- Tracks backup operations for monitoring and audit.
-- Records are inserted by external backup scripts (pg_dump cron, cloud backup agents, etc.).
-- The application reads this table via BackupHealthIndicator and BackupController.
-- This table itself must be included in every backup.
CREATE TABLE backup_history (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    backup_type      VARCHAR(30)  NOT NULL,     -- DB_FULL | DB_WAL | FILE_STORAGE
    status           VARCHAR(20)  NOT NULL,     -- SUCCESS | FAILED | IN_PROGRESS
    size_bytes       BIGINT,                    -- backup file size, null if unknown
    storage_location VARCHAR(500),             -- encrypted/obfuscated path hint (no real credentials)
    checksum         VARCHAR(128),              -- SHA-256 or similar integrity hash
    notes            TEXT,
    started_at       TIMESTAMP    NOT NULL,
    completed_at     TIMESTAMP,
    created_at       TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_backup_history_type_status  ON backup_history (backup_type, status, created_at DESC);
CREATE INDEX idx_backup_history_created      ON backup_history (created_at DESC);

COMMENT ON TABLE  backup_history IS 'Append-only backup audit trail — populated by external scripts, read by application health checks';
COMMENT ON COLUMN backup_history.storage_location IS 'Obfuscated storage hint only — never store real paths or credentials here';
