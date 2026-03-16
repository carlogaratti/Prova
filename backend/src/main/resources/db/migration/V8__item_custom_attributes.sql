CREATE TABLE item_custom_attributes (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    item_id       UUID         NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    tenant_id     UUID         NOT NULL REFERENCES tenants(id),
    attribute_key VARCHAR(100) NOT NULL,
    attribute_value TEXT,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_item_custom_attr UNIQUE (item_id, attribute_key)
);

-- Add peso mapping for CAPLAB custom item format
INSERT INTO import_field_mappings (id, format_id, source_column, target_field)
SELECT gen_random_uuid(), f.id, 'peso', 'peso'
FROM import_formats f
JOIN tenants t ON t.id = f.tenant_id
WHERE t.code = 'CAPLAB' AND f.entity_type = 'ITEM';
