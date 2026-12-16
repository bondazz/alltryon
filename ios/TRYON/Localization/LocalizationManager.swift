import Foundation
import SwiftUI

/// Supported languages with instant live switching in-app and zero hardcoded strings.
public enum AppLanguage: String, CaseIterable, Codable, Identifiable, Sendable {
    case az = "az"
    case en = "en"
    case tr = "tr"
    case ru = "ru"

    public var id: String { rawValue }

    public var displayName: String {
        switch self {
        case .az: return "Azərbaycan"
        case .en: return "English"
        case .tr: return "Türkçe"
        case .ru: return "Русский"
        }
    }

    public var shortCode: String {
        rawValue.uppercased()
    }
}

/// Strongly-typed localization keys covering all 10 screens, errors, accessibility labels, and states.
public enum L10nKey: String, CaseIterable, Sendable {
    // Brand & Launch
    case appTitle
    case appTagline
    case quietLuxurySubtitle

    // Navigation Tabs
    case tabHome
    case tabExplore
    case tabStudio
    case tabWardrobe
    case tabProfile

    // Onboarding (Screen 02)
    case onboardingSkip
    case onboardingContinue
    case onboardingStartStudio
    case onboardingContinueAsGuest
    case onboardingStep1Title
    case onboardingStep1Body
    case onboardingStep2Title
    case onboardingStep2Body
    case onboardingStep3Title
    case onboardingStep3Body

    // Home / Studio Entry (Screen 03)
    case homeGreetingMorning
    case homeGreetingAfternoon
    case homeGreetingEvening
    case homeEditorialHeadline
    case homeHeroCTATitle
    case homeHeroCTASubtitle
    case homeContinueSessionTitle
    case homeContinueSessionSubtitle
    case homeCuratedSectionTitle
    case homeCuratedSectionSubtitle
    case homeRecentSectionTitle
    case homeQuickUploadPhoto
    case homeBrowseGarments
    case homeViewAll

    // Photo Setup & Camera (Screen 04)
    case photoSetupTitle
    case photoSetupSubtitle
    case photoCaptureCamera
    case photoChooseLibrary
    case photoSavedPortraits
    case photoPoseGuideTitle
    case photoPoseGuideTipStandStraight
    case photoPoseGuideTipLighting
    case photoPoseGuideTipFittedClothing
    case photoQualityAnalyzing
    case photoQualityExcellent
    case photoQualityGood
    case photoQualityNeedsLight
    case photoQualityAdjustFraming
    case photoCameraPermissionTitle
    case photoCameraPermissionMessage
    case photoOpenSettings
    case photoUseSelected
    case photoDeletePortrait
    case photoReplacePortrait
    case photoSamplePortraitLabel

    // Garment Selection / Explore (Screen 05)
    case exploreTitle
    case exploreSubtitle
    case exploreSearchPlaceholder
    case exploreUploadGarment
    case exploreFavoritesOnly
    case exploreEmptyStateTitle
    case exploreEmptyStateMessage
    case exploreSelectForTryOn
    case exploreInspectGarment
    case exploreFabricLabel
    case exploreFitProfileLabel
    case exploreDrapeNotesLabel
    case exploreColorwayLabel

    // Categories
    case categoryAll
    case categoryTops
    case categoryShirts
    case categoryJackets
    case categoryDresses
    case categoryPants
    case categorySkirts
    case categoryOutfits

    // Try-On Studio (Screen 06)
    case studioTitle
    case studioSubtitle
    case studioSelectPhotoPrompt
    case studioSelectGarmentPrompt
    case studioGenerateCTA
    case studioRegenerateCTA
    case studioSplitCurtainHint
    case studioLoupeHint
    case studioOriginalBadge
    case studioTryOnBadge
    case studioChangePhoto
    case studioChangeGarment
    case studioResetZoom
    case studioCompareCurtain
    case studioInspectLoupe

    // Generation Progress (Screen 07)
    case progressHeaderTitle
    case progressSubtitle
    case progressStagePose
    case progressStageSegmentation
    case progressStageAlignment
    case progressStageSynthesis
    case progressStageValidation
    case progressElapsedLabel
    case progressBackgroundHint
    case progressContinueBrowsing
    case progressCancelJob
    case progressBannerRunning
    case progressBannerReady

    // Result Presentation (Screen 08)
    case resultTitle
    case resultSubtitle
    case resultBeforeLabel
    case resultAfterLabel
    case resultSaveToWardrobe
    case resultSavedConfirmation
    case resultSaveToPhotos
    case resultSavedToPhotosConfirmation
    case resultShareLook
    case resultTryAnotherGarment
    case resultFitDisclaimerTitle
    case resultFitDisclaimerBody
    case resultGarmentDetailsHeader

    // Wardrobe / Saved Looks (Screen 09)
    case wardrobeTitle
    case wardrobeSubtitle
    case wardrobeTabLooks
    case wardrobeTabFavorites
    case wardrobeTabOutfits
    case wardrobeTabPortraits
    case wardrobeEmptyLooksTitle
    case wardrobeEmptyLooksBody
    case wardrobeEmptyFavoritesTitle
    case wardrobeEmptyFavoritesBody
    case wardrobeDeleteLook
    case wardrobeReopenInStudio
    case wardrobeCreateOutfit

    // Profile, Privacy & Settings (Screen 10)
    case profileTitle
    case profileSubtitle
    case profileGuestBadge
    case profileSignedInBadge
    case profileSignInApple
    case profileSignInGoogle
    case profileSignInEmail
    case profileSignOut
    case profileLanguageSection
    case profileAppearanceSection
    case profileAppearanceSystem
    case profileAppearanceLight
    case profileAppearanceDark
    case profilePrivacySection
    case profilePrivacyZeroTrainingTitle
    case profilePrivacyZeroTrainingBody
    case profileAutoDeleteSection
    case profileAutoDelete24h
    case profileAutoDelete30d
    case profileAutoDeleteManual
    case profileDeleteAllPhotos
    case profileDeleteAccount
    case profileDeleteAccountConfirm
    case profileIntegrationSection
    case profileBackendStatus
    case profileAIProviderMode

    // General Actions
    case actionCancel
    case actionDone
    case actionClose
    case actionRetry
    case actionDelete
}

@MainActor
@Observable
public final class LocalizationManager {
    public static let shared = LocalizationManager()

    public var currentLanguage: AppLanguage {
        didSet {
            UserDefaults.standard.set(currentLanguage.rawValue, forKey: Self.storageKey)
        }
    }

    private static let storageKey = "com.tryon.atelier.selectedLanguage"

