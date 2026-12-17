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
    case tabSupport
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

    // Onboarding Extended
    case onboardingSlide1Line1
    case onboardingSlide1Line2
    case onboardingSlide2Eyebrow
    case onboardingSlide2Line1
    case onboardingSlide2Line2
    case onboardingSlide3Eyebrow

    // Home Extended
    case homeEyebrow
    case homeHeroLine1
    case homeHeroLine2
    case homeStartCTA
    case homePartnersTitle
    case homeMarqueePhrase

    // Auth
    case authSignInTab
    case authSignUpTab
    case authSignInSubtitle
    case authSignUpSubtitle
    case authForgotSubtitle
    case authFullNameLabel
    case authFullNamePlaceholder
    case authEmailLabel
    case authPasswordLabel
    case authForgotPassword
    case authPleaseWait
    case authCreateAccount
    case authSendResetLink
    case authOrDivider
    case authBackToSignIn
    case authErrorEmptyFields
    case authErrorInvalidSignUp
    case authResetLinkSent

    // Explore & Photo Extended
    case exploreUploadSubtitle
    case exploreEmptyPrompt
    case exploreSelectButton
    case exploreSelectedButton
    case photoEmptyPrompt
    case photoPrivacyNote

    // Studio Extended
    case studioHeaderTitle
    case studioHeaderSubtitle
    case studioSlotModel
    case studioSlotGarment
    case studioSlotAdd
    case studioResultBadge
    case studioPreviewBadge
    case studioTapToZoom
    case studioSaveShort
    case studioSavedShort
    case studioSelectPromptHint
    case studioStartTryOnCTA
    case studioSourceSubtitle
    case studioSourceCatalogTitle
    case studioSourceCatalogDesc
    case studioSourceCameraTitle
    case studioSourceCameraDesc
    case studioSourceGalleryTitle
    case studioSourceGalleryDesc
    case studioErrorSelectGarment
    case studioErrorNoPortrait
    case studioErrorNoGarmentImage

    // Profile Extended
    case profileAccountSubtitle
    case profileMemberBadge
    case profileAdminBadge
    case profilePlansButton
    case profileAvatarPickerTitle
    case profileModelPhotoTitle
    case profileChangeButton
    case profileAutoDeleteTitle
    case profileAutoDeleteDesc
    case profileClearDataButton
    case profileSecurityFooter

    // Subscription Plans & Payments
    case planFreeTitle
    case planWeeklyTitle
    case planMonthlyTitle
    case planYearlyTitle
    case planPeriodFree
    case planPeriodWeekly
    case planPeriodMonthly
    case planPeriodYearly
    case planBadgePopular
    case planBadgeBestValue
    case planFreeSubtitle
    case planWeeklySubtitle
    case planMonthlySubtitle
    case planYearlySubtitle
    case plansFreeRemainingSuffix
    case plansUnlimitedActive
    case plansVerifyPayment
    case plansPaymentMethodHint
    case plansCreditsExhaustedEyebrow
    case plansUnlimitedEyebrow
    case plansHeadlineLine1
    case plansHeadlineLine2
    case plansCurrentLabel
    case plansUnlimitedBadge
    case plansBenefit1
    case plansBenefit2
    case plansBenefit3
    case plansBenefit4
    case plansPaymentInitFailed
    case plansPaymentVerified
    case plansPaymentPending

    // Notifications
    case notificationsTitle
    case notificationsSubtitle
    case notificationsMarkRead
    case notificationsEmpty

    // Live Support Chat
    case supportTitle
    case supportSubtitle
    case supportNewTicket
    case supportMyTickets
    case supportEmptyTitle
    case supportEmptyBody
    case supportStatusOpen
    case supportStatusResolved
    case supportLiveSubtitle
    case supportSenderYou
    case supportSenderAdmin
    case supportInputPlaceholder
    case supportCreateTicketTitle
    case supportSubjectLabel
    case supportSubjectPlaceholder
    case supportMessageLabel
    case supportMessagePlaceholder
    case supportSendButton

    // Admin Panel
    case adminPanelTitle
    case adminPanelSubtitle
    case adminTabUsers
    case adminTabTickets
    case adminTabNotifications
    case adminTabBranding
    case adminUsersHeader
    case adminPlanLabel
    case adminCreditsLabel
    case adminEditButton
    case adminPaymentsHeader
    case adminNoPayments
    case adminSaveButton
    case adminReopenTicket
    case adminResolveTicket
    case adminReplyPlaceholder
    case adminSendNotifHeader
    case adminNotifTitleLabel
    case adminNotifBodyLabel
    case adminNotifTargetUserLabel
    case adminNotifBroadcastHint
    case adminNotifTargetTabLabel
    case adminSendNotifButton
    case adminNotificationSent
    case adminBrandingAssetsHeader
    case adminAppLogoLabel
    case adminAndroidIconLabel
    case adminIosIconLabel
    case adminAssetDefault
    case adminAssetUploaded
    case adminUploadButton
    case adminPricingHeader
    case adminDefaultFreeCreditsLabel
    case adminSaveConfigButton
    case adminSavedSuccess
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
        .tabSupport: "Dəstək",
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
        .profileIntegrationSection: "Tətbiq Ayarları",
        .profileBackendStatus: "Server Bağlantısı",
        .profileAIProviderMode: "Geyim Sintezi",

        .actionCancel: "Ləğv et",
        .actionDone: "Hazır",
        .actionClose: "Bağla",
        .actionRetry: "Yenidən cəhd et",
        .actionDelete: "Sil",

        .onboardingSlide1Line1: "Öz şəklinizi",
        .onboardingSlide1Line2: "yükləyin.",
        .onboardingSlide2Eyebrow: "İSTƏNİLƏN GEYİMİ SEÇİN",
        .onboardingSlide2Line1: "İstənilən kombini",
        .onboardingSlide2Line2: "sınayın.",
        .onboardingSlide3Eyebrow: "VİRTUAL GEYİM SİNTEZİ",

        .homeEyebrow: "RƏQƏMSAL GEYİM OTAĞINIZ",
        .homeHeroLine1: "Sizdə daha",
        .homeHeroLine2: "gözəl görünür.",
        .homeStartCTA: "Başla",
        .homePartnersTitle: "Tərəfdaşlar",
        .homeMarqueePhrase: "Yeni sevimli üslubunuzu kəşf edin   ✦   Virtual Atelye   ✦   ",

        .authSignInTab: "Daxil ol",
        .authSignUpTab: "Qeydiyyat",
        .authSignInSubtitle: "Şəxsi hesabınıza daxil olun",
        .authSignUpSubtitle: "Yeni alltryon hesabı yaradın",
        .authForgotSubtitle: "Şifrə bərpa linki üçün e-poçtunuzu yazın",
        .authFullNameLabel: "Ad və Soyad",
        .authFullNamePlaceholder: "Adınız Soyadınız",
        .authEmailLabel: "E-poçt ünvanı",
        .authPasswordLabel: "Şifrə",
        .authForgotPassword: "Şifrəni unutmusunuz?",
        .authPleaseWait: "Gözləyin...",
        .authCreateAccount: "Hesab yarat",
        .authSendResetLink: "Bərpa linki göndər",
        .authOrDivider: "və ya",
        .authBackToSignIn: "Giriş səhifəsinə qayıt",
        .authErrorEmptyFields: "Zəhmət olmasa e-poçt və şifrənizi daxil edin.",
        .authErrorInvalidSignUp: "Zəhmət olmasa bütün xanaları doldurun (şifrə minimum 6 simvol).",
        .authResetLinkSent: "Şifrə bərpa linki göndərildi",

        .exploreUploadSubtitle: "Qalereyadan yeni geyim şəkli əlavə edin",
        .exploreEmptyPrompt: "Heç bir geyim yoxdur.\nYuxarıdakı düymə ilə qalereyadan geyim əlavə edin.",
        .exploreSelectButton: "Geyimi seç",
        .exploreSelectedButton: "Seçildi",
        .photoEmptyPrompt: "Heç bir model şəkli yoxdur.\nYuxarıdakı düymə ilə qalereyadan şəklinizi əlavə edin.",
        .photoPrivacyNote: "Şəkilləriniz təhlükəsiz və məxfi şəkildə qorunur.",

        .studioHeaderTitle: "Virtual Geyim",
        .studioHeaderSubtitle: "Modelinizi və geyimləri seçin, nəticəni dərhal görün",
        .studioSlotModel: "Model",
        .studioSlotGarment: "Geyim",
        .studioSlotAdd: "+ Əlavə et",
        .studioResultBadge: "✦ ALLTRYON NƏTİCƏ",
        .studioPreviewBadge: "ÖNİZLƏMƏ",
        .studioTapToZoom: "Tam ekranda baxmaq üçün toxunun",
        .studioSaveShort: "Yadda Saxla",
        .studioSavedShort: "Saxlanıldı ✓",
        .studioSelectPromptHint: "Yuxarıdan geyim seçin və virtual geyimə başlayın ✦",
        .studioStartTryOnCTA: "Üzərimdə Göstər ✦",
        .studioSourceSubtitle: "Geyimi kataloqdan, kameradan və ya qalereyanızdan seçin:",
        .studioSourceCatalogTitle: "Kataloqdan Geyim Seç",
        .studioSourceCatalogDesc: "Kataloq bölməsindən geyim seçin",
        .studioSourceCameraTitle: "Kamera ilə Geyim Çək",
        .studioSourceCameraDesc: "Mağazada və ya qarderobunuzdakı geyimi anında çəkin",
        .studioSourceGalleryTitle: "Qalereyadan Şəkil Seç",
        .studioSourceGalleryDesc: "Telefon yaddaşındakı istənilən geyimi dərhal yükləyin",
        .studioErrorSelectGarment: "Zəhmət olmasa əvvəlcə ən azı 1 geyim seçin.",
        .studioErrorNoPortrait: "Model şəkli tapılmadı.",
        .studioErrorNoGarmentImage: "Seçilmiş geyimin şəkli tapılmadı.",

        .profileAccountSubtitle: "alltryon şəxsi hesabınız",
        .profileMemberBadge: "ÜZV",
        .profileAdminBadge: "ADMİN",
        .profilePlansButton: "Planlar",
        .profileAvatarPickerTitle: "Profil Şəkli Seçimi",
        .profileModelPhotoTitle: "Model və Sınaq Şəkli",
        .profileChangeButton: "Dəyiş",
        .profileAutoDeleteTitle: "Şəkillərin 24 saat sonra təmizlənməsi",
        .profileAutoDeleteDesc: "Aktiv edildikdə yüklənmiş şəkillər 24 saat sonra silinir",
        .profileClearDataButton: "Bütün şəxsi məlumatları sil",
        .profileSecurityFooter: "alltryon • Ucdan-uca qorunan məxfilik",

        .planFreeTitle: "Pulsuz Plan",
        .planWeeklyTitle: "Həftəlik Pro",
        .planMonthlyTitle: "Aylıq Pro",
        .planYearlyTitle: "İllik Pro",
        .planPeriodFree: "5 Sınaq",
        .planPeriodWeekly: "/ həftə",
        .planPeriodMonthly: "/ ay",
        .planPeriodYearly: "/ il",
        .planBadgePopular: "ƏN POPULYAR",
        .planBadgeBestValue: "ƏN SƏRFƏLİ",
        .planFreeSubtitle: "İlk qeydiyyatda pulsuz virtual geyim haqqı",
        .planWeeklySubtitle: "Limitsiz virtual geyim • Yüksək keyfiyyət",
        .planMonthlySubtitle: "Limitsiz virtual geyim • Sürətli emal • 3 Geyim",
        .planYearlySubtitle: "Bütün Premium imkanlar • Prioritet dəstək",
        .plansFreeRemainingSuffix: "pulsuz haqq qalıb",
        .plansUnlimitedActive: "Limitsiz virtual geyim aktivdir ✦",
        .plansVerifyPayment: "Ödənişi Yoxla",
        .plansPaymentMethodHint: "Apple Pay, Google Pay və bank kartları ilə təhlükəsiz ödəniş",
        .plansCreditsExhaustedEyebrow: "PULSUZ SINAQ HAQQINIZ BİTDİ",
        .plansUnlimitedEyebrow: "LİMİTSİZ VİRTUAL ATELYE",
        .plansHeadlineLine1: "Limitsiz üslubu",
        .plansHeadlineLine2: "kəşf edin.",
        .plansCurrentLabel: "Cari",
        .plansUnlimitedBadge: "Limitsiz ✦",
        .plansBenefit1: "Limitsiz yüksək keyfiyyətli virtual geyim",
        .plansBenefit2: "Eyni anda 3 geyim kombinasiyası",
        .plansBenefit3: "Ultra-HD keyfiyyət və şəxsi qarderob",
        .plansBenefit4: "İstənilən vaxt ləğv etmə imkanı",
        .plansPaymentInitFailed: "Ödəniş sessiyası başlana bilmədi.",
        .plansPaymentVerified: "Ödəniş təsdiqləndi! Planınız aktivləşdirildi.",
        .plansPaymentPending: "Ödəniş hələ təsdiqlənməyib. Ödənişi tamamladıqdan sonra yenidən yoxlayın.",

        .notificationsTitle: "Bildirişlər",
        .notificationsSubtitle: "alltryon yenilikləri və məlumatlar",
        .notificationsMarkRead: "Oxundu",
        .notificationsEmpty: "Heç bir yeni bildiriş yoxdur",

        .supportTitle: "Canlı Dəstək",
        .supportSubtitle: "Suallarınız üçün dəstək komandamıza yazın",
        .supportNewTicket: "Yeni Müraciət",
        .supportMyTickets: "Müraciətlərim",
        .supportEmptyTitle: "Hələ heç bir müraciət yoxdur",
        .supportEmptyBody: "Sualınız və ya köməyə ehtiyacınız varsa, yeni müraciət yaradın.",
        .supportStatusOpen: "AÇIQ",
        .supportStatusResolved: "HƏLL OLUNDU",
        .supportLiveSubtitle: "Dəstək komandası • Canlı",
        .supportSenderYou: "Siz",
        .supportSenderAdmin: "Dəstək",
        .supportInputPlaceholder: "Mesajınızı yazın...",
        .supportCreateTicketTitle: "Yeni Dəstək Müraciəti",
        .supportSubjectLabel: "Mövzu",
        .supportSubjectPlaceholder: "Məsələn: Abunəlik və ya ödəniş sualı",
        .supportMessageLabel: "Mesajınız",
        .supportMessagePlaceholder: "Sualınızı ətraflı yazın...",
        .supportSendButton: "Göndər",

        .adminPanelTitle: "Admin Panel",
        .adminPanelSubtitle: "İstifadəçilər, dəstək, bildirişlər və brendinq",
        .adminTabUsers: "İstifadəçilər",
        .adminTabTickets: "Dəstək",
        .adminTabNotifications: "Bildirişlər",
        .adminTabBranding: "Brendinq",
        .adminUsersHeader: "İstifadəçilər",
        .adminPlanLabel: "Plan",
        .adminCreditsLabel: "Kredit",
        .adminEditButton: "Düzəliş et",
        .adminPaymentsHeader: "Son Ödənişlər",
        .adminNoPayments: "Hələ ödəniş qeydi yoxdur",
        .adminSaveButton: "Yadda saxla",
        .adminReopenTicket: "Yenidən aç",
        .adminResolveTicket: "Həll et",
        .adminReplyPlaceholder: "Admin cavabını yazın...",
        .adminSendNotifHeader: "Bildiriş Göndər",
        .adminNotifTitleLabel: "Başlıq",
        .adminNotifBodyLabel: "Mətn",
        .adminNotifTargetUserLabel: "Hədəf İstifadəçi ID (istəyə bağlı)",
        .adminNotifBroadcastHint: "Hamıya göndərmək üçün boş buraxın",
        .adminNotifTargetTabLabel: "Açılacaq bölmə",
        .adminSendNotifButton: "Bildiriş Göndər",
        .adminNotificationSent: "Bildiriş uğurla göndərildi",
        .adminBrandingAssetsHeader: "Brend Şəkilləri",
        .adminAppLogoLabel: "Tətbiq Loqosu",
        .adminAndroidIconLabel: "Android İkonu",
        .adminIosIconLabel: "iOS İkonu",
        .adminAssetDefault: "Standart şəkil",
        .adminAssetUploaded: "Yüklənib ✓",
        .adminUploadButton: "Seç və Yüklə",
        .adminPricingHeader: "Qiymətlər və Kreditlər",
        .adminDefaultFreeCreditsLabel: "Başlanğıc Pulsuz Kredit",
        .adminSaveConfigButton: "Ayarları Yadda Saxla",
        .adminSavedSuccess: "Dəyişikliklər yadda saxlanıldı"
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
        .tabSupport: "Support",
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
        .profileIntegrationSection: "App Settings",
        .profileBackendStatus: "Connection Status",
        .profileAIProviderMode: "Fitting Mode",

        .actionCancel: "Cancel",
        .actionDone: "Done",
        .actionClose: "Close",
        .actionRetry: "Retry",
        .actionDelete: "Delete",

        .onboardingSlide1Line1: "Upload your",
        .onboardingSlide1Line2: "photo.",
        .onboardingSlide2Eyebrow: "CAPTURE ANY GARMENT",
        .onboardingSlide2Line1: "Choose any",
        .onboardingSlide2Line2: "outfit.",
        .onboardingSlide3Eyebrow: "VIRTUAL FITTING",

        .homeEyebrow: "YOUR DIGITAL FITTING ROOM",
        .homeHeroLine1: "Looks better",
        .homeHeroLine2: "on you.",
        .homeStartCTA: "Start",
        .homePartnersTitle: "Partners",
        .homeMarqueePhrase: "Discover your next favorite look   ✦   Virtual Atelier   ✦   ",

        .authSignInTab: "Sign In",
        .authSignUpTab: "Sign Up",
        .authSignInSubtitle: "Sign in to your personal account",
        .authSignUpSubtitle: "Create your new alltryon account",
        .authForgotSubtitle: "Enter your email to receive a reset link",
        .authFullNameLabel: "Full Name",
        .authFullNamePlaceholder: "Your full name",
        .authEmailLabel: "Email Address",
        .authPasswordLabel: "Password",
        .authForgotPassword: "Forgot password?",
        .authPleaseWait: "Please wait...",
        .authCreateAccount: "Create Account",
        .authSendResetLink: "Send Reset Link",
        .authOrDivider: "or",
        .authBackToSignIn: "Back to Sign In",
        .authErrorEmptyFields: "Please enter your email and password.",
        .authErrorInvalidSignUp: "Please fill all fields (password min. 6 characters).",
        .authResetLinkSent: "Password reset link sent",

        .exploreUploadSubtitle: "Add a new garment photo from your library",
        .exploreEmptyPrompt: "No garments yet.\nTap above to add a garment from your library.",
        .exploreSelectButton: "Select Garment",
        .exploreSelectedButton: "Selected",
        .photoEmptyPrompt: "No portraits yet.\nTap above to add a photo from your library or camera.",
        .photoPrivacyNote: "Your photos are stored securely and privately.",

        .studioHeaderTitle: "Try On",
        .studioHeaderSubtitle: "Select your portrait and garments for an instant look",
        .studioSlotModel: "Model",
        .studioSlotGarment: "Garment",
        .studioSlotAdd: "+ Add",
        .studioResultBadge: "✦ ALLTRYON RESULT",
        .studioPreviewBadge: "PREVIEW",
        .studioTapToZoom: "Tap to view fullscreen",
        .studioSaveShort: "Save",
        .studioSavedShort: "Saved ✓",
        .studioSelectPromptHint: "Select garments above and start your virtual try-on ✦",
        .studioStartTryOnCTA: "Start Virtual Try-On ✦",
        .studioSourceSubtitle: "Choose a garment from the catalog, camera, or library:",
        .studioSourceCatalogTitle: "Choose from Catalog",
        .studioSourceCatalogDesc: "Pick a garment from Explore",
        .studioSourceCameraTitle: "Capture with Camera",
        .studioSourceCameraDesc: "Snap any garment in-store or from your closet",
        .studioSourceGalleryTitle: "Choose from Library",
        .studioSourceGalleryDesc: "Upload any garment photo from your device",
        .studioErrorSelectGarment: "Please select at least 1 garment first.",
        .studioErrorNoPortrait: "Portrait photo not found.",
        .studioErrorNoGarmentImage: "Selected garment image not found.",

        .profileAccountSubtitle: "alltryon personal account",
        .profileMemberBadge: "MEMBER",
        .profileAdminBadge: "ADMIN",
        .profilePlansButton: "Plans",
        .profileAvatarPickerTitle: "Profile Avatar",
        .profileModelPhotoTitle: "Model & Fitting Photo",
        .profileChangeButton: "Change",
        .profileAutoDeleteTitle: "Auto-delete photos after 24 hours",
        .profileAutoDeleteDesc: "When enabled, uploaded photos are removed after 24h",
        .profileClearDataButton: "Clear all personal data",
        .profileSecurityFooter: "alltryon • End-to-End Privacy Protected",

        .planFreeTitle: "Free Plan",
        .planWeeklyTitle: "Weekly Pro",
        .planMonthlyTitle: "Monthly Pro",
        .planYearlyTitle: "Yearly Pro",
        .planPeriodFree: "5 Try-Ons",
        .planPeriodWeekly: "/ week",
        .planPeriodMonthly: "/ month",
        .planPeriodYearly: "/ year",
        .planBadgePopular: "MOST POPULAR",
        .planBadgeBestValue: "BEST VALUE",
        .planFreeSubtitle: "Free virtual try-ons on registration",
        .planWeeklySubtitle: "Unlimited Try-On • High-Definition Output",
        .planMonthlySubtitle: "Unlimited Try-On • Priority Speed • 3 Garments",
        .planYearlySubtitle: "All Premium Features • Priority Support",
        .plansFreeRemainingSuffix: "free tries remaining",
        .plansUnlimitedActive: "Unlimited Virtual Try-On active ✦",
        .plansVerifyPayment: "Verify Payment",
        .plansPaymentMethodHint: "Secure checkout with Apple Pay, Google Pay & Bank Cards",
        .plansCreditsExhaustedEyebrow: "YOUR FREE CREDITS ARE USED UP",
        .plansUnlimitedEyebrow: "UNLIMITED VIRTUAL ATELIER",
        .plansHeadlineLine1: "Unlock unlimited",
        .plansHeadlineLine2: "atelier style.",
        .plansCurrentLabel: "Current",
        .plansUnlimitedBadge: "Unlimited ✦",
        .plansBenefit1: "Unlimited high-resolution virtual try-ons",
        .plansBenefit2: "Combine up to 3 garments at once",
        .plansBenefit3: "Ultra-HD quality & personal cloud wardrobe",
        .plansBenefit4: "Cancel anytime with zero hassle",
        .plansPaymentInitFailed: "Could not start checkout session.",
        .plansPaymentVerified: "Payment verified! Your plan is now active.",
        .plansPaymentPending: "Payment not confirmed yet. Complete checkout and tap Verify again.",

        .notificationsTitle: "Notifications",
        .notificationsSubtitle: "alltryon updates and alerts",
        .notificationsMarkRead: "Mark Read",
        .notificationsEmpty: "No notifications yet",

        .supportTitle: "Live Support",
        .supportSubtitle: "Reach our support team anytime",
        .supportNewTicket: "New Ticket",
        .supportMyTickets: "My Tickets",
        .supportEmptyTitle: "No support tickets yet",
        .supportEmptyBody: "Have a question or need help? Create a new ticket to chat with us.",
        .supportStatusOpen: "OPEN",
        .supportStatusResolved: "RESOLVED",
        .supportLiveSubtitle: "Support Team • Live",
        .supportSenderYou: "You",
        .supportSenderAdmin: "Support",
        .supportInputPlaceholder: "Write a message...",
        .supportCreateTicketTitle: "New Support Ticket",
        .supportSubjectLabel: "Subject",
        .supportSubjectPlaceholder: "e.g. Subscription or billing question",
        .supportMessageLabel: "Message",
        .supportMessagePlaceholder: "Describe how we can help...",
        .supportSendButton: "Send",

        .adminPanelTitle: "Admin Panel",
        .adminPanelSubtitle: "Users, support, notifications & branding",
        .adminTabUsers: "Users",
        .adminTabTickets: "Support",
        .adminTabNotifications: "Alerts",
        .adminTabBranding: "Branding",
        .adminUsersHeader: "Users",
        .adminPlanLabel: "Plan",
        .adminCreditsLabel: "Credits",
        .adminEditButton: "Edit",
        .adminPaymentsHeader: "Recent Payments",
        .adminNoPayments: "No payments recorded yet",
        .adminSaveButton: "Save",
        .adminReopenTicket: "Reopen",
        .adminResolveTicket: "Resolve",
        .adminReplyPlaceholder: "Write admin reply...",
        .adminSendNotifHeader: "Send Notification",
        .adminNotifTitleLabel: "Title",
        .adminNotifBodyLabel: "Message",
        .adminNotifTargetUserLabel: "Target User ID (optional)",
        .adminNotifBroadcastHint: "Leave empty to broadcast to all users",
        .adminNotifTargetTabLabel: "Target Tab",
        .adminSendNotifButton: "Send Notification",
        .adminNotificationSent: "Notification sent successfully",
        .adminBrandingAssetsHeader: "Branding Assets",
        .adminAppLogoLabel: "App Logo",
        .adminAndroidIconLabel: "Android Icon",
        .adminIosIconLabel: "iOS Icon",
        .adminAssetDefault: "Default asset",
        .adminAssetUploaded: "Uploaded ✓",
        .adminUploadButton: "Pick & Upload",
        .adminPricingHeader: "Pricing & Credits",
        .adminDefaultFreeCreditsLabel: "Default Free Credits",
        .adminSaveConfigButton: "Save Configuration",
        .adminSavedSuccess: "Changes saved successfully"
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
        .tabSupport: "Destek",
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
        .profileIntegrationSection: "Uygulama Ayarları",
        .profileBackendStatus: "Bağlantı Durumu",
        .profileAIProviderMode: "Prova Modu",

        .actionCancel: "İptal",
        .actionDone: "Tamam",
        .actionClose: "Kapat",
        .actionRetry: "Tekrar Dene",
        .actionDelete: "Sil",

        .onboardingSlide1Line1: "Fotoğrafınızı",
        .onboardingSlide1Line2: "yükleyin.",
        .onboardingSlide2Eyebrow: "HER KIYAFETİ DENEYİN",
        .onboardingSlide2Line1: "İstediğiniz kombini",
        .onboardingSlide2Line2: "seçin.",
        .onboardingSlide3Eyebrow: "SANAL PROVA",

        .homeEyebrow: "DİJİTAL DENEME KABİNİNİZ",
        .homeHeroLine1: "Üzerinizde daha",
        .homeHeroLine2: "güzel durur.",
        .homeStartCTA: "Başla",
        .homePartnersTitle: "Markalar",
        .homeMarqueePhrase: "Yeni favori tarzınızı keşfedin   ✦   Sanal Atölye   ✦   ",

        .authSignInTab: "Giriş Yap",
        .authSignUpTab: "Kayıt Ol",
        .authSignInSubtitle: "Kişisel hesabınıza giriş yapın",
        .authSignUpSubtitle: "Yeni alltryon hesabı oluşturun",
        .authForgotSubtitle: "Şifre sıfırlama bağlantısı için e-postanızı girin",
        .authFullNameLabel: "Ad Soyad",
        .authFullNamePlaceholder: "Adınız Soyadınız",
        .authEmailLabel: "E-posta Adresi",
        .authPasswordLabel: "Şifre",
        .authForgotPassword: "Şifrenizi mi unuttunuz?",
        .authPleaseWait: "Lütfen bekleyin...",
        .authCreateAccount: "Hesap Oluştur",
        .authSendResetLink: "Sıfırlama Bağlantısı Gönder",
        .authOrDivider: "veya",
        .authBackToSignIn: "Giriş ekranına dön",
        .authErrorEmptyFields: "Lütfen e-posta ve şifrenizi girin.",
        .authErrorInvalidSignUp: "Lütfen tüm alanları doldurun (şifre en az 6 karakter).",
        .authResetLinkSent: "Şifre sıfırlama bağlantısı gönderildi",

        .exploreUploadSubtitle: "Galeriden yeni kıyafet fotoğrafı ekleyin",
        .exploreEmptyPrompt: "Henüz kıyafet yok.\nYukarıdaki düğmeyle galeriden kıyafet ekleyin.",
        .exploreSelectButton: "Kıyafeti Seç",
        .exploreSelectedButton: "Seçildi",
        .photoEmptyPrompt: "Henüz model fotoğrafı yok.\nYukarıdaki düğmeyle fotoğrafınızı ekleyin.",
        .photoPrivacyNote: "Fotoğraflarınız güvenli ve gizli şekilde saklanır.",

        .studioHeaderTitle: "Sanal Prova",
        .studioHeaderSubtitle: "Modelinizi ve kıyafetleri seçin, sonucu anında görün",
        .studioSlotModel: "Model",
        .studioSlotGarment: "Kıyafet",
        .studioSlotAdd: "+ Ekle",
        .studioResultBadge: "✦ ALLTRYON SONUÇ",
        .studioPreviewBadge: "ÖNİZLEME",
        .studioTapToZoom: "Tam ekran görmek için dokunun",
        .studioSaveShort: "Kaydet",
        .studioSavedShort: "Kaydedildi ✓",
        .studioSelectPromptHint: "Yukarıdan kıyafet seçin ve sanal provaya başlayın ✦",
        .studioStartTryOnCTA: "Üzerimde Göster ✦",
        .studioSourceSubtitle: "Kıyafeti katalogdan, kameradan veya galerinizden seçin:",
        .studioSourceCatalogTitle: "Katalogdan Kıyafet Seç",
        .studioSourceCatalogDesc: "Keşfet bölümünden kıyafet seçin",
        .studioSourceCameraTitle: "Kamerayla Kıyafet Çek",
        .studioSourceCameraDesc: "Mağazadaki veya dolabınızdaki kıyafeti anında çekin",
        .studioSourceGalleryTitle: "Galeriden Fotoğraf Seç",
        .studioSourceGalleryDesc: "Cihazınızdaki herhangi bir kıyafet fotoğrafını yükleyin",
        .studioErrorSelectGarment: "Lütfen önce en az 1 kıyafet seçin.",
        .studioErrorNoPortrait: "Model fotoğrafı bulunamadı.",
        .studioErrorNoGarmentImage: "Seçili kıyafetin fotoğrafı bulunamadı.",

        .profileAccountSubtitle: "alltryon kişisel hesabınız",
        .profileMemberBadge: "ÜYE",
        .profileAdminBadge: "YÖNETİCİ",
        .profilePlansButton: "Planlar",
        .profileAvatarPickerTitle: "Profil Fotoğrafı",
        .profileModelPhotoTitle: "Model ve Prova Fotoğrafı",
        .profileChangeButton: "Değiştir",
        .profileAutoDeleteTitle: "Fotoğrafları 24 saat sonra temizle",
        .profileAutoDeleteDesc: "Açıkken yüklenen fotoğraflar 24 saat sonra silinir",
        .profileClearDataButton: "Tüm kişisel verileri temizle",
        .profileSecurityFooter: "alltryon • Uçtan Uca Gizlilik Korumalı",

        .planFreeTitle: "Ücretsiz Plan",
        .planWeeklyTitle: "Haftalık Pro",
        .planMonthlyTitle: "Aylık Pro",
        .planYearlyTitle: "Yıllık Pro",
        .planPeriodFree: "5 Prova",
        .planPeriodWeekly: "/ hafta",
        .planPeriodMonthly: "/ ay",
        .planPeriodYearly: "/ yıl",
        .planBadgePopular: "EN POPÜLER",
        .planBadgeBestValue: "EN AVANTAJLI",
        .planFreeSubtitle: "İlk kayıtta ücretsiz sanal prova hakkı",
        .planWeeklySubtitle: "Sınırsız Sanal Prova • Yüksek Çözünürlük",
        .planMonthlySubtitle: "Sınırsız Sanal Prova • Öncelikli Hız • 3 Kıyafet",
        .planYearlySubtitle: "Tüm Premium Özellikler • Öncelikli Destek",
        .plansFreeRemainingSuffix: "ücretsiz hak kaldı",
        .plansUnlimitedActive: "Sınırsız sanal prova aktif ✦",
        .plansVerifyPayment: "Ödemeyi Doğrula",
        .plansPaymentMethodHint: "Apple Pay, Google Pay ve banka kartlarıyla güvenli ödeme",
        .plansCreditsExhaustedEyebrow: "ÜCRETSİZ HAKLARINIZ BİTTİ",
        .plansUnlimitedEyebrow: "SINIRSIZ SANAL ATÖLYE",
        .plansHeadlineLine1: "Sınırsız tarzı",
        .plansHeadlineLine2: "keşfedin.",
        .plansCurrentLabel: "Mevcut",
        .plansUnlimitedBadge: "Sınırsız ✦",
        .plansBenefit1: "Sınırsız yüksek kaliteli sanal prova",
        .plansBenefit2: "Aynı anda 3 kıyafet kombinasyonu",
        .plansBenefit3: "Ultra-HD kalite ve kişisel gardırop",
        .plansBenefit4: "İstediğiniz zaman iptal edebilme",
        .plansPaymentInitFailed: "Ödeme oturumu başlatılamadı.",
        .plansPaymentVerified: "Ödeme doğrulandı! Planınız aktif edildi.",
        .plansPaymentPending: "Ödeme henüz onaylanmadı. İşlemi tamamlayıp tekrar doğrulayın.",

        .notificationsTitle: "Bildirimler",
        .notificationsSubtitle: "alltryon yenilikleri ve duyurular",
        .notificationsMarkRead: "Okundu",
        .notificationsEmpty: "Henüz bildirim yok",

        .supportTitle: "Canlı Destek",
        .supportSubtitle: "Sorularınız için destek ekibimize yazın",
        .supportNewTicket: "Yeni Talep",
        .supportMyTickets: "Taleplerim",
        .supportEmptyTitle: "Henüz destek talebi yok",
        .supportEmptyBody: "Yardıma ihtiyacınız varsa yeni bir destek talebi oluşturun.",
        .supportStatusOpen: "AÇIK",
        .supportStatusResolved: "ÇÖZÜLDÜ",
        .supportLiveSubtitle: "Destek Ekibi • Canlı",
        .supportSenderYou: "Siz",
        .supportSenderAdmin: "Destek",
        .supportInputPlaceholder: "Mesajınızı yazın...",
        .supportCreateTicketTitle: "Yeni Destek Talebi",
        .supportSubjectLabel: "Konu",
        .supportSubjectPlaceholder: "Örn: Abonelik veya ödeme sorusu",
        .supportMessageLabel: "Mesajınız",
        .supportMessagePlaceholder: "Nasıl yardımcı olabiliriz?",
        .supportSendButton: "Gönder",

        .adminPanelTitle: "Yönetici Paneli",
        .adminPanelSubtitle: "Kullanıcılar, destek, bildirimler ve marka",
        .adminTabUsers: "Kullanıcılar",
        .adminTabTickets: "Destek",
        .adminTabNotifications: "Bildirimler",
        .adminTabBranding: "Marka",
        .adminUsersHeader: "Kullanıcılar",
        .adminPlanLabel: "Plan",
        .adminCreditsLabel: "Kredi",
        .adminEditButton: "Düzenle",
        .adminPaymentsHeader: "Son Ödemeler",
        .adminNoPayments: "Henüz ödeme kaydı yok",
        .adminSaveButton: "Kaydet",
        .adminReopenTicket: "Yeniden Aç",
        .adminResolveTicket: "Çözüldü",
        .adminReplyPlaceholder: "Yönetici yanıtı yazın...",
        .adminSendNotifHeader: "Bildirim Gönder",
        .adminNotifTitleLabel: "Başlık",
        .adminNotifBodyLabel: "Mesaj",
        .adminNotifTargetUserLabel: "Hedef Kullanıcı ID (isteğe bağlı)",
        .adminNotifBroadcastHint: "Herkese göndermek için boş bırakın",
        .adminNotifTargetTabLabel: "Açılacak Sekme",
        .adminSendNotifButton: "Bildirim Gönder",
        .adminNotificationSent: "Bildirim gönderildi",
        .adminBrandingAssetsHeader: "Marka Görselleri",
        .adminAppLogoLabel: "Uygulama Logosu",
        .adminAndroidIconLabel: "Android İkonu",
        .adminIosIconLabel: "iOS İkonu",
        .adminAssetDefault: "Varsayılan görsel",
        .adminAssetUploaded: "Yüklendi ✓",
        .adminUploadButton: "Seç ve Yükle",
        .adminPricingHeader: "Fiyatlar ve Krediler",
        .adminDefaultFreeCreditsLabel: "Başlangıç Ücretsiz Kredi",
        .adminSaveConfigButton: "Ayarları Kaydet",
        .adminSavedSuccess: "Değişiklikler kaydedildi"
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
        .tabSupport: "Поддержка",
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
        .profileIntegrationSection: "Настройки Приложения",
        .profileBackendStatus: "Статус Подключения",
        .profileAIProviderMode: "Режим Примерки",

        .actionCancel: "Отмена",
        .actionDone: "Готово",
        .actionClose: "Закрыть",
        .actionRetry: "Повторить",
        .actionDelete: "Удалить",

        .onboardingSlide1Line1: "Загрузите ваше",
        .onboardingSlide1Line2: "фото.",
        .onboardingSlide2Eyebrow: "ВЫБЕРИТЕ ЛЮБУЮ ОДЕЖДУ",
        .onboardingSlide2Line1: "Примерьте любой",
        .onboardingSlide2Line2: "образ.",
        .onboardingSlide3Eyebrow: "ВИРТУАЛЬНАЯ ПРИМЕРКА",

        .homeEyebrow: "ВАША ЦИФРОВАЯ ПРИМЕРОЧНАЯ",
        .homeHeroLine1: "На вас смотрится",
        .homeHeroLine2: "ещё лучше.",
        .homeStartCTA: "Начать",
        .homePartnersTitle: "Партнёры",
        .homeMarqueePhrase: "Откройте свой новый любимый образ   ✦   Виртуальное Ателье   ✦   ",

        .authSignInTab: "Войти",
        .authSignUpTab: "Регистрация",
        .authSignInSubtitle: "Войдите в личный кабинет",
        .authSignUpSubtitle: "Создайте новый аккаунт alltryon",
        .authForgotSubtitle: "Введите email для восстановления пароля",
        .authFullNameLabel: "Имя и Фамилия",
        .authFullNamePlaceholder: "Ваше имя",
        .authEmailLabel: "Электронная почта",
        .authPasswordLabel: "Пароль",
        .authForgotPassword: "Забыли пароль?",
        .authPleaseWait: "Подождите...",
        .authCreateAccount: "Создать аккаунт",
        .authSendResetLink: "Отправить ссылку",
        .authOrDivider: "или",
        .authBackToSignIn: "Вернуться ко входу",
        .authErrorEmptyFields: "Пожалуйста, введите email и пароль.",
        .authErrorInvalidSignUp: "Заполните все поля (пароль минимум 6 символов).",
        .authResetLinkSent: "Ссылка для сброса пароля отправлена",

        .exploreUploadSubtitle: "Добавьте новое фото одежды из галереи",
        .exploreEmptyPrompt: "Одежды пока нет.\nНажмите выше, чтобы добавить фото из галереи.",
        .exploreSelectButton: "Выбрать",
        .exploreSelectedButton: "Выбрано",
        .photoEmptyPrompt: "Портретов пока нет.\nНажмите выше, чтобы добавить фото.",
        .photoPrivacyNote: "Ваши фотографии хранятся безопасно и конфиденциально.",

        .studioHeaderTitle: "Примерка",
        .studioHeaderSubtitle: "Выберите модель и одежду для мгновенной примерки",
        .studioSlotModel: "Модель",
        .studioSlotGarment: "Одежда",
        .studioSlotAdd: "+ Добавить",
        .studioResultBadge: "✦ РЕЗУЛЬТАТ ALLTRYON",
        .studioPreviewBadge: "ПРЕДПРОСМОТР",
        .studioTapToZoom: "Нажмите для просмотра на весь экран",
        .studioSaveShort: "Сохранить",
        .studioSavedShort: "Сохранено ✓",
        .studioSelectPromptHint: "Выберите одежду выше и начните примерку ✦",
        .studioStartTryOnCTA: "Примерить Образ ✦",
        .studioSourceSubtitle: "Выберите одежду из каталога, камеры или галереи:",
        .studioSourceCatalogTitle: "Выбрать из Каталога",
        .studioSourceCatalogDesc: "Выберите вещь в разделе Каталог",
        .studioSourceCameraTitle: "Снять на Камеру",
        .studioSourceCameraDesc: "Сфотографируйте вещь в магазине или дома",
        .studioSourceGalleryTitle: "Выбрать из Галереи",
        .studioSourceGalleryDesc: "Загрузите любое фото одежды с устройства",
        .studioErrorSelectGarment: "Сначала выберите хотя бы 1 предмет одежды.",
        .studioErrorNoPortrait: "Фотография модели не найдена.",
        .studioErrorNoGarmentImage: "Изображение выбранной одежды не найдено.",

        .profileAccountSubtitle: "личный аккаунт alltryon",
        .profileMemberBadge: "УЧАСТНИК",
        .profileAdminBadge: "АДМИН",
        .profilePlansButton: "Тарифы",
        .profileAvatarPickerTitle: "Аватар Профиля",
        .profileModelPhotoTitle: "Фото Модели для Примерки",
        .profileChangeButton: "Изменить",
        .profileAutoDeleteTitle: "Удалять фото через 24 часа",
        .profileAutoDeleteDesc: "Загруженные фото будут удаляться через 24 часа",
        .profileClearDataButton: "Очистить все личные данные",
        .profileSecurityFooter: "alltryon • Сквозная защита конфиденциальности",

        .planFreeTitle: "Бесплатный Тариф",
        .planWeeklyTitle: "Недельный Pro",
        .planMonthlyTitle: "Месячный Pro",
        .planYearlyTitle: "Годовой Pro",
        .planPeriodFree: "5 Примерок",
        .planPeriodWeekly: "/ неделя",
        .planPeriodMonthly: "/ месяц",
        .planPeriodYearly: "/ год",
        .planBadgePopular: "ПОПУЛЯРНЫЙ",
        .planBadgeBestValue: "ВЫГОДНО",
        .planFreeSubtitle: "Бесплатные примерки после регистрации",
        .planWeeklySubtitle: "Безлимитные примерки • Высокое качество",
        .planMonthlySubtitle: "Безлимитные примерки • Приоритет • 3 вещи",
        .planYearlySubtitle: "Все Премиум-функции • Приоритетная поддержка",
        .plansFreeRemainingSuffix: "бесплатных примерок осталось",
        .plansUnlimitedActive: "Безлимитная примерка активна ✦",
        .plansVerifyPayment: "Проверить Оплату",
        .plansPaymentMethodHint: "Безопасная оплата через Apple Pay, Google Pay и карты",
        .plansCreditsExhaustedEyebrow: "БЕСПЛАТНЫЕ ПРИМЕРКИ ЗАКОНЧИЛИСЬ",
        .plansUnlimitedEyebrow: "БЕЗЛИМИТНОЕ ВИРТУАЛЬНОЕ АТЕЛЬЕ",
        .plansHeadlineLine1: "Откройте безлимитный",
        .plansHeadlineLine2: "стиль ателье.",
        .plansCurrentLabel: "Текущий",
        .plansUnlimitedBadge: "Безлимит ✦",
        .plansBenefit1: "Безлимитные виртуальные примерки высокого качества",
        .plansBenefit2: "Комбинация до 3 вещей одновременно",
        .plansBenefit3: "Ultra-HD качество и личный гардероб",
        .plansBenefit4: "Отмена в любое время без ограничений",
        .plansPaymentInitFailed: "Не удалось создать платёжную сессию.",
        .plansPaymentVerified: "Оплата подтверждена! Ваш тариф активирован.",
        .plansPaymentPending: "Оплата ещё не подтверждена. Завершите платёж и проверьте снова.",

        .notificationsTitle: "Уведомления",
        .notificationsSubtitle: "новости и обновления alltryon",
        .notificationsMarkRead: "Прочитано",
        .notificationsEmpty: "Новых уведомлений нет",

        .supportTitle: "Поддержка",
        .supportSubtitle: "Напишите нашей команде поддержки",
        .supportNewTicket: "Новый Запрос",
        .supportMyTickets: "Мои Обращения",
        .supportEmptyTitle: "Обращений пока нет",
        .supportEmptyBody: "Есть вопрос или нужна помощь? Создайте новое обращение.",
        .supportStatusOpen: "ОТКРЫТ",
        .supportStatusResolved: "РЕШЁН",
        .supportLiveSubtitle: "Служба поддержки • Онлайн",
        .supportSenderYou: "Вы",
        .supportSenderAdmin: "Поддержка",
        .supportInputPlaceholder: "Напишите сообщение...",
        .supportCreateTicketTitle: "Новое Обращение",
        .supportSubjectLabel: "Тема",
        .supportSubjectPlaceholder: "Например: Вопрос по подписке или оплате",
        .supportMessageLabel: "Сообщение",
        .supportMessagePlaceholder: "Опишите ваш вопрос подробнее...",
        .supportSendButton: "Отправить",

        .adminPanelTitle: "Панель Администратора",
        .adminPanelSubtitle: "Пользователи, поддержка, уведомления и брендинг",
        .adminTabUsers: "Пользователи",
        .adminTabTickets: "Поддержка",
        .adminTabNotifications: "Уведомления",
        .adminTabBranding: "Брендинг",
        .adminUsersHeader: "Пользователи",
        .adminPlanLabel: "Тариф",
        .adminCreditsLabel: "Кредиты",
        .adminEditButton: "Изменить",
        .adminPaymentsHeader: "Последние Платежи",
        .adminNoPayments: "Платежей пока нет",
        .adminSaveButton: "Сохранить",
        .adminReopenTicket: "Открыть снова",
        .adminResolveTicket: "Решить",
        .adminReplyPlaceholder: "Напишите ответ администратора...",
        .adminSendNotifHeader: "Отправить Уведомление",
        .adminNotifTitleLabel: "Заголовок",
        .adminNotifBodyLabel: "Текст",
        .adminNotifTargetUserLabel: "ID пользователя (необязательно)",
        .adminNotifBroadcastHint: "Оставьте пустым для рассылки всем",
        .adminNotifTargetTabLabel: "Целевой раздел",
        .adminSendNotifButton: "Отправить",
        .adminNotificationSent: "Уведомление успешно отправлено",
        .adminBrandingAssetsHeader: "Файлы Бренда",
        .adminAppLogoLabel: "Логотип Приложения",
        .adminAndroidIconLabel: "Иконка Android",
        .adminIosIconLabel: "Иконка iOS",
        .adminAssetDefault: "Стандартный файл",
        .adminAssetUploaded: "Загружено ✓",
        .adminUploadButton: "Выбрать и Загрузить",
        .adminPricingHeader: "Цены и Кредиты",
        .adminDefaultFreeCreditsLabel: "Начальные Бесплатные Кредиты",
        .adminSaveConfigButton: "Сохранить Настройки",
        .adminSavedSuccess: "Изменения сохранены"
    ]
}
