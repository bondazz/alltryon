import Foundation
import SwiftUI

// MARK: - App Navigation & Appearance

public enum AppTab: String, CaseIterable, Identifiable, Sendable {
    case home
    case explore
    case studio
    case chat
    case profile

    public var id: String { rawValue }

    public var displayTitle: String {
        switch self {
        case .home: return "Home"
        case .explore: return "Explore"
        case .studio: return "Try On"
        case .chat: return "Support"
        case .profile: return "Profile"
        }
    }

    public var titleKey: L10nKey {
        switch self {
        case .home: return .tabHome
        case .explore: return .tabExplore
        case .studio: return .tabStudio
        case .chat: return .tabSupport
        case .profile: return .tabProfile
        }
    }

    public var systemIcon: String {
        switch self {
        case .home: return "house"
        case .explore: return "square.grid.2x2"
        case .studio: return "hanger"
        case .chat: return "bubble.left.and.bubble.right"
        case .profile: return "person"
        }
    }
}

public enum AppearancePreference: String, CaseIterable, Codable, Identifiable, Sendable {
    case system
    case light
    case dark

    public var id: String { rawValue }

    public var titleKey: L10nKey {
        switch self {
        case .system: return .profileAppearanceSystem
        case .light: return .profileAppearanceLight
        case .dark: return .profileAppearanceDark
        }
    }

    public var colorScheme: ColorScheme? {
        switch self {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }
}

public enum PortraitRetentionPolicy: String, CaseIterable, Codable, Identifiable, Sendable {
    case hours24 = "24h"
    case days30 = "30d"
    case manual = "manual"

    public var id: String { rawValue }

    public var titleKey: L10nKey {
        switch self {
        case .hours24: return .profileAutoDelete24h
        case .days30: return .profileAutoDelete30d
        case .manual: return .profileAutoDeleteManual
        }
    }
}

// MARK: - Garment Catalog Models

public enum GarmentCategory: String, CaseIterable, Codable, Identifiable, Sendable {
    case all = "all"
    case tops = "tops"
    case shirts = "shirts"
    case jackets = "jackets"
    case dresses = "dresses"
    case pants = "pants"
    case skirts = "skirts"
    case outfits = "outfits"

    public var id: String { rawValue }

    public var titleKey: L10nKey {
        switch self {
        case .all: return .categoryAll
        case .tops: return .categoryTops
        case .shirts: return .categoryShirts
        case .jackets: return .categoryJackets
        case .dresses: return .categoryDresses
        case .pants: return .categoryPants
        case .skirts: return .categorySkirts
        case .outfits: return .categoryOutfits
        }
    }
}

public struct GarmentItem: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let sku: String
    public let brandName: String
    public let nameByLang: [String: String]
    public let category: GarmentCategory
    public let fabricComposition: String
    public let fitProfile: String
    public let drapeNotes: String
    public let colorwayName: String
    public let primaryHex: UInt32
    public let secondaryHex: UInt32
    public let accentHex: UInt32
    public let silhouetteSymbol: String
    public var isFavorite: Bool
    public var isUserUploaded: Bool
    public var customImageData: Data?
    public var remoteImageUrl: String?
    public var createdAt: Date

    public init(
        id: String = UUID().uuidString,
        sku: String,
        brandName: String,
        nameByLang: [String: String],
        category: GarmentCategory,
        fabricComposition: String,
        fitProfile: String,
        drapeNotes: String,
        colorwayName: String,
        primaryHex: UInt32,
        secondaryHex: UInt32,
        accentHex: UInt32,
        silhouetteSymbol: String,
        isFavorite: Bool = false,
        isUserUploaded: Bool = false,
        customImageData: Data? = nil,
        remoteImageUrl: String? = nil,
        createdAt: Date = .now
    ) {
        self.id = id
        self.sku = sku
        self.brandName = brandName
        self.nameByLang = nameByLang
        self.category = category
        self.fabricComposition = fabricComposition
        self.fitProfile = fitProfile
        self.drapeNotes = drapeNotes
        self.colorwayName = colorwayName
        self.primaryHex = primaryHex
        self.secondaryHex = secondaryHex
        self.accentHex = accentHex
        self.silhouetteSymbol = silhouetteSymbol
        self.isFavorite = isFavorite
        self.isUserUploaded = isUserUploaded
        self.customImageData = customImageData
        self.remoteImageUrl = remoteImageUrl
        self.createdAt = createdAt
    }

