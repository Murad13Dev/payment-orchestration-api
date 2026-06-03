ALTER TABLE shop_api_keys
    ADD COLUMN public_key  VARCHAR(100),
    ADD COLUMN key_suffix  VARCHAR(10);

COMMENT ON COLUMN shop_api_keys.public_key  IS 'pk_ prefixed key — always visible in UI';
COMMENT ON COLUMN shop_api_keys.key_suffix  IS 'Last 4 characters of secret key for masked display';
