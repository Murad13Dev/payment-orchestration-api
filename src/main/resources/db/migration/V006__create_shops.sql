CREATE TABLE shops
(
    id          UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    merchant_id UUID         NOT NULL REFERENCES merchants (id),
    name        VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    url         VARCHAR(500),
    signing_key VARCHAR(255) NOT NULL,
    status      VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_shops_merchant_id ON shops (merchant_id);
CREATE INDEX idx_shops_status      ON shops (status);