    public func localizedTitle(for language: AppLanguage) -> String {
        nameByLang[language.rawValue] ?? nameByLang["en"] ?? brandName
    }
}

// MARK: - User Portrait & Vision Quality Models

public enum PhotoQualityStatus: String, Codable, Sendable {
    case analyzing
    case excellent
    case good
    case needsLight
    case adjustFraming

    public var labelKey: L10nKey {
        switch self {
        case .analyzing: return .photoQualityAnalyzing
        case .excellent: return .photoQualityExcellent
        case .good: return .photoQualityGood
        case .needsLight: return .photoQualityNeedsLight
        case .adjustFraming: return .photoQualityAdjustFraming
        }
    }
}

public struct BodyPoseQualityReport: Codable, Equatable, Sendable {
    public let status: PhotoQualityStatus
    public let detectedJointCount: Int
    public let upperBodyCoverage: Double
    public let estimatedLuminance: Double
    public let segmentationConfidence: Double

    public init(
        status: PhotoQualityStatus,
        detectedJointCount: Int,
        upperBodyCoverage: Double,
        estimatedLuminance: Double,
        segmentationConfidence: Double
    ) {
        self.status = status
        self.detectedJointCount = detectedJointCount
        self.upperBodyCoverage = upperBodyCoverage
        self.estimatedLuminance = estimatedLuminance
        self.segmentationConfidence = segmentationConfidence
    }
}

public struct UserPortrait: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let title: String
    public let createdAt: Date
    public let aspectRatioDescription: String
    public let primaryToneHex: UInt32
    public let secondaryToneHex: UInt32
    public let poseReport: BodyPoseQualityReport
    public let isSampleModel: Bool
    public var imageData: Data?
    public var remoteImageUrl: String?

    public init(
        id: String = UUID().uuidString,
        title: String,
        createdAt: Date = .now,
        aspectRatioDescription: String = "3:4 • 1536×2048",
        primaryToneHex: UInt32 = 0xE7E4DF,
        secondaryToneHex: UInt32 = 0xCBC6BE,
        poseReport: BodyPoseQualityReport = BodyPoseQualityReport(
            status: .excellent,
            detectedJointCount: 14,
            upperBodyCoverage: 0.94,
            estimatedLuminance: 0.78,
            segmentationConfidence: 0.97
        ),
        isSampleModel: Bool = false,
        imageData: Data? = nil,
        remoteImageUrl: String? = nil
    ) {
        self.id = id
        self.title = title
        self.createdAt = createdAt
        self.aspectRatioDescription = aspectRatioDescription
        self.primaryToneHex = primaryToneHex
        self.secondaryToneHex = secondaryToneHex
        self.poseReport = poseReport
        self.isSampleModel = isSampleModel
        self.imageData = imageData
        self.remoteImageUrl = remoteImageUrl
    }
}

// MARK: - Try-On Synthesis Pipeline & Result Models

public enum TryOnPipelineStage: Int, CaseIterable, Codable, Identifiable, Sendable {
    case poseDetection = 0
    case bodySegmentation = 1
    case garmentAlignment = 2
    case highFidelitySynthesis = 3
    case qualityValidation = 4

    public var id: Int { rawValue }

    public var labelKey: L10nKey {
        switch self {
        case .poseDetection: return .progressStagePose
        case .bodySegmentation: return .progressStageSegmentation
        case .garmentAlignment: return .progressStageAlignment
        case .highFidelitySynthesis: return .progressStageSynthesis
        case .qualityValidation: return .progressStageValidation
        }
    }

    public var progressFraction: Double {
        switch self {
        case .poseDetection: return 0.18
        case .bodySegmentation: return 0.38
        case .garmentAlignment: return 0.62
        case .highFidelitySynthesis: return 0.86
        case .qualityValidation: return 1.00
        }
    }
}

public struct TryOnResultItem: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let jobId: String
    public let portrait: UserPortrait
    public let garment: GarmentItem
    public let createdAt: Date
    public let processingDurationMs: Int
    public let providerName: String
    public let qualityScore: Double
    public var isSavedToWardrobe: Bool
    public var resultImageData: Data?
    public var resultImageUrl: String?

    public init(
        id: String = UUID().uuidString,
        jobId: String,
        portrait: UserPortrait,
        garment: GarmentItem,
        createdAt: Date = .now,
        processingDurationMs: Int = 2480,
        providerName: String = "alltryon",
        qualityScore: Double = 0.98,
        isSavedToWardrobe: Bool = false,
        resultImageData: Data? = nil,
        resultImageUrl: String? = nil
    ) {
        self.id = id
        self.jobId = jobId
        self.portrait = portrait
        self.garment = garment
        self.createdAt = createdAt
        self.processingDurationMs = processingDurationMs
        self.providerName = providerName
        self.qualityScore = qualityScore
        self.isSavedToWardrobe = isSavedToWardrobe
        self.resultImageData = resultImageData
        self.resultImageUrl = resultImageUrl
    }
}

