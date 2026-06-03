CREATE TABLE checkout_options
(
    id             UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    shop_id        UUID         NOT NULL REFERENCES shops (id),
    name           VARCHAR(255) NOT NULL,
    payment_method VARCHAR(50)  NOT NULL,
    icon_url       VARCHAR(500),
    description    VARCHAR(500),
    sort_order     INT          NOT NULL DEFAULT 0,
    status         VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_checkout_options_shop_id ON checkout_options (shop_id);
CREATE INDEX idx_checkout_options_status  ON checkout_options (status);
