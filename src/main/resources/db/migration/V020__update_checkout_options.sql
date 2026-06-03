ALTER TABLE checkout_options
    ADD COLUMN payment_type        VARCHAR(50),
    ADD COLUMN currency            VARCHAR(3),
    ADD COLUMN min_amount          NUMERIC(19,4),
    ADD COLUMN max_amount          NUMERIC(19,4),
    ADD COLUMN predefined_amount1 NUMERIC(19,4),
    ADD COLUMN predefined_amount2 NUMERIC(19,4),
    ADD COLUMN predefined_amount3 NUMERIC(19,4),
    ADD COLUMN default_amount      NUMERIC(19,4),
    ADD COLUMN customer_country    VARCHAR(2),
    ADD COLUMN routing_group       VARCHAR(100),
    ADD COLUMN footer_text         VARCHAR(500),
    ADD COLUMN exit_iframe         BOOLEAN DEFAULT FALSE,
    ADD COLUMN custom_name         VARCHAR(255),
    ADD COLUMN connector_id        UUID REFERENCES shop_connectors(id);

-- Rename ACTIVE → ENABLED (document: ENABLED | DISABLED)
UPDATE checkout_options SET status = 'ENABLED' WHERE status = 'ACTIVE';

-- Simplify additional_fields: truncate generic data, use predefined enum approach
TRUNCATE TABLE checkout_option_additional_fields CASCADE;

ALTER TABLE checkout_option_additional_fields
    DROP COLUMN IF EXISTS field_name,
    DROP COLUMN IF EXISTS label,
    DROP COLUMN IF EXISTS placeholder,
    DROP COLUMN IF EXISTS validation_regex;

COMMENT ON COLUMN checkout_options.payment_type IS 'DEPOSIT | WITHDRAWAL | REFUND';
COMMENT ON COLUMN checkout_options.connector_id IS 'Optional: link to specific connector for routing';