public struct SavedOutfitCombination: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let title: String
    public let garmentIds: [String]
    public let createdAt: Date

    public init(
        id: String = UUID().uuidString,
        title: String,
        garmentIds: [String],
        createdAt: Date = .now
    ) {
        self.id = id
        self.title = title
        self.garmentIds = garmentIds
        self.createdAt = createdAt
    }
}

// MARK: - Curated Default Catalog & Sample Portraits

public enum EditorialCatalogSeed {
    public static let defaultPortraits: [UserPortrait] = [
        UserPortrait(
            id: "portrait-atelier-01",
            title: "Atelier Daylight • 01",
            aspectRatioDescription: "3:4 • 1536×2048 • ISO 64",
            primaryToneHex: 0xEAE6DF,
            secondaryToneHex: 0xC9C2B8,
            poseReport: BodyPoseQualityReport(
                status: .excellent,
                detectedJointCount: 17,
                upperBodyCoverage: 0.96,
                estimatedLuminance: 0.82,
                segmentationConfidence: 0.99
            ),
            isSampleModel: true
        ),
        UserPortrait(
            id: "portrait-atelier-02",
            title: "Studio Silhouette • 02",
            aspectRatioDescription: "3:4 • 1536×2048 • ISO 80",
            primaryToneHex: 0xDFDBD4,
            secondaryToneHex: 0xB8B1A7,
            poseReport: BodyPoseQualityReport(
                status: .excellent,
                detectedJointCount: 16,
                upperBodyCoverage: 0.93,
                estimatedLuminance: 0.76,
                segmentationConfidence: 0.98
            ),
            isSampleModel: true
        )
    ]

