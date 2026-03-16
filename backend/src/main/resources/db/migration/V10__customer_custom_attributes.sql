CREATE TABLE customer_custom_attributes (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id     UUID         NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    tenant_id       UUID         NOT NULL REFERENCES tenants(id),
    attribute_key   VARCHAR(100) NOT NULL,
    attribute_value TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_customer_custom_attr UNIQUE (customer_id, attribute_key)
);
