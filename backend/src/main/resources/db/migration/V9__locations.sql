CREATE TABLE location_sides (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id  UUID        NOT NULL REFERENCES tenants(id),
    value      VARCHAR(20) NOT NULL,
    active     BOOLEAN     NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_location_sides UNIQUE (tenant_id, value)
);

CREATE TABLE locations (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    site_id      UUID        NOT NULL REFERENCES sites(id),
    tenant_id    UUID        NOT NULL REFERENCES tenants(id),
    side         VARCHAR(20) NOT NULL,
    lane         INT         NOT NULL CHECK (lane > 0),
    col          INT         NOT NULL CHECK (col > 0),
    check_digit  CHAR(1),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at   TIMESTAMPTZ,
    CONSTRAINT uk_location UNIQUE (site_id, side, lane, col)
);

-- Seed default sides for all existing tenants
INSERT INTO location_sides (tenant_id, value)
SELECT id, 'dx' FROM tenants WHERE deleted_at IS NULL;

INSERT INTO location_sides (tenant_id, value)
SELECT id, 'sx' FROM tenants WHERE deleted_at IS NULL;