    public init(initialLanguage: AppLanguage? = nil) {
        if let initialLanguage {
            self.currentLanguage = initialLanguage
        } else if let saved = UserDefaults.standard.string(forKey: Self.storageKey),
                  let lang = AppLanguage(rawValue: saved) {
            self.currentLanguage = lang
        } else {
            let preferred = Locale.preferredLanguages.first?.lowercased() ?? "az"
            if preferred.hasPrefix("az") {
                self.currentLanguage = .az
            } else if preferred.hasPrefix("tr") {
                self.currentLanguage = .tr
            } else if preferred.hasPrefix("ru") {
                self.currentLanguage = .ru
            } else {
                self.currentLanguage = .az
            }
        }
    }

    public func t(_ key: L10nKey) -> String {
        Self.string(for: key, language: currentLanguage)
    }

    public nonisolated static func string(for key: L10nKey, language: AppLanguage) -> String {
        switch language {
        case .az:
            return azStrings[key] ?? enStrings[key] ?? key.rawValue
        case .en:
            return enStrings[key] ?? key.rawValue
        case .tr:
            return trStrings[key] ?? enStrings[key] ?? key.rawValue
        case .ru:
            return ruStrings[key] ?? enStrings[key] ?? key.rawValue
        }
    }

    // MARK: - Complete Azerbaijani (AZ) Dictionary