    public static let garments: [GarmentItem] = [
        GarmentItem(
            id: "garment-cashmere-coat",
            sku: "AT-26-001",
            brandName: "MAISON SÉoul / MILANO",
            nameByLang: [
                "az": "İkiqat Kaşmir Palto-Pencək",
                "en": "Double-Faced Cashmere Blazer",
                "tr": "Çift Yüzlü Kaşmir Blazer Ceket",
                "ru": "Двубортный Кашемировый Блейзер"
            ],
            category: .jackets,
            fabricComposition: "100% Inner Mongolian Virgin Cashmere (420 gsm)",
            fitProfile: "Relaxed Architectural Shoulder • Tailored Waist",
            drapeNotes: "Fluid matte drape with hand-finished lapel roll",
            colorwayName: "Warm Espresso / Sablé",
            primaryHex: 0x3D3531,
            secondaryHex: 0x6B5E57,
            accentHex: 0xC2B6AC,
            silhouetteSymbol: "jacket.fill",
            isFavorite: true
        ),
        GarmentItem(
            id: "garment-silk-shirt",
            sku: "AT-26-002",
            brandName: "ATELIER VÉRA",
            nameByLang: [
                "az": "Mulberry İpək Köynək",
                "en": "Heavy Mulberry Silk Poplin Shirt",
                "tr": "Ağır İpek Poplin Gömlek",
                "ru": "Рубашка из Плотного Шёлка Малберри"
            ],
            category: .shirts,
            fabricComposition: "100% 24-Momme Mulberry Silk",
            fitProfile: "Fluid Classic Cut • Concealed Placket",
            drapeNotes: "Soft specular sheen with natural collarbone fall",
            colorwayName: "Raw Ivory / Alabaster",
            primaryHex: 0xEFECE6,
            secondaryHex: 0xD8D3C8,
            accentHex: 0x8F887D,
            silhouetteSymbol: "tshirt.fill",
            isFavorite: true
        ),
        GarmentItem(
            id: "garment-column-dress",
            sku: "AT-26-003",
            brandName: "KAIROS STUDIO",
            nameByLang: [
                "az": "Asimmetrik İpək-yun Midi Don",
                "en": "Asymmetric Silk-Wool Column Dress",
                "tr": "Asimetrik İpek-Yün Midi Elbise",
                "ru": "Асимметричное Платье-Колонна из Шёлка и Шерсти"
            ],
            category: .dresses,
            fabricComposition: "68% Virgin Wool, 32% Mulberry Silk",
            fitProfile: "Bias-Cut Elongated Column",
            drapeNotes: "Contoured waist tension with liquid hem movement",
            colorwayName: "Obsidian Plum",
            primaryHex: 0x2B242D,
            secondaryHex: 0x524656,
            accentHex: 0xA99BB8,
            silhouetteSymbol: "figure.dress.line.vertical.figure",
            isFavorite: false
        ),
        GarmentItem(
            id: "garment-knit-polo",
            sku: "AT-26-004",
            brandName: "AURA NORD",
            nameByLang: [
                "az": "Merinos Trikotaj Polo Üst",
                "en": "Fine-Gauge Merino Knit Top",
                "tr": "İnce Dokuma Merinos Triko Üst",
                "ru": "Тонкий Трикотажный Топ из Мериноса"
            ],
            category: .tops,
            fabricComposition: "100% Extra-Fine Australian Merino (18 Gauge)",
            fitProfile: "Second-Skin Ribbed Contour",
            drapeNotes: "Micro-rib elasticity that follows natural shoulder lines",
            colorwayName: "Muted Sage Stone",
            primaryHex: 0x5C665E,
            secondaryHex: 0x838F85,
            accentHex: 0xC6CFC8,
            silhouetteSymbol: "tshirt",
            isFavorite: false
        ),
        GarmentItem(
            id: "garment-pleated-trouser",
            sku: "AT-26-005",
            brandName: "SOLARIS MILANO",
            nameByLang: [
                "az": "Yüksək Bel Plisəli Yun Şalvar",
                "en": "High-Waisted Double-Pleat Wool Trousers",
                "tr": "Yüksek Bel Çift Pileli Yün Pantolon",
                "ru": "Брюки с Высокой Посадкой и Двойными Складками"
            ],
            category: .pants,
            fabricComposition: "100% Cold-Pressed Tropical Wool",
            fitProfile: "High-Rise Wide Leg • Full Break",
            drapeNotes: "Crisp vertical crease with zero knee bagging",
            colorwayName: "Warm Graphite",
            primaryHex: 0x35363B,
            secondaryHex: 0x575961,
            accentHex: 0x9C9EA8,
            silhouetteSymbol: "figure.walk",
            isFavorite: false
        ),
        GarmentItem(
            id: "garment-satin-skirt",
            sku: "AT-26-006",
            brandName: "ATELIER VÉRA",
            nameByLang: [
                "az": "Çəpinə Kəsimli Atlas Midi Ətək",
                "en": "Bias-Cut Heavy Satin Midi Skirt",
                "tr": "Verev Kesim Ağır Saten Midi Etek",
                "ru": "Юбка-Миди Косого Кроя из Плотного Сатина"
            ],
            category: .skirts,
            fabricComposition: "100% Naia™ Sustainable Acetate Satin",
            fitProfile: "High-Waist Bias Flare",
            drapeNotes: "Luminous directional highlights across hip and hem",
            colorwayName: "Champagne Stone",
            primaryHex: 0xD6CBBF,
            secondaryHex: 0xB3A494,
            accentHex: 0x7A6D5F,
            silhouetteSymbol: "sparkles",
            isFavorite: false
        ),
        GarmentItem(
            id: "garment-monochrome-outfit",
            sku: "AT-26-007",
            brandName: "TRYON CURATED CAPSULE",
            nameByLang: [
                "az": "Tam Monoxrom Atelye Dəsti (Pencək + Şalvar + Köynək)",
                "en": "Complete Monochrome Atelier Capsule (Blazer + Silk Shirt + Trousers)",
                "tr": "Tam Monokrom Atölye Kombini (Blazer + İpek Gömlek + Pantolon)",
                "ru": "Полный Монохромный Образ Ателье (Жакет + Шёлковая Рубашка + Брюки)"
            ],
            category: .outfits,
            fabricComposition: "Virgin Wool Gabardine & 24-Momme Mulberry Silk",
            fitProfile: "Complete Coordinated 3-Piece Ensemble",
            drapeNotes: "Layered tonal contrast between matte wool and luminous silk",
            colorwayName: "Obsidian & Warm Alabaster",
            primaryHex: 0x1F2024,
            secondaryHex: 0x565863,
            accentHex: 0xE8E5DE,
            silhouetteSymbol: "square.stack.3d.up.fill",
            isFavorite: true
        )
    ]
}
