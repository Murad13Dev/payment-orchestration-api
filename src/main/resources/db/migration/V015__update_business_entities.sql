ALTER TABLE business_entities
    ADD COLUMN registration_flow   VARCHAR(50),
    ADD COLUMN registry_name       VARCHAR(255),
    ADD COLUMN registration_date   DATE,
    ADD COLUMN registered_address  TEXT,
    ADD COLUMN base_currency       VARCHAR(3) DEFAULT 'USD',
    ADD COLUMN business_email      VARCHAR(255);

-- Copy existing contact_email to business_email
UPDATE business_entities SET business_email = contact_email WHERE business_email IS NULL;

COMMENT ON COLUMN business_entities.registration_flow  IS 'INDIVIDUAL | CORPORATE | SOLE_PROPRIETOR | PARTNERSHIP';
COMMENT ON COLUMN business_entities.registry_name      IS 'Official registry/company name';
