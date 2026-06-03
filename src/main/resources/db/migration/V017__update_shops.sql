ALTER TABLE shops
    ADD COLUMN display_name    VARCHAR(255),
    ADD COLUMN address_country VARCHAR(2),
    ADD COLUMN return_url      VARCHAR(500),
    ADD COLUMN webhook_url     VARCHAR(500);

-- Rename DISABLED → INACTIVE (document: ACTIVE | INACTIVE)
UPDATE shops SET status = 'INACTIVE' WHERE status = 'DISABLED';
