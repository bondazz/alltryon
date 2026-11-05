package com.tryon.app.data.repository

import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.PhotoFramingMode
import com.tryon.app.domain.model.PhotoQualityStatus
import com.tryon.app.domain.model.UserPhoto

object TryOnCatalogRepository {

    fun defaultPortraits(): List<UserPhoto> = listOf(
        UserPhoto(
            id = "portrait_atelier_01",
            title = "Studio Daylight • Upper Body",
            localPathOrUri = "atelier://portrait/01",
            framingMode = PhotoFramingMode.UPPER_BODY,
            qualityStatus = PhotoQualityStatus.OPTIMAL,
            createdAtEpochMs = 1730000000000L,
            isSamplePortrait = true,
            aspectRatio = 0.75f,
            primaryToneHex = 0xFFE6DFD5,
            secondaryToneHex = 0xFF59524C
        ),
        UserPhoto(
            id = "portrait_atelier_02",
            title = "Full Silhouette • Natural Ivory",
            localPathOrUri = "atelier://portrait/02",
            framingMode = PhotoFramingMode.FULL_BODY,
            qualityStatus = PhotoQualityStatus.OPTIMAL,
            createdAtEpochMs = 1730003600000L,
            isSamplePortrait = true,
            aspectRatio = 0.75f,
            primaryToneHex = 0xFFDCD6CE,
            secondaryToneHex = 0xFF3E3B38
        ),
        UserPhoto(
            id = "portrait_atelier_03",
            title = "Evening Gallery • Architectural Frame",
            localPathOrUri = "atelier://portrait/03",
            framingMode = PhotoFramingMode.FULL_BODY,
            qualityStatus = PhotoQualityStatus.OPTIMAL,
            createdAtEpochMs = 1730007200000L,
            isSamplePortrait = true,
            aspectRatio = 0.75f,
            primaryToneHex = 0xFFD4CEC6,
            secondaryToneHex = 0xFF2D2B2A
        )
    )

