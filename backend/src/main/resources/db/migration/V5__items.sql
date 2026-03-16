CREATE TABLE items (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id   UUID         NOT NULL REFERENCES tenants(id),
    sku         VARCHAR(100) NOT NULL,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    categories  JSONB,
    status      VARCHAR(20)  NOT NULL DEFAULT 'active'
                             CONSTRAINT items_status_check CHECK (status IN ('active','discontinued','blocked','pending')),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at  TIMESTAMPTZ,
    CONSTRAINT uk_items_tenant_sku UNIQUE (tenant_id, sku)
);
