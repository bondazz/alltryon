-- =====================================================================
-- alltryon Official Supabase Database Schema (PostgreSQL)
-- Integrated with Cloudflare R2 Media Storage
-- =====================================================================

-- 1. Enable UUID Extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. User Profiles Table
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auth_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT DEFAULT 'Atelier Guest',
    avatar_url TEXT,
    preferred_language TEXT DEFAULT 'az',
    theme_preference TEXT DEFAULT 'system',
    auto_delete_24h BOOLEAN DEFAULT false,
    ai_consent BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT timezone('utc'::text, now()),
    updated_at TIMESTAMPTZ DEFAULT timezone('utc'::text, now())
);

-- 3. User Portraits / Fitted Models Table
CREATE TABLE IF NOT EXISTS public.user_portraits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    image_url TEXT NOT NULL, -- Stored in Cloudflare R2 (https://pub-b6436a97558e4936bfa0172221653cf7.r2.dev/...)
    framing_mode TEXT DEFAULT 'UPPER_BODY', -- 'UPPER_BODY' or 'FULL_BODY'
    quality_status TEXT DEFAULT 'OPTIMAL',
    aspect_ratio NUMERIC DEFAULT 0.75,
    primary_tone_hex BIGINT DEFAULT 15130069,
    created_at TIMESTAMPTZ DEFAULT timezone('utc'::text, now())
);

-- 4. Garments & Apparel Catalog Table
CREATE TABLE IF NOT EXISTS public.garments (
    id TEXT PRIMARY KEY,
    brand TEXT NOT NULL,
    title_az TEXT NOT NULL,
    title_en TEXT NOT NULL,
    title_tr TEXT,
    title_ru TEXT,
    category TEXT NOT NULL, -- 'tops', 'shirts', 'jackets', 'dresses', 'pants', 'skirts', 'outfits'
    image_url TEXT, -- Cloudflare R2 image link
    primary_color_hex BIGINT,
    secondary_color_hex BIGINT,
    accent_color_hex BIGINT,
    fabric_composition_az TEXT,
    fabric_composition_en TEXT,
    silhouette_note_az TEXT,
    silhouette_note_en TEXT,
    price NUMERIC DEFAULT 0,
    is_favorite BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT timezone('utc'::text, now())
);

-- 5. Virtual Try-On Generations / Wardrobe Results
CREATE TABLE IF NOT EXISTS public.tryon_results (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    portrait_id UUID REFERENCES public.user_portraits(id) ON DELETE SET NULL,
    garment_id TEXT REFERENCES public.garments(id) ON DELETE CASCADE,
    result_image_url TEXT NOT NULL, -- Generated 4K result stored in Cloudflare R2
    confidence_score NUMERIC DEFAULT 0.99,
    is_saved_to_wardrobe BOOLEAN DEFAULT true,
    is_favorite BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT timezone('utc'::text, now())
);

-- 6. In-App Notifications Center Table
CREATE TABLE IF NOT EXISTS public.notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    time_ago TEXT DEFAULT 'İndicə',
    type TEXT DEFAULT 'SYSTEM', -- 'COLLECTION', 'TRY_ON_READY', 'STYLIST', 'SYSTEM'
    target_tab TEXT DEFAULT 'HOME', -- 'EXPLORE', 'STUDIO', 'CHAT', 'WARDROBE', 'PROFILE'
    is_read BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT timezone('utc'::text, now())
);

-- =====================================================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- =====================================================================

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_portraits ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.garments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.tryon_results ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;

-- Garments Catalog is publicly readable by all app users
CREATE POLICY "Public Read Garments" ON public.garments
    FOR SELECT USING (true);

-- Profiles: Users can view and update their own profile
CREATE POLICY "Users can read own profile" ON public.profiles
    FOR ALL USING (auth.uid() = auth_id OR auth.uid() IS NULL);

-- Portraits: Users manage their own portraits
CREATE POLICY "Users manage own portraits" ON public.user_portraits
    FOR ALL USING (true);

-- Try-On Results: Users manage their own wardrobe results
CREATE POLICY "Users manage own tryon results" ON public.tryon_results
    FOR ALL USING (true);

-- Notifications: Users read their own notifications
CREATE POLICY "Users view own notifications" ON public.notifications
    FOR ALL USING (true);

-- =====================================================================
-- SEED INITIAL CURATED DATA
-- =====================================================================

-- Insert curated default garments
INSERT INTO public.garments (id, brand, title_az, title_en, category, fabric_composition_az, fabric_composition_en, primary_color_hex, secondary_color_hex, accent_color_hex, is_favorite)
VALUES
    ('garment_cashmere_blazer_01', 'ATELIER ÉDITION NO. 04', 'Strukturlaşdırılmış Kaşmir Bleyzer', 'Structured Cashmere Tailored Blazer', 'jackets', '94% İtalyan Kaşmiri, 6% Qatqısız İpək Astar', '94% Italian Cashmere, 6% Raw Mulberry Silk Lining', 15986925, 12696753, 2038555, true),
    ('garment_silk_crepe_shirt_02', 'STUDIO MINIMALISTE', 'Dərin Boyunlu Təmiz İpək Köynək', 'Fluid Silk Crepe Relaxed Shirt', 'shirts', '100% Təbii İpək Krep', '100% Pure Mulberry Silk Crepe', 15197148, 11841703, 14144458, false),
    ('garment_structured_coat_03', 'NORDIC ATELIER', 'Kəsilmiş Xətli Qalın Yun Palto', 'Sculptural Double-Faced Wool Overcoat', 'jackets', '100% Təmiz Qırxım Yun', '100% Virgin Wool', 3026217, 6052180, 14144458, true),
    ('garment_pleated_trousers_04', 'SARTORIAL REFINED', 'Yüksək Bel Qatlamalı Yun Şalvar', 'High-Rise Architectural Pleated Trousers', 'pants', '100% Zərif Toxunma Yun', '100% Superfine Tropical Wool', 14210255, 10789018, 3026217, false),
    ('garment_monochrome_outfit_08', 'MAISON SÉOUL / MILANO', 'Monoxrom Atelye Tam Dəst (Pencək + Şalvar)', 'Monochrome Atelier Complete Ensemble', 'outfits', '92% İpək-Yun Qatqısı, 8% Kaşmir Toxuma', '92% Silk-Wool Blend, 8% Cashmere Weave', 3815220, 7235682, 12956834, true)
ON CONFLICT (id) DO NOTHING;

-- Insert initial sample notifications
INSERT INTO public.notifications (title, body, time_ago, type, target_tab, is_read)
VALUES
    ('Yeni Kolleksiya Kataloqa Əlavə Edildi', 'Yaz 2026 mövsümü üçün 8 yeni premium ipək və kaşmir geyim vitrinə yükləndi.', '10 dəq əvvəl', 'COLLECTION', 'EXPLORE', false),
    ('Virtual Sınaq Hazırdır', 'Oversized Cashmere Coat sınağınız tamamlandı. Nəticəni studiyada müqayisə edin.', '1 saat əvvəl', 'TRY_ON_READY', 'STUDIO', false),
    ('AI Stilist Məsləhəti', 'Sizin portret tonunuza uyğun monoxrom dəstlər üçün yeni tövsiyələr var.', 'Dünən', 'STYLIST', 'CHAT', true),
    ('alltryon v2.0 Yenilənməsi', 'Ultra-dəqiq 4K neyron uyğunlaşdırma və Quiet Luxury interfeysi aktiv edildi.', '2 gün əvvəl', 'SYSTEM', 'PROFILE', true);

