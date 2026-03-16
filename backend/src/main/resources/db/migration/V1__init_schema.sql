-- ============================================================
-- TetrIAx — Single-schema, row-level multitenant migration
-- ============================================================

-- ---- Tenants ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tenants (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    code         VARCHAR(63) NOT NULL,
    name         VARCHAR(255) NOT NULL,
    legal_name   VARCHAR(255),
    country_code VARCHAR(2),
    locale       VARCHAR(10)  NOT NULL DEFAULT 'en',
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at   TIMESTAMPTZ,

    CONSTRAINT uk_tenants_code UNIQUE (code)
);

CREATE INDEX IF NOT EXISTS idx_tenants_code ON tenants (code);
CREATE INDEX IF NOT EXISTS idx_tenants_deleted ON tenants (deleted_at) WHERE deleted_at IS NULL;

-- ---- Sites ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sites (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID         NOT NULL REFERENCES tenants(id),
    code          VARCHAR(63)  NOT NULL,
    name          VARCHAR(255) NOT NULL,
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city          VARCHAR(100),
    postal_code   VARCHAR(20),
    country_code  VARCHAR(2),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at    TIMESTAMPTZ,

    CONSTRAINT uk_sites_tenant_code UNIQUE (tenant_id, code)
);

CREATE INDEX IF NOT EXISTS idx_sites_tenant_id ON sites (tenant_id);
CREATE INDEX IF NOT EXISTS idx_sites_deleted   ON sites (deleted_at) WHERE deleted_at IS NULL;

-- ---- Users ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id             UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id      UUID         NOT NULL REFERENCES tenants(id),
    email          VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    full_name      VARCHAR(255),
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN      NOT NULL DEFAULT FALSE,
    last_login_at  TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at     TIMESTAMPTZ,

    CONSTRAINT uk_users_tenant_email UNIQUE (tenant_id, email)
);

CREATE INDEX IF NOT EXISTS idx_users_tenant_id ON users (tenant_id);
CREATE INDEX IF NOT EXISTS idx_users_email     ON users (tenant_id, LOWER(email));
CREATE INDEX IF NOT EXISTS idx_users_deleted   ON users (deleted_at) WHERE deleted_at IS NULL;

-- ---- User-Site Roles --------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_site_roles (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL REFERENCES users(id)  ON DELETE CASCADE,
    site_id    UUID        NOT NULL REFERENCES sites(id)  ON DELETE CASCADE,
    role       VARCHAR(50) NOT NULL,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uk_user_site_role UNIQUE (user_id, site_id, role),
    CONSTRAINT chk_user_site_role CHECK (role IN ('SUPER_ADMIN','ADMIN','MANAGER','EDITOR','VIEWER'))
);

CREATE INDEX IF NOT EXISTS idx_usr_user_id ON user_site_roles (user_id);
CREATE INDEX IF NOT EXISTS idx_usr_site_id ON user_site_roles (site_id);

-- ---- Auto updated_at trigger ------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN NEW.updated_at = NOW(); RETURN NEW; END;
$$;

DO $$ DECLARE t TEXT;
BEGIN
  FOREACH t IN ARRAY ARRAY['tenants','sites','users'] LOOP
    EXECUTE format('
      DROP TRIGGER IF EXISTS trg_%1$s_updated_at ON %1$s;
      CREATE TRIGGER trg_%1$s_updated_at
        BEFORE UPDATE ON %1$s
        FOR EACH ROW EXECUTE FUNCTION set_updated_at();
    ', t);
  END LOOP;
END; $$;
