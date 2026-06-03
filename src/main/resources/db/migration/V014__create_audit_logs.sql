CREATE TABLE audit_logs
(
    id          BIGSERIAL PRIMARY KEY,
    actor_id    UUID         NOT NULL,
    actor_email VARCHAR(255) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id   VARCHAR(36)  NOT NULL,
    action      VARCHAR(100) NOT NULL,
    description TEXT,
    changes     TEXT,
    ip_address  VARCHAR(45),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_actor_id    ON audit_logs (actor_id);
CREATE INDEX idx_audit_logs_entity      ON audit_logs (entity_type, entity_id);
CREATE INDEX idx_audit_logs_action      ON audit_logs (action);
CREATE INDEX idx_audit_logs_created_at  ON audit_logs (created_at DESC);

COMMENT ON TABLE  audit_logs            IS 'Append-only immutable audit trail — no UPDATE or DELETE';
COMMENT ON COLUMN audit_logs.changes    IS 'JSON snapshot of what changed, nullable';
COMMENT ON COLUMN audit_logs.actor_email IS 'Denormalized — preserved even if admin user is removed';
