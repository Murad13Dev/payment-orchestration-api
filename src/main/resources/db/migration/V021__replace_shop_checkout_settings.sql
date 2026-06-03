-- Drop old columns
ALTER TABLE shop_checkout_settings
    DROP COLUMN IF EXISTS allowed_payment_methods,
    DROP COLUMN IF EXISTS default_language,
    DROP COLUMN IF EXISTS success_url,
    DROP COLUMN IF EXISTS cancel_url,
    DROP COLUMN IF EXISTS webhook_url,
    DROP COLUMN IF EXISTS logo_url,
    DROP COLUMN IF EXISTS theme_color;

-- Add new checkout behavior settings with defaults from document
ALTER TABLE shop_checkout_settings
    ADD COLUMN exit_iframe                        BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN back_to_shop_button                BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN cancel_button                      BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN show_logo                          BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN show_shop_info                     BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN show_decline_reason                BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN show_creation_date                 BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN skip_checkout_page                 BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN customer_cards                     BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN customer_profile                   BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN use_jwt                            BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN pre_fill_checkout_fields           BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN checkout_timeout_minutes           INT     NOT NULL DEFAULT 30,
    ADD COLUMN in_progress_timeout_sec            INT     NOT NULL DEFAULT 300,
    ADD COLUMN cascading_confirmation_timeout_sec INT     NOT NULL DEFAULT 30,
    ADD COLUMN result_page_redirect_timeout_sec   INT     NOT NULL DEFAULT 5,
    ADD COLUMN checkout_url                       VARCHAR(500),
    ADD COLUMN checkout_theme_code                VARCHAR(100) DEFAULT 'default';
