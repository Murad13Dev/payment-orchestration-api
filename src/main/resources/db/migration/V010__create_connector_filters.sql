CREATE TABLE connector_filters
(
    id           UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    connector_id UUID         NOT NULL REFERENCES shop_connectors (id) ON DELETE CASCADE,
    filter_type  VARCHAR(50)  NOT NULL,
    filter_value VARCHAR(255) NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_connector_filters_connector_id ON connector_filters (connector_id);
