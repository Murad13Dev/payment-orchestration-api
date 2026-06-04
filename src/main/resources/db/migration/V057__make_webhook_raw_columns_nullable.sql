-- Provider webhook raw payload columns — make nullable so archive job can clear them
-- while preserving the event record for audit purposes
ALTER TABLE provider_webhook_events
    ALTER COLUMN raw_body    DROP NOT NULL,
    ALTER COLUMN raw_headers DROP NOT NULL;
