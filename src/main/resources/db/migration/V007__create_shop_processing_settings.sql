CREATE TABLE shop_processing_settings
(
    id               UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    shop_id          UUID           NOT NULL REFERENCES shops (id),
    default_currency VARCHAR(3)     NOT NULL DEFAULT 'USD',
    min_amount       NUMERIC(19, 4),
    max_amount       NUMERIC(19, 4),
    capture_mode     VARCHAR(50)    NOT NULL DEFAULT 'AUTO',
    three_ds_enabled BOOLEAN        NOT NULL DEFAULT FALSE,
    retry_enabled    BOOLEAN        NOT NULL DEFAULT TRUE,
    retry_attempts   INT            NOT NULL DEFAULT 3,
    descriptor       VARCHAR(255),
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_processing_settings_shop UNIQUE (shop_id)
);