    fun curatedGarments(): List<GarmentItem> = listOf(
        GarmentItem(
            id = "garment_cashmere_coat_01",
            titleAz = "İkiqat Kaşmir Atelye Palto",
            titleEn = "Double-Faced Cashmere Atelier Coat",
            titleTr = "Çift Yüzlü Kaşmir Atölye Palto",
            titleRu = "Двустороннее кашемировое пальто Ателье",
            brand = "MAISON SÉoul / MILANO",
            category = GarmentCategory.JACKETS,
            fabricCompositionAz = "100% Daxili Monqolustan Kaşmiri • 480 q/m²",
            fabricCompositionEn = "100% Inner Mongolian Cashmere • 480 gsm",
            fabricCompositionTr = "%100 İç Moğolistan Kaşmiri • 480 gr/m²",
            fabricCompositionRu = "100% монгольский кашемир • 480 г/м²",
            silhouetteNoteAz = "Rahat çiyin xətti, kəmərli bel vurğusu, dizdən aşağı axıcı siluet",
            silhouetteNoteEn = "Relaxed dropped shoulder, belted waist definition, fluid midi drape",
            silhouetteNoteTr = "Rahat düşük omuz, kemerli bel vurgusu, akıcı midi kesim",
            silhouetteNoteRu = "Мягкая линия плеча, акцент на талии с поясом, струящийся миди-силуэт",
            primaryColorHex = 0xFFC5B4A2,
            secondaryColorHex = 0xFF8C7A68,
            accentColorHex = 0xFF4A3F35,
            isFavorite = true
        ),
        GarmentItem(
            id = "garment_silk_shirt_02",
            titleAz = "Xalis Tut İpəyi Архитектур Köynək",
            titleEn = "Pure Mulberry Silk Architectural Shirt",
            titleTr = "Saf Dut İpeği Mimari Kesim Gömlek",
            titleRu = "Архитектурная рубашка из чистого шелка малберри",
            brand = "ATELIER VÉRA",
            category = GarmentCategory.SHIRTS,
            fabricCompositionAz = "100% 22-Momme Tut İpəyi • Sədəf düymələr",
            fabricCompositionEn = "100% 22-Momme Mulberry Silk • Mother-of-pearl buttons",
            fabricCompositionTr = "%100 22-Momme Dut İpeği • Sedef düğmeli",
            fabricCompositionRu = "100% шелк малберри 22 момми • Перламутровые пуговицы",
            silhouetteNoteAz = "Təbii parıltılı axıcı duruş, dəqiq yaxalıq və manjet nisbəti",
            silhouetteNoteEn = "Fluid luminous drape, structured collar and elongated cuffs",
            silhouetteNoteTr = "Doğal ışıltılı döküm, net yaka ve uzun manşet detayı",
            silhouetteNoteRu = "Струящаяся посадка с мягким блеском, четкий воротник и манжеты",
            primaryColorHex = 0xFFEDEAE2,
            secondaryColorHex = 0xFFC8C2B6,
            accentColorHex = 0xFF6B655B,
            isFavorite = true
        ),
        GarmentItem(
            id = "garment_sculpted_blazer_03",
            titleAz = "Obsidian Yun Krep Struktur Pencək",
            titleEn = "Obsidian Virgin Wool Sculpted Blazer",
            titleTr = "Obsidyen Saf Yün Heykelsi Blazer",
            titleRu = "Скульптурный блейзер из чистой шерсти обсидиан",
            brand = "KRONOS PARIS",
            category = GarmentCategory.JACKETS,
            fabricCompositionAz = "96% Xalis Merinos Yunu, 4% İpək Astar",
            fabricCompositionEn = "96% Virgin Merino Wool, 4% Silk Lining",
            fabricCompositionTr = "%96 Saf Merinos Yünü, %4 İpek Astar",
            fabricCompositionRu = "96% чистая шерсть мериноса, 4% шелковая подкладка",
            silhouetteNoteAz = "Dəqiq çiyin kəsimi, incə bel xətti, klassik iki-düymə balans",
            silhouetteNoteEn = "Tailored shoulder line, subtle waist suppression, sharp lapel",
            silhouetteNoteTr = "Keskin omuz hattı, zarif bel kavisi, klasik kruvaze denge",
            silhouetteNoteRu = "Выверенная линия плеча, приталенный крой и четкие лацканы",
            primaryColorHex = 0xFF232328,
            secondaryColorHex = 0xFF3E3E46,
            accentColorHex = 0xFF82768E,
            isFavorite = false
        ),
        GarmentItem(
            id = "garment_column_dress_04",
            titleAz = "Asimmetrik Drapeli İpək-Krep Don",
            titleEn = "Asymmetric Draped Silk-Crepe Column Dress",
            titleTr = "Asimetrik Drapeli İpek Krep Sütun Elbise",
            titleRu = "Платье-колонна из шелкового крепа с асимметричной драпировкой",
            brand = "VALÉRIE MONCEAU",
            category = GarmentCategory.DRESSES,
            fabricCompositionAz = "85% İpək Krep, 15% Təbii Viskoz",
            fabricCompositionEn = "85% Heavy Silk Crepe, 15% Botanical Viscose",
            fabricCompositionTr = "%85 Ağır İpek Krep, %15 Botanik Viskoz",
            fabricCompositionRu = "85% плотный шелковый креп, 15% ботаническая вискоза",
            silhouetteNoteAz = "Bədən xəttini zərif izləyən uzun siluet, çiyin üzərində incə qatlar",
            silhouetteNoteEn = "Elongated column silhouette with bias-cut collarbone gathering",
            silhouetteNoteTr = "Boyu uzun gösteren sütun silüet, omuzda verev drape detayı",
            silhouetteNoteRu = "Вытягивающий силуэт-колонна с косой драпировкой у ключиц",
            primaryColorHex = 0xFF5D5166,
            secondaryColorHex = 0xFF3D3444,
            accentColorHex = 0xFFB8ABC4,
            isFavorite = true
        ),
        GarmentItem(
            id = "garment_pleated_trousers_05",
            titleAz = "Yüksək Bel İkiqat Qatlı Geniş Şalvar",
            titleEn = "High-Waisted Double-Pleated Wide Trousers",
            titleTr = "Yüksek Bel Çift Pileli Geniş Paça Pantolon",
            titleRu = "Широкие брюки с высокой посадкой и двойными защипами",
            brand = "STUDIO NORD",
            category = GarmentCategory.PANTS,
            fabricCompositionAz = "70% Soyuq Yun, 30% Kətan Qatqısı",
            fabricCompositionEn = "70% Cool Wool Gabardine, 30% Belgian Linen",
            fabricCompositionTr = "%70 Serin Yün Gabardin, %30 Belçika Keteni",
            fabricCompositionRu = "70% шерстяной габардин, 30% бельгийский лен",
            silhouetteNoteAz = "Uzun ayaq nisbəti yaradan yüksək bel və sərbəst tökülən kəsim",
            silhouetteNoteEn = "Leg-lengthening high rise with architectural full-length drape",
            silhouetteNoteTr = "Bacak boyunu uzatan yüksek bel ve akıcı geniş paça",
            silhouetteNoteRu = "Высокая посадка, визуально удлиняющая силуэт, и плавная драпировка",
            primaryColorHex = 0xFF9C958B,
            secondaryColorHex = 0xFF6B655D,
            accentColorHex = 0xFFD9D3C9,
            isFavorite = false
        ),
        GarmentItem(
            id = "garment_knit_top_06",
            titleAz = "Zərif Yaxalıqlı Merinos Trikotaj Top",
            titleEn = "Fine-Gauge Merino Ribbed Mock-Neck Top",
            titleTr = "İnce Dokuma Merinos Yarım Balıkçı Triko Üst",
            titleRu = "Трикотажный топ из тонкого мериноса с воротником-стойкой",
            brand = "AURA COPENHAGEN",
            category = GarmentCategory.TOPS,
            fabricCompositionAz = "100% Ekstra-İncə Avstraliya Merinosu",
            fabricCompositionEn = "100% Extra-Fine Australian Merino Wool",
            fabricCompositionTr = "%100 Ekstra İnce Avustralya Merinos Yünü",
            fabricCompositionRu = "100% сверхтонкая австралийская шерсть мериноса",
            silhouetteNoteAz = "Bədən konturuna yumşaq oturan elastik toxuma, minimal tikişsiz kənar",
            silhouetteNoteEn = "Second-skin ribbed contour with seamless shoulder construction",
            silhouetteNoteTr = "Vücudu nazikçe saran fitilli doku, dikişsiz omuz geçişi",
            silhouetteNoteRu = "Мягкое облегание в рубчик с бесшовной линией плеча",
            primaryColorHex = 0xFF7B6B63,
            secondaryColorHex = 0xFF524640,
            accentColorHex = 0xFFC7B8B0,
            isFavorite = false
        ),
        GarmentItem(
            id = "garment_satin_skirt_07",
            titleAz = "Çəpinə Kəsimli Ağır Atlas Midi Ətək",
            titleEn = "Bias-Cut Heavy Matte Satin Midi Skirt",
            titleTr = "Verev Kesim Mat Saten Midi Etek",
            titleRu = "Юбка миди косого кроя из плотного матового атласа",
            brand = "ATELIER VÉRA",
            category = GarmentCategory.SKIRTS,
            fabricCompositionAz = "100% Yapon Mat Atlas-İpək",
            fabricCompositionEn = "100% Japanese Matte Triacetate Satin",
            fabricCompositionTr = "%100 Japon Mat İpek Saten",
            fabricCompositionRu = "100% японский матовый атлас",
            silhouetteNoteAz = "Hərəkət zamanı təbii dalğalanan 45 dərəcə çəpinə kəsim",
            silhouetteNoteEn = "45-degree bias cut that skims the hip with fluid movement",
            silhouetteNoteTr = "Hareketle doğal dalgalanan 45 derece verev kesim",
            silhouetteNoteRu = "Крой по косой под углом 45 градусов для плавного движения",
            primaryColorHex = 0xFFDAD5CD,
            secondaryColorHex = 0xFFA39D93,
            accentColorHex = 0xFF5E5A54,
            isFavorite = false
        ),
        GarmentItem(
            id = "garment_monochrome_outfit_08",
            titleAz = "Monoxrom Atelye Tam Dəst (Pencək + Şalvar)",
            titleEn = "Monochrome Atelier Complete Ensemble",
            titleTr = "Monokrom Atölye Tam Takım (Ceket + Pantolon)",
            titleRu = "Монохромный полный комплект Ателье (Жакет + Брюки)",
            brand = "MAISON SÉOUL / MILANO",
            category = GarmentCategory.OUTFITS,
            fabricCompositionAz = "92% İpək-Yun Qatqısı, 8% Kaşmir Toxuma",
            fabricCompositionEn = "92% Silk-Wool Blend, 8% Cashmere Weave",
            fabricCompositionTr = "%92 İpek-Yün Karışımı, %8 Kaşmir Dokuma",
            fabricCompositionRu = "92% купаж шелка и шерсти, 8% кашемир",
            silhouetteNoteAz = "Tam koordinasiya edilmiş üst və alt nisbət, qüsursuz siluet harmoniyası",
            silhouetteNoteEn = "Coordinated jacket and wide-leg trouser proportion for full-body styling",
            silhouetteNoteTr = "Tam uyumlu ceket ve geniş paça pantolon oranlarıyla bütünlüklü silüet",
            silhouetteNoteRu = "Гармоничные пропорции жакета и широких брюк для цельного образа",
            primaryColorHex = 0xFF3A3734,
            secondaryColorHex = 0xFF6E6862,
            accentColorHex = 0xFFC5B4A2,
            isFavorite = true
        )
    )

