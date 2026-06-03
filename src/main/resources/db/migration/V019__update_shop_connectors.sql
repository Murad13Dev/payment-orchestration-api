ALTER TABLE shop_connectors
    ADD COLUMN payment_method         VARCHAR(50),
    ADD COLUMN terminal_currency      VARCHAR(3),
    ADD COLUMN dp_min_commission      NUMERIC(10,4) DEFAULT 0,
    ADD COLUMN dp_commission_percent  NUMERIC(5,4)  DEFAULT 0,
    ADD COLUMN wd_min_commission      NUMERIC(10,4) DEFAULT 0,
    ADD COLUMN wd_commission_percent  NUMERIC(5,4)  DEFAULT 0;

COMMENT ON COLUMN shop_connectors.payment_method        IS 'CARD | BANK_TRANSFER | WALLET | BNPL | CRYPTO';
COMMENT ON COLUMN shop_connectors.terminal_currency     IS 'ISO 4217 currency this connector operates in';
COMMENT ON COLUMN shop_connectors.dp_min_commission     IS 'Deposit minimum fixed commission amount';
COMMENT ON COLUMN shop_connectors.dp_commission_percent IS 'Deposit commission percentage (e.g. 0.025 = 2.5%)';
COMMENT ON COLUMN shop_connectors.wd_min_commission     IS 'Withdrawal minimum fixed commission amount';
COMMENT ON COLUMN shop_connectors.wd_commission_percent IS 'Withdrawal commission percentage';
