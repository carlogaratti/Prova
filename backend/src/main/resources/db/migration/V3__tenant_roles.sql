-- ============================================================
-- V3: ADMIN_TENANT role — tenant-scoped administrator
-- ============================================================

-- 1. Add tenant_role column to users
ALTER TABLE users ADD COLUMN tenant_role VARCHAR(50);
ALTER TABLE users ADD CONSTRAINT chk_users_tenant_role
    CHECK (tenant_role IN ('ADMIN_TENANT'));

-- 2. Remove ADMIN from site-level roles (superseded by ADMIN_TENANT)
ALTER TABLE user_site_roles DROP CONSTRAINT chk_user_site_role;
DELETE FROM user_site_roles WHERE role = 'ADMIN';
ALTER TABLE user_site_roles ADD CONSTRAINT chk_user_site_role
    CHECK (role IN ('MANAGER','EDITOR','VIEWER'));
