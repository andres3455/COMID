CREATE TABLE public.food_listings (

    id BIGSERIAL PRIMARY KEY,

    seller_id BIGINT NOT NULL,

    category_id BIGINT NOT NULL,

    location_id BIGINT NOT NULL,

    name VARCHAR(150) NOT NULL,

    description TEXT NOT NULL,

    price NUMERIC(12,2) NOT NULL,

    currency VARCHAR(3) NOT NULL DEFAULT 'COP',

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    published_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    deleted_at TIMESTAMPTZ,

    CONSTRAINT fk_food_listings_seller
        FOREIGN KEY (seller_id)
        REFERENCES public.sellers(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_food_listings_category
        FOREIGN KEY (category_id)
        REFERENCES public.categories(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_food_listings_location_seller
        FOREIGN KEY (location_id, seller_id)
        REFERENCES public.locations(id, seller_id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_food_listings_price
        CHECK (price > 0),

    CONSTRAINT chk_food_listings_currency
        CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_food_listings_name
        CHECK (CHAR_LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_food_listings_description
        CHECK (
            CHAR_LENGTH(TRIM(description))
            BETWEEN 1 AND 5000
        ),

    CONSTRAINT chk_food_listings_status
        CHECK (
            status IN (
                'DRAFT',
                'ACTIVE',
                'INACTIVE',
                'DELETED'
            )
        ),

    CONSTRAINT chk_food_listings_deleted
        CHECK (
            (status = 'DELETED' AND deleted_at IS NOT NULL)
            OR
            (status <> 'DELETED' AND deleted_at IS NULL)
        ),

    CONSTRAINT chk_food_listings_published
        CHECK (
            status <> 'ACTIVE'
            OR published_at IS NOT NULL
        )
);

CREATE INDEX idx_food_listings_seller
    ON public.food_listings(seller_id);

CREATE INDEX idx_food_listings_category
    ON public.food_listings(category_id);

CREATE INDEX idx_food_listings_location
    ON public.food_listings(location_id);

CREATE INDEX idx_food_listings_seller_status
    ON public.food_listings(seller_id, status);

CREATE INDEX idx_food_listings_active_published
    ON public.food_listings(published_at DESC, id DESC)
    WHERE status = 'ACTIVE';

CREATE INDEX idx_food_listings_active_category
    ON public.food_listings(category_id, published_at DESC)
    WHERE status = 'ACTIVE';

CREATE INDEX idx_food_listings_active_price
    ON public.food_listings(price)
    WHERE status = 'ACTIVE';

ALTER TABLE public.food_listings
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.food_listings
    FROM anon, authenticated;