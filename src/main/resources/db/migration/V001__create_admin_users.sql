CREATE TABLE admin_users
(
    id            UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    email         VARCHAR(255)    NOT NULL,
    password_hash VARCHAR(255)    NOT NULL,
    full_name     VARCHAR(255)    NOT NULL,
    role          VARCHAR(50)     NOT NULL DEFAULT 'ADMIN',
    status        VARCHAR(50)     NOT NULL DEFAULT 'ACTIVE',
    totp_secret   VARCHAR(255),
    totp_enabled  BOOLEAN         NOT NULL DEFAULT FALSE,
    last_login_at TIMESTAMP WITH TIME ZONE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_admin_users_email UNIQUE (email)
);

CREATE INDEX idx_admin_users_email ON admin_users (email);
