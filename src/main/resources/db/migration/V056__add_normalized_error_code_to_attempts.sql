ALTER TABLE payment_attempts
    ADD COLUMN IF NOT EXISTS normalized_error_code VARCHAR(50);
