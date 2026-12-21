CREATE TABLE public.categories (

    id BIGSERIAL PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    slug VARCHAR(100) NOT NULL UNIQUE,

    description TEXT,

    image_url TEXT,

    display_order INTEGER NOT NULL DEFAULT 0,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_categories_status
        CHECK (status IN ('ACTIVE', 'INACTIVE')),

    CONSTRAINT chk_categories_name
        CHECK (CHAR_LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_categories_slug
        CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),

    CONSTRAINT chk_categories_display_order
        CHECK (display_order >= 0)
);

CREATE UNIQUE INDEX uq_categories_name
    ON public.categories(LOWER(TRIM(name)));

CREATE INDEX idx_categories_status_order
    ON public.categories(status, display_order);

ALTER TABLE public.categories
    ENABLE ROW LEVEL SECURITY;

REVOKE ALL ON TABLE public.categories
    FROM anon, authenticated;


INSERT INTO public.categories
    (name, slug, display_order)
VALUES
    ('Desayunos', 'desayunos', 1),
    ('Almuerzos', 'almuerzos', 2),
    ('Cenas', 'cenas', 3),
    ('Comida rápida', 'comida-rapida', 4),
    ('Comida típica', 'comida-tipica', 5),
    ('Postres', 'postres', 6),
    ('Panadería', 'panaderia', 7),
    ('Bebidas', 'bebidas', 8),
    ('Comida saludable', 'comida-saludable', 9),
    ('Comida vegetariana', 'comida-vegetariana', 10),
    ('Snacks', 'snacks', 11),
    ('Otros', 'otros', 12);