import Foundation

// MARK: - 12 Profile Avatar Presets (Synced with Android)

public enum AvatarPresets {
    public static func imageName(for index: Int) -> String {
        let clamped = max(1, min(12, index))
        return String(format: "avatar_preset_%02d", clamped)
    }

    public static func randomIndex() -> Int {
        Int.random(in: 1...12)
    }
}

// MARK: - Notifications

public enum NotificationType: String, Codable, Sendable {
    case collection = "COLLECTION"
    case tryOnReady = "TRY_ON_READY"
    case stylist = "STYLIST"
    case system = "SYSTEM"
}

public struct AppNotification: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let title: String
    public let body: String
    public let timeAgo: String
    public let type: NotificationType
    public let targetTab: String
    public var isRead: Bool

    public init(
        id: String = UUID().uuidString,
        title: String,
        body: String,
        timeAgo: String = "İndicə",
        type: NotificationType = .system,
        targetTab: String = "home",
        isRead: Bool = false
    ) {
        self.id = id
        self.title = title
        self.body = body
        self.timeAgo = timeAgo
        self.type = type
        self.targetTab = targetTab
        self.isRead = isRead
    }
}

// MARK: - AI Stylist Chat Models

public enum ChatSender: String, Codable, Sendable {
    case user
    case assistant
}

public struct ChatMessage: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let sender: ChatSender
    public let text: String
    public let suggestedGarmentIds: [String]
    public let timestamp: Date

    public init(
        id: String = UUID().uuidString,
        sender: ChatSender,
        text: String,
        suggestedGarmentIds: [String] = [],
        timestamp: Date = .now
    ) {
        self.id = id
        self.sender = sender
        self.text = text
        self.suggestedGarmentIds = suggestedGarmentIds
        self.timestamp = timestamp
    }
}

public struct ChatSession: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public var title: String
    public var lastMessagePreview: String
    public var messages: [ChatMessage]

    public init(
        id: String = UUID().uuidString,
        title: String,
        lastMessagePreview: String,
        messages: [ChatMessage]
    ) {
        self.id = id
        self.title = title
        self.lastMessagePreview = lastMessagePreview
        self.messages = messages
    }
}

// MARK: - Partner Brands (Official Logos)

public struct PartnerBrand: Identifiable, Sendable {
    public let id: String
    public let name: String
    public let logoAssetName: String

    public static let officialPartners: [PartnerBrand] = [
        PartnerBrand(id: "zara", name: "ZARA", logoAssetName: "partner_logo_zara"),
        PartnerBrand(id: "mango", name: "MANGO", logoAssetName: "partner_logo_mango"),
        PartnerBrand(id: "fendi", name: "FENDI", logoAssetName: "partner_logo_fendi"),
        PartnerBrand(id: "massimo", name: "Massimo Dutti", logoAssetName: "partner_logo_massimo_dutti"),
        PartnerBrand(id: "ck", name: "Calvin Klein", logoAssetName: "partner_logo_calvin_klein"),
        PartnerBrand(id: "ms", name: "M&S", logoAssetName: "partner_logo_ms")
    ]
}
