-- Drop old routing/processing config columns
ALTER TABLE shop_processing_settings
    DROP COLUMN IF EXISTS default_currency,
    DROP COLUMN IF EXISTS min_amount,
    DROP COLUMN IF EXISTS max_amount,
    DROP COLUMN IF EXISTS capture_mode,
    DROP COLUMN IF EXISTS three_ds_enabled,
    DROP COLUMN IF EXISTS retry_enabled,
    DROP COLUMN IF EXISTS retry_attempts,
    DROP COLUMN IF EXISTS descriptor;

-- Add new API behavior settings
ALTER TABLE shop_processing_settings
    ADD COLUMN accept_card_data         BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN terminal_via_api         BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN terminal_amount_via_api  BOOLEAN NOT NULL DEFAULT FALSE;

COMMENT ON COLUMN shop_processing_settings.accept_card_data        IS 'Accept raw card data through API';
COMMENT ON COLUMN shop_processing_settings.terminal_via_api        IS 'Merchant can specify terminal via API request';
COMMENT ON COLUMN shop_processing_settings.terminal_amount_via_api IS 'Amount can be determined via terminal/API logic';
