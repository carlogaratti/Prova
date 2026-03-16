-- Replace full unique constraint with a partial index that ignores soft-deleted rows.
-- This allows re-registering an email after a user is soft-deleted.

ALTER TABLE users DROP CONSTRAINT uk_users_tenant_email;

CREATE UNIQUE INDEX uk_users_tenant_email
    ON users (tenant_id, LOWER(email))
    WHERE deleted_at IS NULL;
