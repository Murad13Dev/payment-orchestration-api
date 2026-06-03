CREATE TABLE notifications (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    type            VARCHAR(50)  NOT NULL,
    severity        VARCHAR(20)  NOT NULL DEFAULT 'INFO',
    title           VARCHAR(255) NOT NULL,
    body            TEXT,
    is_read         BOOLEAN      NOT NULL DEFAULT false,
    reference_id    UUID,
    reference_type  VARCHAR(50),
    created_at      TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_unread  ON notifications (is_read, created_at DESC)
    WHERE is_read = false;
CREATE INDEX idx_notifications_type    ON notifications (type, created_at DESC);
