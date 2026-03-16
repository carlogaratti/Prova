-- ============================================================
-- V2: Platform-level users (SUPER_ADMIN not tied to any tenant)
-- ============================================================

-- 1. Remove SUPER_ADMIN from site-level roles
ALTER TABLE user_site_roles DROP CONSTRAINT chk_user_site_role;
DELETE FROM user_site_roles WHERE role = 'SUPER_ADMIN';
ALTER TABLE user_site_roles ADD CONSTRAINT chk_user_site_role
    CHECK (role IN ('ADMIN','MANAGER','EDITOR','VIEWER'));

-- 2. Allow platform users (tenant_id = NULL)
ALTER TABLE users ALTER COLUMN tenant_id DROP NOT NULL;

-- 3. Add platform_role column (only platform users have this set)
ALTER TABLE users ADD COLUMN platform_role VARCHAR(50);
ALTER TABLE users ADD CONSTRAINT chk_users_platform_role
    CHECK (platform_role IN ('SUPER_ADMIN'));

-- 4. Unique email among platform users
CREATE UNIQUE INDEX uk_users_platform_email ON users (LOWER(email)) WHERE tenant_id IS NULL;

-- 5. Insert platform admin  (password: 'admin')
INSERT INTO users (id, tenant_id, email, password_hash, full_name,
                   active, email_verified, platform_role, created_at, updated_at)
VALUES (
    gen_random_uuid(),
    NULL,
    'admin',
    crypt('admin', gen_salt('bf', 12)),
    'Platform Admin',
    true,
    true,
    'SUPER_ADMIN',
    NOW(),
    NOW()
);
