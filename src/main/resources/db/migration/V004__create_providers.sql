CREATE TABLE providers
(
    id                 UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    business_entity_id UUID         NOT NULL REFERENCES business_entities (id),
    provider_type      VARCHAR(50)  NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_providers_business_entity UNIQUE (business_entity_id)
);

CREATE INDEX idx_providers_business_entity_id ON providers (business_entity_id);
CREATE INDEX idx_providers_type               ON providers (provider_type);