    private static let azStrings: [L10nKey: String] = [
        .appTitle: "TRYON",
        .appTagline: "Fərdi Rəqəmsal Geyim Otağınız",
        .quietLuxurySubtitle: "Səssiz Lüks • Dəqiq Virtual Geyim Atelyesi",

        .tabHome: "Atelye",
        .tabExplore: "Kataloq",
        .tabStudio: "Geyin",
        .tabWardrobe: "Qarderob",
        .tabProfile: "Profil",

        .onboardingSkip: "Keç",
        .onboardingContinue: "Davam et",
        .onboardingStartStudio: "Atelyeyə Daxil Ol",
        .onboardingContinueAsGuest: "Qonaq kimi kəşf et (Qeydiyyatsız)",
        .onboardingStep1Title: "01. Öz şəklinizi əlavə edin",
        .onboardingStep1Body: "Kamera ilə çəkin və ya qalereyadan tam boy və ya beldən yuxarı aydın portret seçin.",
        .onboardingStep2Title: "02. Geyimi seçin",
        .onboardingStep2Body: "Kurasiya edilmiş kolleksiyadan seçin və ya öz geyim şəklinizi qalereyadan yükləyin.",
        .onboardingStep3Title: "03. Üzərinizdə görün",
        .onboardingStep3Body: "Parça fakturası, düşümü və işıqlandırmanı yüksək dəqiqliklə öz üzərinizdə müqayisə edin.",

        .homeGreetingMorning: "Sabahınız xeyir",
        .homeGreetingAfternoon: "Hər vaxtınız xeyir",
        .homeGreetingEvening: "Axşamınız xeyir",
        .homeEditorialHeadline: "Bu gün üzərinizdə nəyi sınamaq istəyirsiniz?",
        .homeHeroCTATitle: "Geyimi Üzərində Sına",
        .homeHeroCTASubtitle: "Şəkil və geyim seçərək dərhal virtual sınağa başlayın",
        .homeContinueSessionTitle: "Son Sessiyanı Davam Etdir",
        .homeContinueSessionSubtitle: "Son seçilmiş portret və geyimlə bir toxunuşla qayıdın",
        .homeCuratedSectionTitle: "Atelye Seçimləri",
        .homeCuratedSectionSubtitle: "Mövsümi siluetlər və təbii parçalar",
        .homeRecentSectionTitle: "Son Sınananlar",
        .homeQuickUploadPhoto: "Şəkil Seç",
        .homeBrowseGarments: "Kataloq",
        .homeViewAll: "Hamısı",

        .photoSetupTitle: "Portret Seçimi",
        .photoSetupSubtitle: "Ən təbii nəticə üçün aydın işıqlı və düz duruşlu şəkil seçin",
        .photoCaptureCamera: "Kamera ilə Çək",
        .photoChooseLibrary: "Qalereyadan Seç",
        .photoSavedPortraits: "Yadda Saxlanılan Portretlər",
        .photoPoseGuideTitle: "Duruş və İşıqlandırma Bələdçisi",
        .photoPoseGuideTipStandStraight: "Kameraya düz baxın, qollarınız bədəninizdən bir qədər aralı olsun.",
        .photoPoseGuideTipLighting: "Üz və bədən üzərində kəskin kölgə olmayan bərabər gün işığı seçin.",
        .photoPoseGuideTipFittedClothing: "Bədən konturunu gizlətməyən sadə geyim ən dəqiq nəticə verir.",
        .photoQualityAnalyzing: "Bədən duruşu və işıq yoxlanılır...",
        .photoQualityExcellent: "Mükəmməl çərçivə və işıqlandırma",
        .photoQualityGood: "Virtual geyim üçün uyğundur",
        .photoQualityNeedsLight: "İşıqlandırma bir qədər zəifdir, lakin istifadə edilə bilər",
        .photoQualityAdjustFraming: "Zəhmət olmasa çiyin və bel xəttinin tam göründüyünə əmin olun",
        .photoCameraPermissionTitle: "Kamera İcazəsi Tələb Olunur",
        .photoCameraPermissionMessage: "Yeni portret çəkmək üçün Ayarlardan kamera icazəsini aktiv edin və ya qalereyadan şəkil seçin.",
        .photoOpenSettings: "Ayarları Aç",
        .photoUseSelected: "Bu Portreti İstifadə Et",
        .photoDeletePortrait: "Şəkli Sil",
        .photoReplacePortrait: "Şəkli Dəyiş",
        .photoSamplePortraitLabel: "Atelye Modeli",

        .exploreTitle: "Geyim Kataloqu",
        .exploreSubtitle: "Kateqoriyalar üzrə seçin və ya öz geyim şəklinizi əlavə edin",
        .exploreSearchPlaceholder: "Geyim, parça və ya rəng axtar...",
        .exploreUploadGarment: "Öz Geyimini Yüklə",
        .exploreFavoritesOnly: "Seçilmişlər",
        .exploreEmptyStateTitle: "Uyğun Geyim Tapılmadı",
        .exploreEmptyStateMessage: "Axtarış filtrini dəyişin və ya bütün kateqoriyalara baxın.",
        .exploreSelectForTryOn: "Üzərində Sına",
        .exploreInspectGarment: "Parça və Kəsim Detalları",
        .exploreFabricLabel: "Parça Tərkibi",
        .exploreFitProfileLabel: "Kəsim / Siluet",
        .exploreDrapeNotesLabel: "Düşüm Хüsusiyyəti",
        .exploreColorwayLabel: "Rəng Çaları",

        .categoryAll: "Hamısı",
        .categoryTops: "Üst Geyim",
        .categoryShirts: "Köynəklər",
        .categoryJackets: "Pencəklər",
        .categoryDresses: "Donlar",
        .categoryPants: "Şalvarlar",
        .categorySkirts: "Ətəklər",
        .categoryOutfits: "Tam Dəstlər",

        .studioTitle: "Sınaq Atelyesi",
        .studioSubtitle: "Pərdəni sürüşdürərək əvvəl və sonranı müqayisə edin",
        .studioSelectPhotoPrompt: "Portret Seçin",
        .studioSelectGarmentPrompt: "Geyim Seçin",
        .studioGenerateCTA: "Üzərimdə Göstər",
        .studioRegenerateCTA: "Yenidən Yarat",
        .studioSplitCurtainHint: "Müqayisə üçün xətti sola-sağa sürüşdürün",
        .studioLoupeHint: "Parça toxumasını böyütmək üçün basılı saxlayın",
        .studioOriginalBadge: "ORİJİNAL",
        .studioTryOnBadge: "TRYON ATELYE",
        .studioChangePhoto: "Portret",
        .studioChangeGarment: "Geyim",
        .studioResetZoom: "1× Miqyas",
        .studioCompareCurtain: "Pərdə Müqayisəsi",
        .studioInspectLoupe: "Lupa Rejimi",

        .progressHeaderTitle: "Atelye Sintezi Gedir",
        .progressSubtitle: "Bədən konturu və parça düşümü yüksək dəqiqliklə uyğunlaşdırılır",
        .progressStagePose: "Portret və Duruş Təhlili",
        .progressStageSegmentation: "Geyim Həndəsəsi və Kəsim Uyğunlaşdırması",
        .progressStageAlignment: "İşıqlandırma və Doku Qatlarının Sintezi",
        .progressStageSynthesis: "Fiziki Drap və Parça Axıcılığı",
        .progressStageValidation: "Ultra-HD Render",
        .progressElapsedLabel: "Keçən vaxt",
        .progressBackgroundHint: "Gözləyərkən kataloqa baxa bilərsiniz — hazır olduqda sizə bildiriləcək.",
        .progressContinueBrowsing: "Kataloqa Baxmağa Davam Et",
        .progressCancelJob: "Dayandır",
        .progressBannerRunning: "Virtual geyim hazırlanır...",
        .progressBannerReady: "Görünüşünüz hazırdır! Baxmaq üçün toxunun",

        .resultTitle: "Atelye Nəticəsi",
        .resultSubtitle: "Yüksək dəqiqlikli fərdi görünüşünüz",
        .resultBeforeLabel: "Əvvəl",
        .resultAfterLabel: "Sonra",
        .resultSaveToWardrobe: "Qarderoba Saxla",
        .resultSavedConfirmation: "Qarderoba əlavə edildi",
        .resultSaveToPhotos: "Şəkillərə Yadda Saxla",
        .resultSavedToPhotosConfirmation: "Qalereyaya saxlanıldı",
        .resultShareLook: "Görünüşü Paylaş",
        .resultTryAnotherGarment: "Başqa Geyim Sına",
        .resultFitDisclaimerTitle: "Vizual Uyğunluq Qeydi",
        .resultFitDisclaimerBody: "Bu görüntü geyimin rəng, siluet və parça düşümünü vizual olaraq göstərir; fiziki ölçü cədvəlini əvəz etmir.",
        .resultGarmentDetailsHeader: "Seçilmiş Geyim Məlumatı",

        .wardrobeTitle: "Şəxsi Qarderob",
        .wardrobeSubtitle: "Saxlanılmış görünüşlər, seçilmiş geyimlər və portretləriniz",
        .wardrobeTabLooks: "Görünüşlər",
        .wardrobeTabFavorites: "Seçilmişlər",
        .wardrobeTabOutfits: "Kombinlər",
        .wardrobeTabPortraits: "Portretlər",
        .wardrobeEmptyLooksTitle: "Hələ Saxlanılmış Görünüş Yoxdur",
        .wardrobeEmptyLooksBody: "Atelyedə geyim sınayın və bəyəndiyiniz nəticələri burada saxlayın.",
        .wardrobeEmptyFavoritesTitle: "Seçilmiş Geyim Yoxdur",
        .wardrobeEmptyFavoritesBody: "Kataloqda ürək işarəsinə toxunaraq geyimləri bura əlavə edin.",
        .wardrobeDeleteLook: "Görünüşü Sil",
        .wardrobeReopenInStudio: "Atelyedə Aç",
        .wardrobeCreateOutfit: "Kombin Yarat",

        .profileTitle: "Profil və Məxfilik",
        .profileSubtitle: "Hesab, dil, görünüş və şəxsi məlumat nəzarəti",
        .profileGuestBadge: "Qonaq Rejimi — Cihazdaxili Saxlama",
        .profileSignedInBadge: "Təsdiqlənmiş Atelye Hesabı",
        .profileSignInApple: "Apple ilə Daxil Ol",
        .profileSignInGoogle: "Google ilə Daxil Ol",
        .profileSignInEmail: "E-poçt ilə Daxil Ol",
        .profileSignOut: "Hesabdan Çıx",
        .profileLanguageSection: "Tətbiq Dili",
        .profileAppearanceSection: "Görünüş Rejimi",
        .profileAppearanceSystem: "Sistem",
        .profileAppearanceLight: "İşıqlı",
        .profileAppearanceDark: "Qaranlıq",
        .profilePrivacySection: "Məxfilik və Şəkil Təhlükəsizliyi",
        .profilePrivacyZeroTrainingTitle: "Sıfır Süni İntellekt Təlimi Zəmanəti",
        .profilePrivacyZeroTrainingBody: "Şəxsi portretləriniz yalnız sizin virtual geyim sorğunuz üçün emal edilir və heç vaxt xarici AI modellərinin təlimi üçün istifadə olunmur.",
        .profileAutoDeleteSection: "Portretlərin Avtomatik Silinməsi",
        .profileAutoDelete24h: "24 Saat Sonra",
        .profileAutoDelete30d: "30 Gün Sonra",
        .profileAutoDeleteManual: "Yalnız Mən Siləndə",
        .profileDeleteAllPhotos: "Bütün Yüklənmiş Şəkilləri Sil",
        .profileDeleteAccount: "Hesabı və Bütün Məlumatları Birdəfəlik Sil",
        .profileDeleteAccountConfirm: "Bütün şəkillər və qarderob tarixçəsi silindi",
        .profileIntegrationSection: "Atelye Mühərriki və İnteqrasiya",
        .profileBackendStatus: "Server Bağlantısı",
        .profileAIProviderMode: "Geyim Sintez Mühərriki",

        .actionCancel: "Ləğv et",
        .actionDone: "Hazır",
        .actionClose: "Bağla",
        .actionRetry: "Yenidən cəhd et",
        .actionDelete: "Sil"
    ]

