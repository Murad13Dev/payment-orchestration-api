CREATE TABLE payments (
    id                    UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    shop_id               UUID          NOT NULL REFERENCES shops(id),
    merchant_order_id     VARCHAR(255)  NOT NULL,
    amount                BIGINT        NOT NULL,           -- smallest currency unit (e.g. cents)
    currency              VARCHAR(3)    NOT NULL,
    status                VARCHAR(30)   NOT NULL DEFAULT 'CREATED',
    type                  VARCHAR(20)   NOT NULL DEFAULT 'DEPOSIT',
    payment_method        VARCHAR(30),
    description           VARCHAR(500),
    return_url            VARCHAR(1000),
    webhook_url           VARCHAR(1000),
    checkout_option_id    UUID          REFERENCES checkout_options(id),
    selected_connector_id UUID          REFERENCES shop_connectors(id),
    selected_terminal_id  UUID          REFERENCES psp_terminals(id),
    routing_group         VARCHAR(100),
    customer_email        TEXT,                            -- AES-256-GCM encrypted
    customer_phone        TEXT,                            -- AES-256-GCM encrypted
    customer_ip           VARCHAR(45),
    customer_country      VARCHAR(2),
    metadata              JSONB,
    created_at            TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at            TIMESTAMP     NOT NULL DEFAULT now(),

    CONSTRAINT uq_payment_merchant_order UNIQUE (shop_id, merchant_order_id)
);

CREATE INDEX idx_payments_shop     ON payments (shop_id);
CREATE INDEX idx_payments_status   ON payments (status);
CREATE INDEX idx_payments_created  ON payments (created_at DESC);
