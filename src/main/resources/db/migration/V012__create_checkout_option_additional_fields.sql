CREATE TABLE checkout_option_additional_fields
(
    id                 UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    checkout_option_id UUID         NOT NULL REFERENCES checkout_options (id) ON DELETE CASCADE,
    field_name         VARCHAR(100) NOT NULL,
    field_type         VARCHAR(50)  NOT NULL,
    label              VARCHAR(255) NOT NULL,
    placeholder        VARCHAR(255),
    is_required        BOOLEAN      NOT NULL DEFAULT FALSE,
    sort_order         INT          NOT NULL DEFAULT 0,
    validation_regex   VARCHAR(500),
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_co_additional_fields_option_id ON checkout_option_additional_fields (checkout_option_id);