    fun defaultNotifications(): List<com.tryon.app.domain.model.AppNotification> = listOf(
        com.tryon.app.domain.model.AppNotification(
            id = "notif_01",
            title = "Yeni Kolleksiya Kataloqa Əlavə Edildi",
            body = "Yaz 2026 mövsümü üçün 8 yeni premium ipək və kaşmir geyim vitrinə yükləndi.",
            timeAgo = "10 dəq əvvəl",
            type = com.tryon.app.domain.model.NotificationType.COLLECTION,
            isRead = false,
            targetTab = "EXPLORE"
        ),
        com.tryon.app.domain.model.AppNotification(
            id = "notif_02",
            title = "Virtual Sınaq Hazırdır",
            body = "Oversized Cashmere Coat sınağınız tamamlandı. Nəticəni studiyada müqayisə edin.",
            timeAgo = "1 saat əvvəl",
            type = com.tryon.app.domain.model.NotificationType.TRY_ON_READY,
            isRead = false,
            targetTab = "STUDIO"
        ),
        com.tryon.app.domain.model.AppNotification(
            id = "notif_03",
            title = "AI Stilist Məsləhəti",
            body = "Sizin portret tonunuza uyğun monoxrom dəstlər üçün yeni tövsiyələr var.",
            timeAgo = "Dünən",
            type = com.tryon.app.domain.model.NotificationType.STYLIST,
            isRead = true,
            targetTab = "CHAT"
        ),
        com.tryon.app.domain.model.AppNotification(
            id = "notif_04",
            title = "alltryon v2.0 Yenilənməsi",
            body = "Ultra-dəqiq 4K neyron uyğunlaşdırma və Quiet Luxury interfeysi aktiv edildi.",
            timeAgo = "2 gün əvvəl",
            type = com.tryon.app.domain.model.NotificationType.SYSTEM,
            isRead = true,
            targetTab = "PROFILE"
        )
    )
}