    // MARK: - Complete English (EN) Dictionary

    private static let enStrings: [L10nKey: String] = [
        .appTitle: "TRYON",
        .appTagline: "Your Private Digital Fitting Room",
        .quietLuxurySubtitle: "Quiet Luxury • Precision Virtual Fitting Atelier",

        .tabHome: "Atelier",
        .tabExplore: "Explore",
        .tabStudio: "Try On",
        .tabWardrobe: "Wardrobe",
        .tabProfile: "Profile",

        .onboardingSkip: "Skip",
        .onboardingContinue: "Continue",
        .onboardingStartStudio: "Enter the Atelier",
        .onboardingContinueAsGuest: "Explore as Guest (No Sign-Up Required)",
        .onboardingStep1Title: "01. Add your portrait",
        .onboardingStep1Body: "Capture with the camera or choose a well-lit full-body or upper-body photo from your library.",
        .onboardingStep2Title: "02. Select a garment",
        .onboardingStep2Body: "Browse curated editorial pieces or upload any clothing photo directly from your gallery.",
        .onboardingStep3Title: "03. See yourself wearing it",
        .onboardingStep3Body: "Inspect realistic drape, fabric texture, and lighting on your own silhouette with split-curtain precision.",

        .homeGreetingMorning: "Good morning",
        .homeGreetingAfternoon: "Good afternoon",
        .homeGreetingEvening: "Good evening",
        .homeEditorialHeadline: "What would you like to try on today?",
        .homeHeroCTATitle: "Try Something On",
        .homeHeroCTASubtitle: "Select your portrait and garment for an instant studio fitting",
        .homeContinueSessionTitle: "Resume Fitting Session",
        .homeContinueSessionSubtitle: "Return immediately to your active portrait and selected piece",
        .homeCuratedSectionTitle: "Curated Editorial Pieces",
        .homeCuratedSectionSubtitle: "Architectural silhouettes & natural fibers",
        .homeRecentSectionTitle: "Recently Tried",
        .homeQuickUploadPhoto: "Select Photo",
        .homeBrowseGarments: "Catalog",
        .homeViewAll: "View All",

        .photoSetupTitle: "Portrait Selection",
        .photoSetupSubtitle: "For the most natural drape, choose an evenly lit portrait facing forward",
        .photoCaptureCamera: "Capture with Camera",
        .photoChooseLibrary: "Choose from Library",
        .photoSavedPortraits: "Saved Portraits",
        .photoPoseGuideTitle: "Posture & Lighting Guide",
        .photoPoseGuideTipStandStraight: "Stand naturally facing the lens with arms slightly clear of your torso.",
        .photoPoseGuideTipLighting: "Prefer soft, even daylight without harsh shadows across the shoulders.",
        .photoPoseGuideTipFittedClothing: "Simple, non-bulky clothing allows the most accurate silhouette alignment.",
        .photoQualityAnalyzing: "Analyzing posture and studio lighting...",
        .photoQualityExcellent: "Optimal framing and lighting detected",
        .photoQualityGood: "Ready for virtual fitting",
        .photoQualityNeedsLight: "Lighting is slightly dim, but usable",
        .photoQualityAdjustFraming: "Ensure shoulders and waist are clearly visible inside the frame",
        .photoCameraPermissionTitle: "Camera Access Required",
        .photoCameraPermissionMessage: "Enable camera access in Settings to capture a new portrait, or select an existing photo from your library.",
        .photoOpenSettings: "Open Settings",
        .photoUseSelected: "Use Selected Portrait",
        .photoDeletePortrait: "Delete Photo",
        .photoReplacePortrait: "Replace Photo",
        .photoSamplePortraitLabel: "Atelier Model",

        .exploreTitle: "Garment Collection",
        .exploreSubtitle: "Browse by category or upload your own garment image",
        .exploreSearchPlaceholder: "Search piece, fabric, or shade...",
        .exploreUploadGarment: "Upload Garment",
        .exploreFavoritesOnly: "Favorites",
        .exploreEmptyStateTitle: "No Matching Pieces",
        .exploreEmptyStateMessage: "Try adjusting your search or resetting the category filter.",
        .exploreSelectForTryOn: "Try On in Studio",
        .exploreInspectGarment: "Fabric & Cut Specifications",
        .exploreFabricLabel: "Composition",
        .exploreFitProfileLabel: "Cut / Silhouette",
        .exploreDrapeNotesLabel: "Drape Behavior",
        .exploreColorwayLabel: "Colorway",

        .categoryAll: "All",
        .categoryTops: "Tops",
        .categoryShirts: "Shirts",
        .categoryJackets: "Jackets",
        .categoryDresses: "Dresses",
        .categoryPants: "Pants",
        .categorySkirts: "Skirts",
        .categoryOutfits: "Complete Outfits",

        .studioTitle: "Fitting Studio",
        .studioSubtitle: "Slide the atelier curtain to compare original and fitted look",
        .studioSelectPhotoPrompt: "Select Portrait",
        .studioSelectGarmentPrompt: "Select Garment",
        .studioGenerateCTA: "Generate Try-On",
        .studioRegenerateCTA: "Regenerate Fit",
        .studioSplitCurtainHint: "Drag divider horizontally to compare Before & After",
        .studioLoupeHint: "Press and hold on canvas to inspect fabric weave with the loupe",
        .studioOriginalBadge: "ORIGINAL",
        .studioTryOnBadge: "TRYON ATELIER",
        .studioChangePhoto: "Portrait",
        .studioChangeGarment: "Garment",
        .studioResetZoom: "Reset 1×",
        .studioCompareCurtain: "Split Curtain",
        .studioInspectLoupe: "Precision Loupe",

        .progressHeaderTitle: "Atelier Synthesis in Progress",
        .progressSubtitle: "Aligning garment drape, lighting, and natural body proportions",
        .progressStagePose: "Human Pose Estimation",
        .progressStageSegmentation: "Silhouette & Boundary Segmentation",
        .progressStageAlignment: "Garment Drape Alignment",
        .progressStageSynthesis: "High-Fidelity Texture Synthesis",
        .progressStageValidation: "Lighting & Edge Validation",
        .progressElapsedLabel: "Elapsed",
        .progressBackgroundHint: "You may continue browsing the catalog while we finish your look.",
        .progressContinueBrowsing: "Continue Browsing Catalog",
        .progressCancelJob: "Cancel",
        .progressBannerRunning: "Synthesizing virtual try-on...",
        .progressBannerReady: "Your fitting is ready! Tap to reveal",

        .resultTitle: "Atelier Reveal",
        .resultSubtitle: "High-resolution personalized garment preview",
        .resultBeforeLabel: "Before",
        .resultAfterLabel: "After",
        .resultSaveToWardrobe: "Save to Wardrobe",
        .resultSavedConfirmation: "Saved to Wardrobe",
        .resultSaveToPhotos: "Save to Photos",
        .resultSavedToPhotosConfirmation: "Saved to Photos Library",
        .resultShareLook: "Share Look",
        .resultTryAnotherGarment: "Try Another Garment",
        .resultFitDisclaimerTitle: "Visual Drape Note",
        .resultFitDisclaimerBody: "This preview illustrates visual silhouette, colorway, and fabric drape; it does not replace physical garment sizing measurements.",
        .resultGarmentDetailsHeader: "Fitted Garment Specification",

        .wardrobeTitle: "Private Wardrobe",
        .wardrobeSubtitle: "Saved try-on results, favorite garments, and portraits",
        .wardrobeTabLooks: "Saved Looks",
        .wardrobeTabFavorites: "Favorites",
        .wardrobeTabOutfits: "Outfits",
        .wardrobeTabPortraits: "Portraits",
        .wardrobeEmptyLooksTitle: "No Saved Looks Yet",
        .wardrobeEmptyLooksBody: "Generate a virtual try-on in the Studio and save your favorite combinations here.",
        .wardrobeEmptyFavoritesTitle: "No Favorite Garments",
        .wardrobeEmptyFavoritesBody: "Bookmark pieces in the catalog to keep them at your fingertips.",
        .wardrobeDeleteLook: "Delete Look",
        .wardrobeReopenInStudio: "Open in Studio",
        .wardrobeCreateOutfit: "Build Outfit",

        .profileTitle: "Profile & Privacy",
        .profileSubtitle: "Account, localization, appearance, and strict photo governance",
        .profileGuestBadge: "Guest Session — On-Device Storage",
        .profileSignedInBadge: "Verified Atelier Member",
        .profileSignInApple: "Continue with Apple",
        .profileSignInGoogle: "Continue with Google",
        .profileSignInEmail: "Continue with Email",
        .profileSignOut: "Sign Out",
        .profileLanguageSection: "Language",
        .profileAppearanceSection: "Appearance",
        .profileAppearanceSystem: "System",
        .profileAppearanceLight: "Light",
        .profileAppearanceDark: "Dark",
        .profilePrivacySection: "Privacy & Photo Protection",
        .profilePrivacyZeroTrainingTitle: "Zero AI Training Guarantee",
        .profilePrivacyZeroTrainingBody: "Your personal photos are processed strictly for your active fitting session and are never used to train external AI models.",
        .profileAutoDeleteSection: "Portrait Retention Policy",
        .profileAutoDelete24h: "Auto-Delete After 24h",
        .profileAutoDelete30d: "Auto-Delete After 30d",
        .profileAutoDeleteManual: "Manual Deletion Only",
        .profileDeleteAllPhotos: "Delete All Uploaded Portraits",
        .profileDeleteAccount: "Permanently Delete Account & Data",
        .profileDeleteAccountConfirm: "All portraits and wardrobe data have been erased",
        .profileIntegrationSection: "Atelier Engine & Integration",
        .profileBackendStatus: "Backend Endpoint",
        .profileAIProviderMode: "Synthesis Pipeline",

        .actionCancel: "Cancel",
        .actionDone: "Done",
        .actionClose: "Close",
        .actionRetry: "Retry",
        .actionDelete: "Delete"
    ]

