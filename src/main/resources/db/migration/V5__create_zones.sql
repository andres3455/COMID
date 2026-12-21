CREATE EXTENSION IF NOT EXISTS postgis
WITH SCHEMA extensions;

CREATE TABLE public.zones (

    id BIGSERIAL PRIMARY KEY,

    name VARCHAR(150) NOT NULL,

    department VARCHAR(150) NOT NULL,

    country_code VARCHAR(2) NOT NULL DEFAULT 'CO',

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_zones_location
        UNIQUE (name, department, country_code),

    CONSTRAINT chk_zones_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT chk_zones_country_code
        CHECK (country_code ~ '^[A-Z]{2}$'),

    CONSTRAINT chk_zones_name
        CHECK (CHAR_LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_zones_department
        CHECK (CHAR_LENGTH(TRIM(department)) > 0)
);

CREATE INDEX idx_zones_status
    ON public.zones(status);

ALTER TABLE public.zones
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.zones
    FROM anon, authenticated;