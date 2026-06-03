ALTER TABLE providers
    ADD COLUMN provider_brand VARCHAR(255);

COMMENT ON COLUMN providers.provider_brand IS 'PSP brand name, e.g. Stripe, Adyen, PayPal';