    // MARK: - Complete Turkish (TR) Dictionary

    private static let trStrings: [L10nKey: String] = [
        .appTitle: "TRYON",
        .appTagline: "Özel Dijital Deneme Kabininiz",
        .quietLuxurySubtitle: "Sessiz Lüks • Hassas Sanal Giyim Atölyesi",

        .tabHome: "Atölye",
        .tabExplore: "Keşfet",
        .tabStudio: "Dene",
        .tabWardrobe: "Gardırop",
        .tabProfile: "Profil",

        .onboardingSkip: "Atla",
        .onboardingContinue: "Devam Et",
        .onboardingStartStudio: "Atölyeye Gir",
        .onboardingContinueAsGuest: "Misafir Olarak Keşfet (Kayıtsız)",
        .onboardingStep1Title: "01. Fotoğrafınızı ekleyin",
        .onboardingStep1Body: "Kamerayla çekin veya galeriden aydınlık bir boy ya da üst beden portresi seçin.",
        .onboardingStep2Title: "02. Kıyafeti seçin",
        .onboardingStep2Body: "Seçkin koleksiyona göz atın veya kendi kıyafet fotoğrafınızı galeriden yükleyin.",
        .onboardingStep3Title: "03. Üzerinizde görün",
        .onboardingStep3Body: "Kumaş dokusunu, dökümünü ve ışığı bölünmüş perde karşılaştırmasıyla üzerinizde inceleyin.",

        .homeGreetingMorning: "Günaydın",
        .homeGreetingAfternoon: "Tünaydın",
        .homeGreetingEvening: "İyi akşamlar",
        .homeEditorialHeadline: "Bugün üzerinizde ne denemek istersiniz?",
        .homeHeroCTATitle: "Bir Kıyafet Dene",
        .homeHeroCTASubtitle: "Portrenizi ve kıyafeti seçerek anında sanal prova yapın",
        .homeContinueSessionTitle: "Son Provaya Devam Et",
        .homeContinueSessionSubtitle: "Son seçilen portre ve kıyafete tek dokunuşla dönün",
        .homeCuratedSectionTitle: "Atölye Seçkisi",
        .homeCuratedSectionSubtitle: "Mimari silüetler ve doğal dokular",
        .homeRecentSectionTitle: "Son Denenenler",
        .homeQuickUploadPhoto: "Fotoğraf Seç",
        .homeBrowseGarments: "Katalog",
        .homeViewAll: "Tümü",

        .photoSetupTitle: "Portre Seçimi",
        .photoSetupSubtitle: "En doğal duruş için dengeli ışıkta, karşıdan çekilmiş bir fotoğraf seçin",
        .photoCaptureCamera: "Kamerayla Çek",
        .photoChooseLibrary: "Galeriden Seç",
        .photoSavedPortraits: "Kayıtlı Portreler",
        .photoPoseGuideTitle: "Duruş ve Işık Rehberi",
        .photoPoseGuideTipStandStraight: "Kameraya düz bakın, kollarınız gövdenizden hafifçe ayrı olsun.",
        .photoPoseGuideTipLighting: "Yüz ve omuzlarda sert gölge bırakmayan doğal gün ışığını tercih edin.",
        .photoPoseGuideTipFittedClothing: "Vücut hatlarını gizlemeyen sade kıyafetler en doğru sonucu verir.",
        .photoQualityAnalyzing: "Duruş ve ışık kalitesi inceleniyor...",
        .photoQualityExcellent: "Kusursuz kadraj ve ışık algılandı",
        .photoQualityGood: "Sanal prova için uygun",
        .photoQualityNeedsLight: "Işık biraz loş ancak kullanılabilir",
        .photoQualityAdjustFraming: "Lütfen omuz ve bel hattının kadrajda net göründüğünden emin olun",
        .photoCameraPermissionTitle: "Kamera İzni Gerekli",
        .photoCameraPermissionMessage: "Yeni fotoğraf çekmek için Ayarlar'dan kamera iznini açın veya galeriden seçim yapın.",
        .photoOpenSettings: "Ayarları Aç",
        .photoUseSelected: "Seçili Portreyi Kullan",
        .photoDeletePortrait: "Fotoğrafı Sil",
        .photoReplacePortrait: "Fotoğrafı Değiştir",
        .photoSamplePortraitLabel: "Atölye Modeli",

        .exploreTitle: "Kıyafet Koleksiyonu",
        .exploreSubtitle: "Kategoriye göre inceleyin veya kendi kıyafet görselinizi yükleyin",
        .exploreSearchPlaceholder: "Parça, kumaş veya renk ara...",
        .exploreUploadGarment: "Kıyafet Yükle",
        .exploreFavoritesOnly: "Favoriler",
        .exploreEmptyStateTitle: "Eşleşen Parça Bulunamadı",
        .exploreEmptyStateMessage: "Arama terimini değiştirin veya kategori filtresini sıfırlayın.",
        .exploreSelectForTryOn: "Stüdyoda Dene",
        .exploreInspectGarment: "Kumaş ve Kalıp Detayları",
        .exploreFabricLabel: "Kumaş İçeriği",
        .exploreFitProfileLabel: "Kalıp / Silüet",
        .exploreDrapeNotesLabel: "Döküm Özelliği",
        .exploreColorwayLabel: "Renk Tonu",

        .categoryAll: "Tümü",
        .categoryTops: "Üst Giyim",
        .categoryShirts: "Gömlekler",
        .categoryJackets: "Ceketler",
        .categoryDresses: "Elbiseler",
        .categoryPants: "Pantolonlar",
        .categorySkirts: "Etekler",
        .categoryOutfits: "Tam Kombinler",

        .studioTitle: "Prova Stüdyosu",
        .studioSubtitle: "Önce ve sonrayı karşılaştırmak için perdeyi kaydırın",
        .studioSelectPhotoPrompt: "Portre Seç",
        .studioSelectGarmentPrompt: "Kıyafet Seç",
        .studioGenerateCTA: "Üzerimde Göster",
        .studioRegenerateCTA: "Yeniden Oluştur",
        .studioSplitCurtainHint: "Karşılaştırmak için çizgiyi sola-sağa kaydırın",
        .studioLoupeHint: "Kumaş dokusunu büyüteçle incelemek için basılı tutun",
        .studioOriginalBadge: "ORİJİNAL",
        .studioTryOnBadge: "TRYON ATÖLYE",
        .studioChangePhoto: "Portre",
        .studioChangeGarment: "Kıyafet",
        .studioResetZoom: "1× Ölçek",
        .studioCompareCurtain: "Bölünmüş Perde",
        .studioInspectLoupe: "Hassas Büyüteç",

        .progressHeaderTitle: "Atölye Sentezi Sürüyor",
        .progressSubtitle: "Vücut hatları ve kumaş dökümü yüksek hassasiyetle uyumlandırılıyor",
        .progressStagePose: "Vücut Duruşu Analizi",
        .progressStageSegmentation: "Silüet ve Kontur Ayrıştırma",
        .progressStageAlignment: "Kıyafet Kalıbı Hizalama",
        .progressStageSynthesis: "Yüksek Çözünürlüklü Doku Sentezi",
        .progressStageValidation: "Işık ve Kenar Doğrulaması",
        .progressElapsedLabel: "Geçen süre",
        .progressBackgroundHint: "İşlem sürerken kataloğu gezmeye devam edebilirsiniz — hazır olduğunda bildirim alırsınız.",
        .progressContinueBrowsing: "Kataloğu Gezmeye Devam Et",
        .progressCancelJob: "İptal Et",
        .progressBannerRunning: "Sanal prova hazırlanıyor...",
        .progressBannerReady: "Görünümünüz hazır! İncelemek için dokunun",

        .resultTitle: "Atölye Sonucu",
        .resultSubtitle: "Yüksek çözünürlüklü kişisel görünümünüz",
        .resultBeforeLabel: "Önce",
        .resultAfterLabel: "Sonra",
        .resultSaveToWardrobe: "Gardıroba Kaydet",
        .resultSavedConfirmation: "Gardıroba kaydedildi",
        .resultSaveToPhotos: "Fotoğraflara Kaydet",
        .resultSavedToPhotosConfirmation: "Galeriye kaydedildi",
        .resultShareLook: "Görünümü Paylaş",
        .resultTryAnotherGarment: "Başka Kıyafet Dene",
        .resultFitDisclaimerTitle: "Görsel Uyum Notu",
        .resultFitDisclaimerBody: "Bu önizleme kıyafetin duruşunu, rengini ve kumaş dökümünü görselleştirir; fiziksel beden tablosunun yerini tutmaz.",
        .resultGarmentDetailsHeader: "Denenen Kıyafet Bilgisi",

        .wardrobeTitle: "Kişisel Gardırop",
        .wardrobeSubtitle: "Kaydedilen görünümler, favori parçalar ve portreleriniz",
        .wardrobeTabLooks: "Görünümler",
        .wardrobeTabFavorites: "Favoriler",
        .wardrobeTabOutfits: "Kombinler",
        .wardrobeTabPortraits: "Portreler",
        .wardrobeEmptyLooksTitle: "Henüz Kayıtlı Görünüm Yok",
        .wardrobeEmptyLooksBody: "Stüdyoda bir kıyafet deneyin ve beğendiğiniz sonuçları buraya kaydedin.",
        .wardrobeEmptyFavoritesTitle: "Favori Parça Yok",
        .wardrobeEmptyFavoritesBody: "Katalogdaki kıyafetleri kalp ikonuna dokunarak buraya ekleyin.",
        .wardrobeDeleteLook: "Görünümü Sil",
        .wardrobeReopenInStudio: "Stüdyoda Aç",
        .wardrobeCreateOutfit: "Kombin Oluştur",

        .profileTitle: "Profil ve Gizlilik",
        .profileSubtitle: "Hesap, dil, görünüm ve fotoğraf gizliliği yönetimi",
        .profileGuestBadge: "Misafir Modu — Cihaz İçi Depolama",
        .profileSignedInBadge: "Doğrulanmış Atölye Üyesi",
        .profileSignInApple: "Apple ile Devam Et",
        .profileSignInGoogle: "Google ile Devam Et",
        .profileSignInEmail: "E-posta ile Devam Et",
        .profileSignOut: "Çıkış Yap",
        .profileLanguageSection: "Uygulama Dili",
        .profileAppearanceSection: "Görünüm Modu",
        .profileAppearanceSystem: "Sistem",
        .profileAppearanceLight: "Açık",
        .profileAppearanceDark: "Koyu",
        .profilePrivacySection: "Gizlilik ve Fotoğraf Güvenliği",
        .profilePrivacyZeroTrainingTitle: "Sıfır Yapay Zeka Eğitimi Garantisi",
        .profilePrivacyZeroTrainingBody: "Kişisel fotoğraflarınız yalnızca aktif sanal prova işleminiz için kullanılır ve hiçbir zaman dış yapay zeka modellerini eğitmek için kullanılmaz.",
        .profileAutoDeleteSection: "Portre Saklama Süresi",
        .profileAutoDelete24h: "24 Saat Sonra Sil",
        .profileAutoDelete30d: "30 Gün Sonra Sil",
        .profileAutoDeleteManual: "Yalnızca Ben Sildiğimde",
        .profileDeleteAllPhotos: "Yüklenen Tüm Fotoğrafları Sil",
        .profileDeleteAccount: "Hesabı ve Tüm Verileri Kalıcı Olarak Sil",
        .profileDeleteAccountConfirm: "Tüm fotoğraflar ve gardırop verileri silindi",
        .profileIntegrationSection: "Atölye Motoru ve Entegrasyon",
        .profileBackendStatus: "Sunucu Bağlantısı",
        .profileAIProviderMode: "Sentez Motoru",

        .actionCancel: "İptal",
        .actionDone: "Tamam",
        .actionClose: "Kapat",
        .actionRetry: "Tekrar Dene",
        .actionDelete: "Sil"
    ]

