CREATE TABLE merchants
(
    id                 UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    business_entity_id UUID         NOT NULL REFERENCES business_entities (id),
    website_url        VARCHAR(500),
    mcc                VARCHAR(4),
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_merchants_business_entity UNIQUE (business_entity_id)
);

CREATE INDEX idx_merchants_business_entity_id ON merchants (business_entity_id);
