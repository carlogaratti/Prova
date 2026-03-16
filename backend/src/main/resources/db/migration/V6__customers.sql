CREATE TABLE customers (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID         NOT NULL REFERENCES tenants(id),
    code          VARCHAR(100) NOT NULL,
    name          VARCHAR(255) NOT NULL,
    address       TEXT,
    contacts      JSONB,
    customer_type VARCHAR(20)  NOT NULL DEFAULT 'b2b'
                               CONSTRAINT customers_type_check CHECK (customer_type IN ('b2b','b2c','internal')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at    TIMESTAMPTZ,
    CONSTRAINT uk_customers_tenant_code UNIQUE (tenant_id, code)
);