    // MARK: - Complete Russian (RU) Dictionary

    private static let ruStrings: [L10nKey: String] = [
        .appTitle: "TRYON",
        .appTagline: "Ваша Персональная Цифровая Примерочная",
        .quietLuxurySubtitle: "Тихая Роскошь • Точное Виртуальное Ателье",

        .tabHome: "Ателье",
        .tabExplore: "Каталог",
        .tabStudio: "Примерка",
        .tabWardrobe: "Гардероб",
        .tabProfile: "Профиль",

        .onboardingSkip: "Пропустить",
        .onboardingContinue: "Далее",
        .onboardingStartStudio: "Войти в Ателье",
        .onboardingContinueAsGuest: "Продолжить как гость (без регистрации)",
        .onboardingStep1Title: "01. Добавьте ваше фото",
        .onboardingStep1Body: "Сделайте снимок камерой или выберите хорошо освещённый портрет из галереи.",
        .onboardingStep2Title: "02. Выберите одежду",
        .onboardingStep2Body: "Выберите вещь из кураторской коллекции или загрузите фото любой одежды.",
        .onboardingStep3Title: "03. Увидьте образ на себе",
        .onboardingStep3Body: "Оцените посадку, драпировку ткани и освещение с помощью интерактивной шторки сравнения.",

        .homeGreetingMorning: "Доброе утро",
        .homeGreetingAfternoon: "Добрый день",
        .homeGreetingEvening: "Добрый вечер",
        .homeEditorialHeadline: "Что вы хотите примерить сегодня?",
        .homeHeroCTATitle: "Примерить Образ",
        .homeHeroCTASubtitle: "Выберите портрет и предмет одежды для мгновенной примерки",
        .homeContinueSessionTitle: "Продолжить Примерку",
        .homeContinueSessionSubtitle: "Вернуться к последнему выбранному портрету и образу",
        .homeCuratedSectionTitle: "Выбор Ателье",
        .homeCuratedSectionSubtitle: "Архитектурный крой и натуральные ткани",
        .homeRecentSectionTitle: "Недавние Примерки",
        .homeQuickUploadPhoto: "Выбрать фото",
        .homeBrowseGarments: "Каталог",
        .homeViewAll: "Все",

        .photoSetupTitle: "Выбор Портрета",
        .photoSetupSubtitle: "Для максимально естественной посадки выберите ровный портрет при мягком свете",
        .photoCaptureCamera: "Снять на Камеру",
        .photoChooseLibrary: "Выбрать из Галереи",
        .photoSavedPortraits: "Сохранённые Портреты",
        .photoPoseGuideTitle: "Рекомендации по Позе и Свету",
        .photoPoseGuideTipStandStraight: "Встаньте прямо перед камерой, слегка отведя руки от корпуса.",
        .photoPoseGuideTipLighting: "Выбирайте мягкий дневной свет без резких теней на плечах.",
        .photoPoseGuideTipFittedClothing: "Спокойная одежда по фигуре обеспечивает самую точную посадку.",
        .photoQualityAnalyzing: "Проверка позы и освещения...",
        .photoQualityExcellent: "Отличное кадрирование и освещение",
        .photoQualityGood: "Подходит для виртуальной примерки",
        .photoQualityNeedsLight: "Освещение немного тусклое, но допустимое",
        .photoQualityAdjustFraming: "Убедитесь, что плечи и линия талии полностью видны в кадре",
        .photoCameraPermissionTitle: "Требуется Доступ к Камере",
        .photoCameraPermissionMessage: "Разрешите доступ к камере в Настройках для съёмки портрета или выберите готовое фото из галереи.",
        .photoOpenSettings: "Открыть Настройки",
        .photoUseSelected: "Использовать Портрет",
        .photoDeletePortrait: "Удалить Фото",
        .photoReplacePortrait: "Заменить Фото",
        .photoSamplePortraitLabel: "Модель Ателье",

        .exploreTitle: "Коллекция Одежды",
        .exploreSubtitle: "Выбирайте по категориям или загрузите собственное фото одежды",
        .exploreSearchPlaceholder: "Поиск по названию, ткани или цвету...",
        .exploreUploadGarment: "Загрузить Одежду",
        .exploreFavoritesOnly: "Избранное",
        .exploreEmptyStateTitle: "Ничего не Найдено",
        .exploreEmptyStateMessage: "Попробуйте изменить запрос или сбросить фильтр категорий.",
        .exploreSelectForTryOn: "Примерить в Студии",
        .exploreInspectGarment: "Состав и Крой",
        .exploreFabricLabel: "Состав Ткани",
        .exploreFitProfileLabel: "Силуэт / Посадка",
        .exploreDrapeNotesLabel: "Драпировка",
        .exploreColorwayLabel: "Оттенок",

        .categoryAll: "Все",
        .categoryTops: "Топы",
        .categoryShirts: "Рубашки",
        .categoryJackets: "Жакеты",
        .categoryDresses: "Платья",
        .categoryPants: "Брюки",
        .categorySkirts: "Юбки",
        .categoryOutfits: "Полные Образы",

        .studioTitle: "Студия Примерки",
        .studioSubtitle: "Двигайте шторку для сравнения оригинала и результата",
        .studioSelectPhotoPrompt: "Выбрать Портрет",
        .studioSelectGarmentPrompt: "Выбрать Одежду",
        .studioGenerateCTA: "Создать Примерку",
        .studioRegenerateCTA: "Обновить Примерку",
        .studioSplitCurtainHint: "Потяните разделитель влево или вправо для сравнения",
        .studioLoupeHint: "Удерживайте палец на холсте для осмотра текстуры ткани под лупой",
        .studioOriginalBadge: "ОРИГИНАЛ",
        .studioTryOnBadge: "TRYON АТЕЛЬЕ",
        .studioChangePhoto: "Портрет",
        .studioChangeGarment: "Одежда",
        .studioResetZoom: "Масштаб 1×",
        .studioCompareCurtain: "Шторка",
        .studioInspectLoupe: "Точная Лупа",

        .progressHeaderTitle: "Синтез Образа в Ателье",
        .progressSubtitle: "Совмещение силуэта, драпировки ткани и студийного света",
        .progressStagePose: "Анализ Позы и Пропорций",
        .progressStageSegmentation: "Сегментация Контура Фигуры",
        .progressStageAlignment: "Геометрическая Посадка Одежды",
        .progressStageSynthesis: "Высокоточный Синтез Текстуры",
        .progressStageValidation: "Проверка Света и Границ",
        .progressElapsedLabel: "Прошло",
        .progressBackgroundHint: "Вы можете продолжить просмотр каталога — мы уведомим, когда образ будет готов.",
        .progressContinueBrowsing: "Вернуться к Каталогу",
        .progressCancelJob: "Отменить",
        .progressBannerRunning: "Создаём виртуальную примерку...",
        .progressBannerReady: "Ваш образ готов! Нажмите для просмотра",

        .resultTitle: "Результат Примерки",
        .resultSubtitle: "Персональная визуализация высокого разрешения",
        .resultBeforeLabel: "До",
        .resultAfterLabel: "После",
        .resultSaveToWardrobe: "Сохранить в Гардероб",
        .resultSavedConfirmation: "Сохранено в Гардероб",
        .resultSaveToPhotos: "Сохранить в Фото",
        .resultSavedToPhotosConfirmation: "Сохранено в Фотоплёнку",
        .resultShareLook: "Поделиться Образом",
        .resultTryAnotherGarment: "Примерить Другую Вещь",
        .resultFitDisclaimerTitle: "Примечание о Посадке",
        .resultFitDisclaimerBody: "Визуализация передаёт силуэт, оттенок и драпировку ткани, но не заменяет таблицу физических обмеров.",
        .resultGarmentDetailsHeader: "Характеристики Изделия",

        .wardrobeTitle: "Личный Гардероб",
        .wardrobeSubtitle: "Сохранённые образы, избранные вещи и ваши портреты",
        .wardrobeTabLooks: "Образы",
        .wardrobeTabFavorites: "Избранное",
        .wardrobeTabOutfits: "Капсулы",
        .wardrobeTabPortraits: "Портреты",
        .wardrobeEmptyLooksTitle: "Сохранённых Образов Пока Нет",
        .wardrobeEmptyLooksBody: "Создайте виртуальную примерку в Студии и сохраните понравившиеся результаты здесь.",
        .wardrobeEmptyFavoritesTitle: "Нет Избранных Вещей",
        .wardrobeEmptyFavoritesBody: "Отмечайте понравившиеся вещи в каталоге значком сердца.",
        .wardrobeDeleteLook: "Удалить Образ",
        .wardrobeReopenInStudio: "Открыть в Студии",
        .wardrobeCreateOutfit: "Собрать Капсулу",

        .profileTitle: "Профиль и Конфиденциальность",
        .profileSubtitle: "Аккаунт, язык, тема оформления и защита личных фото",
        .profileGuestBadge: "Гостевой Режим — Хранение на Устройстве",
        .profileSignedInBadge: "Подтверждённый Профиль Ателье",
        .profileSignInApple: "Войти через Apple",
        .profileSignInGoogle: "Войти через Google",
        .profileSignInEmail: "Войти по Email",
        .profileSignOut: "Выйти",
        .profileLanguageSection: "Язык Приложения",
        .profileAppearanceSection: "Оформление",
        .profileAppearanceSystem: "Системное",
        .profileAppearanceLight: "Светлое",
        .profileAppearanceDark: "Тёмное",
        .profilePrivacySection: "Приватность и Защита Фотографий",
        .profilePrivacyZeroTrainingTitle: "Гарантия Неиспользования для Обучения ИИ",
        .profilePrivacyZeroTrainingBody: "Ваши личные портреты обрабатываются исключительно для текущей примерки и никогда не используются для обучения внешних ИИ-моделей.",
        .profileAutoDeleteSection: "Хранение Портретов",
        .profileAutoDelete24h: "Удалять через 24 часа",
        .profileAutoDelete30d: "Удалять через 30 дней",
        .profileAutoDeleteManual: "Только вручную",
        .profileDeleteAllPhotos: "Удалить Все Загруженные Фото",
        .profileDeleteAccount: "Навсегда Удалить Аккаунт и Данные",
        .profileDeleteAccountConfirm: "Все фотографии и данные гардероба удалены",
        .profileIntegrationSection: "Движок Ателье и Интеграция",
        .profileBackendStatus: "Сервер API",
        .profileAIProviderMode: "Конвейер Синтеза",

        .actionCancel: "Отмена",
        .actionDone: "Готово",
        .actionClose: "Закрыть",
        .actionRetry: "Повторить",
        .actionDelete: "Удалить"
    ]
}
