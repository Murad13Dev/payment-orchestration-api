CREATE TABLE shop_connectors
(
    id              UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    shop_id         UUID         NOT NULL REFERENCES shops (id),
    psp_terminal_id UUID         NOT NULL REFERENCES psp_terminals (id),
    name            VARCHAR(255) NOT NULL,
    priority        INT          NOT NULL DEFAULT 1,
    weight          INT          NOT NULL DEFAULT 100,
    status          VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_shop_connectors_shop_id    ON shop_connectors (shop_id);
CREATE INDEX idx_shop_connectors_terminal_id ON shop_connectors (psp_terminal_id);
CREATE INDEX idx_shop_connectors_status     ON shop_connectors (status);

COMMENT ON COLUMN shop_connectors.priority IS 'Lower value = higher priority in routing';
COMMENT ON COLUMN shop_connectors.weight   IS 'Weight for load balancing among same-priority connectors';
