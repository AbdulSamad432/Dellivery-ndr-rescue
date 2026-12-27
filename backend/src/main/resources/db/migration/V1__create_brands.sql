
-- V1: Create brands and brand configurations

CREATE TABLE brands (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(150) NOT NULL,

    code VARCHAR(60) NOT NULL UNIQUE,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_brands_code_not_blank
        CHECK (length(trim(code)) > 0),

    CONSTRAINT chk_brands_name_not_blank
        CHECK (length(trim(name)) > 0)
);


CREATE TABLE brand_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    brand_id UUID NOT NULL,

    config_version INTEGER NOT NULL,

    tone VARCHAR(30) NOT NULL DEFAULT 'friendly',

    allowed_languages JSONB NOT NULL DEFAULT '[]'::jsonb,

    allowed_actions JSONB NOT NULL DEFAULT '[]'::jsonb,

    reminder_enabled BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_brand_configs_brand
        FOREIGN KEY (brand_id)
        REFERENCES brands(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_brand_config_version
        UNIQUE (brand_id, config_version),

    CONSTRAINT uq_brand_configs_brand_id
        UNIQUE (brand_id, id),

    CONSTRAINT chk_brand_config_version
        CHECK (config_version > 0),

    CONSTRAINT chk_brand_config_languages_array
        CHECK (jsonb_typeof(allowed_languages) = 'array'),

    CONSTRAINT chk_brand_config_actions_array
        CHECK (jsonb_typeof(allowed_actions) = 'array')
);


CREATE INDEX idx_brand_configs_brand
    ON brand_configs(brand_id);
