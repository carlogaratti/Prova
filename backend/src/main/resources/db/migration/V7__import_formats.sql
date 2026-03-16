CREATE TABLE import_formats (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id     UUID         NOT NULL REFERENCES tenants(id),
    entity_type   VARCHAR(50)  NOT NULL,
    format_name   VARCHAR(100) NOT NULL,
    separator     VARCHAR(5)   NOT NULL DEFAULT ',',
    active        BOOLEAN      NOT NULL DEFAULT true,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_import_formats UNIQUE (tenant_id, entity_type)
);

CREATE TABLE import_field_mappings (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    format_id     UUID         NOT NULL REFERENCES import_formats(id) ON DELETE CASCADE,
    source_column VARCHAR(100) NOT NULL,
    target_field  VARCHAR(100) NOT NULL,
    CONSTRAINT uk_field_mappings UNIQUE (format_id, source_column)
);

-- Seed: CAPLAB custom item format (separator ':')
INSERT INTO import_formats (id, tenant_id, entity_type, format_name, separator)
SELECT gen_random_uuid(), t.id, 'ITEM', 'CAPLAB_ITEMS_CUSTOM', ':'
FROM tenants t WHERE t.code = 'CAPLAB';

-- Field mappings: codice→sku, short→name, long→description, categories→categories (peso is ignored)
INSERT INTO import_field_mappings (id, format_id, source_column, target_field)
SELECT gen_random_uuid(), f.id, v.src, v.tgt
FROM import_formats f
CROSS JOIN (VALUES
    ('codice',     'sku'),
    ('short',      'name'),
    ('long',       'description'),
    ('categories', 'categories')
) AS v(src, tgt)
WHERE f.entity_type = 'ITEM'
  AND f.tenant_id = (SELECT id FROM tenants WHERE code = 'CAPLAB');
