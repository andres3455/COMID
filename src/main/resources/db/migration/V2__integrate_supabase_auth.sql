
-- =====================================================
-- COMID - V2
-- Supabase Auth integration
-- =====================================================

-- 1. Add Supabase Auth UUID to COMID users
ALTER TABLE public.users
ADD COLUMN auth_user_id UUID;

-- 2. Link COMID users with Supabase Auth users
ALTER TABLE public.users
ADD CONSTRAINT fk_users_auth_user
FOREIGN KEY (auth_user_id)
REFERENCES auth.users (id);

-- 3. Ensure one Supabase identity per COMID profile
ALTER TABLE public.users
ADD CONSTRAINT uk_users_auth_user_id
UNIQUE (auth_user_id);
