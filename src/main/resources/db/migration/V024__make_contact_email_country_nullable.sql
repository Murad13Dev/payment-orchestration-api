-- contact_email and country are now optional — businessEmail is the primary email
-- country may not be known at creation time
ALTER TABLE business_entities
    ALTER COLUMN contact_email DROP NOT NULL,
    ALTER COLUMN country       DROP NOT NULL;
