ALTER TABLE business_entities
    ADD COLUMN entity_type VARCHAR(20);

-- Backfill entity_type from child table relations
UPDATE business_entities be
SET entity_type = 'MERCHANT'
WHERE EXISTS (SELECT 1 FROM merchants m WHERE m.business_entity_id = be.id);

UPDATE business_entities be
SET entity_type = 'PROVIDER'
WHERE EXISTS (SELECT 1 FROM providers p WHERE p.business_entity_id = be.id);

-- Set safe default for any orphaned rows, then enforce NOT NULL
UPDATE business_entities SET entity_type = 'MERCHANT' WHERE entity_type IS NULL;

ALTER TABLE business_entities
    ALTER COLUMN entity_type SET NOT NULL;

CREATE INDEX idx_business_entities_type ON business_entities (entity_type);
