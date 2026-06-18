-- Per-admin customizable dashboard layout (Phase 1).
-- A single row per admin user holds the full layout as JSON (widgets, positions, sizes, settings).
-- The widget catalog and predefined templates live in the frontend (single source of truth,
-- since each widget maps to a Vue component); only the user's chosen arrangement is persisted here.
-- If a user has no row, the frontend applies the system default layout.
CREATE TABLE dashboard_layouts (
    id            UUID      PRIMARY KEY DEFAULT gen_random_uuid(),
    admin_user_id UUID      NOT NULL UNIQUE REFERENCES admin_users(id) ON DELETE CASCADE,
    layout_json   TEXT      NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT now(),
    updated_at    TIMESTAMP NOT NULL DEFAULT now()
);

COMMENT ON TABLE dashboard_layouts IS 'Per-admin saved dashboard layout (widgets, positions, sizes, per-widget settings) as JSON';
