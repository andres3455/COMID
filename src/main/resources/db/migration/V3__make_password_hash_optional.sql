
-- =====================================================
-- COMID - V3
-- Supabase Auth owns password management
-- =====================================================

ALTER TABLE public.users
ALTER COLUMN password_hash DROP NOT NULL;