CREATE TABLE stored_files (
    id                UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    file_name         VARCHAR(500)  NOT NULL,
    stored_name       VARCHAR(500)  NOT NULL,
    content_type      VARCHAR(200),
    file_size         BIGINT        NOT NULL,
    storage_path      VARCHAR(1000) NOT NULL,
    storage_provider  VARCHAR(20)   NOT NULL DEFAULT 'LOCAL',
    checksum          VARCHAR(64)   NOT NULL,
    reference_id      UUID,
    reference_type    VARCHAR(50),
    uploaded_by       UUID,
    created_at        TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_stored_files_reference ON stored_files (reference_id, reference_type);
