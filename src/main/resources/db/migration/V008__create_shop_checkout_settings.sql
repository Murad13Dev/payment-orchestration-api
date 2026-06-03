CREATE TABLE shop_checkout_settings
(
    id                       UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    shop_id                  UUID         NOT NULL REFERENCES shops (id),
    allowed_payment_methods  TEXT         NOT NULL DEFAULT '["CARD"]',
    default_language         VARCHAR(2)   NOT NULL DEFAULT 'en',
    success_url              VARCHAR(500),
    cancel_url               VARCHAR(500),
    webhook_url              VARCHAR(500),
    logo_url                 VARCHAR(500),
    theme_color              VARCHAR(7),
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_checkout_settings_shop UNIQUE (shop_id)
);
