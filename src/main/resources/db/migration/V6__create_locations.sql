CREATE TABLE public.locations (

    id BIGSERIAL PRIMARY KEY,

    seller_id BIGINT NOT NULL,

    zone_id BIGINT NOT NULL,

    name VARCHAR(100) NOT NULL,

    address VARCHAR(255) NOT NULL,

    reference TEXT,

    coordinates extensions.GEOGRAPHY(Point, 4326) NOT NULL,

    is_default BOOLEAN NOT NULL DEFAULT FALSE,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_locations_seller
        FOREIGN KEY (seller_id)
        REFERENCES public.sellers(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_locations_zone
        FOREIGN KEY (zone_id)
        REFERENCES public.zones(id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_locations_id_seller
        UNIQUE (id, seller_id),

    CONSTRAINT chk_locations_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT chk_locations_name
        CHECK (CHAR_LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_locations_address
        CHECK (CHAR_LENGTH(TRIM(address)) > 0),

    CONSTRAINT chk_locations_default_status
        CHECK (NOT is_default OR status = 'ACTIVE')
);

CREATE INDEX idx_locations_seller
    ON public.locations(seller_id);

CREATE INDEX idx_locations_zone
    ON public.locations(zone_id);

CREATE INDEX idx_locations_coordinates
    ON public.locations
    USING GIST (coordinates);

CREATE UNIQUE INDEX uq_locations_default_seller
    ON public.locations(seller_id)
    WHERE is_default = TRUE;

ALTER TABLE public.locations
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.locations
    FROM anon, authenticated;