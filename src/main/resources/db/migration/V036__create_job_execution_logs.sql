CREATE TABLE job_execution_logs (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    job_name         VARCHAR(100) NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'RUNNING',
    items_processed  INTEGER      NOT NULL DEFAULT 0,
    error_message    TEXT,
    started_at       TIMESTAMP    NOT NULL DEFAULT now(),
    ended_at         TIMESTAMP
);

CREATE INDEX idx_job_logs_name_started ON job_execution_logs (job_name, started_at DESC);
