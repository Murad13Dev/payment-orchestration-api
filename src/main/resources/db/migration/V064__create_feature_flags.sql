-- Runtime feature flag overrides.
-- Default values are defined in application.yml (app.features.*).
-- Rows here override the config default and take effect immediately without redeployment.
-- Managed via admin panel (/admin/release/features) by SUPER_ADMIN.
CREATE TABLE feature_flags (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    flag_name   VARCHAR(100) NOT NULL UNIQUE,
    enabled     BOOLEAN      NOT NULL,
    description TEXT,
    changed_by  VARCHAR(255),
    created_at  TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT now()
);

COMMENT ON TABLE feature_flags IS 'Runtime overrides for feature toggles — takes precedence over application.yml defaults';
