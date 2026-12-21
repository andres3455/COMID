CREATE TABLE public.food_images (

    id BIGSERIAL PRIMARY KEY,

    food_listing_id BIGINT NOT NULL,

    storage_path TEXT NOT NULL UNIQUE,

    mime_type VARCHAR(50) NOT NULL,

    size_bytes BIGINT NOT NULL,

    is_primary BOOLEAN NOT NULL DEFAULT FALSE,

    display_order INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_food_images_listing
        FOREIGN KEY (food_listing_id)
        REFERENCES public.food_listings(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_food_images_storage_path
        CHECK (CHAR_LENGTH(TRIM(storage_path)) > 0),

    CONSTRAINT chk_food_images_size
        CHECK (
            size_bytes > 0
            AND size_bytes <= 5242880
        ),

    CONSTRAINT chk_food_images_mime_type
        CHECK (
            mime_type IN (
                'image/jpeg',
                'image/png',
                'image/webp'
            )
        ),

    CONSTRAINT chk_food_images_display_order
        CHECK (display_order >= 0)
);

CREATE INDEX idx_food_images_listing_order
    ON public.food_images(
        food_listing_id,
        display_order
    );

CREATE UNIQUE INDEX uq_food_images_primary
    ON public.food_images(food_listing_id)
    WHERE is_primary = TRUE;

ALTER TABLE public.food_images
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.food_images
    FROM anon, authenticated;