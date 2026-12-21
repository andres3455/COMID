CREATE TABLE public.sellers (

    id BIGSERIAL PRIMARY KEY,

    user_id BIGINT NOT NULL,

    business_name VARCHAR(150) NOT NULL,

    description TEXT,

    logo_url TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_sellers_user
        UNIQUE (user_id),

    CONSTRAINT fk_sellers_user
        FOREIGN KEY (user_id)
        REFERENCES public.users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_sellers_status
        CHECK (
            status IN (
                'ACTIVE',
                'INACTIVE',
                'SUSPENDED'
            )
        ),

    CONSTRAINT chk_sellers_business_name
        CHECK (CHAR_LENGTH(TRIM(business_name)) > 0)
);

CREATE INDEX idx_sellers_status
    ON public.sellers(status);

ALTER TABLE public.sellers
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.sellers
    FROM anon, authenticated;