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
        timeAgo: String = "",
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

// MARK: - Live Support Ticket Models (Supabase)

public struct SupportTicket: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let userId: String
    public let userEmail: String
    public let userName: String
    public let subject: String
    public var status: String // "open" | "resolved"
    public let createdAt: String
    public var updatedAt: String

    public init(
        id: String,
        userId: String,
        userEmail: String,
        userName: String,
        subject: String,
        status: String = "open",
        createdAt: String = "",
        updatedAt: String = ""
    ) {
        self.id = id
        self.userId = userId
        self.userEmail = userEmail
        self.userName = userName
        self.subject = subject
        self.status = status
        self.createdAt = createdAt
        self.updatedAt = updatedAt
    }

    public var isResolved: Bool {
        status.lowercased() == "resolved"
    }
}

public struct SupportMessage: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let ticketId: String
    public let senderId: String
    public let senderRole: String // "user" | "admin"
    public let body: String
    public let createdAt: String

    public init(
        id: String,
        ticketId: String,
        senderId: String,
        senderRole: String,
        body: String,
        createdAt: String = ""
    ) {
        self.id = id
        self.ticketId = ticketId
        self.senderId = senderId
        self.senderRole = senderRole
        self.body = body
        self.createdAt = createdAt
    }

    public var isFromAdmin: Bool {
        senderRole.lowercased() == "admin"
    }
}

// MARK: - Supabase Profile, Payment, App Config, Credits & Epoint Models

public struct UserProfileRecord: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public var email: String
    public var fullName: String
    public var avatarIndex: Int
    public var autoDelete24h: Bool
    public var freeTryonRemaining: Int
    public var subscriptionPlan: String
    public var subscriptionExpiresAt: String?
    public var isAdmin: Bool
    public var createdAt: String

    public init(
        id: String,
        email: String,
        fullName: String,
        avatarIndex: Int = 1,
        autoDelete24h: Bool = false,
        freeTryonRemaining: Int = 5,
        subscriptionPlan: String = "free",
        subscriptionExpiresAt: String? = nil,
        isAdmin: Bool = false,
        createdAt: String = ""
    ) {
        self.id = id
        self.email = email
        self.fullName = fullName
        self.avatarIndex = avatarIndex
        self.autoDelete24h = autoDelete24h
        self.freeTryonRemaining = freeTryonRemaining
        self.subscriptionPlan = subscriptionPlan
        self.subscriptionExpiresAt = subscriptionExpiresAt
        self.isAdmin = isAdmin
        self.createdAt = createdAt
    }
}

public struct PaymentRecord: Identifiable, Codable, Equatable, Sendable {
    public let id: String
    public let userId: String
    public let orderId: String
    public let transactionId: String?
    public let planTier: String
    public let amountAzn: Double
    public let currency: String
    public let status: String
    public let createdAt: String
    public let verifiedAt: String?

    public init(
        id: String,
        userId: String,
        orderId: String,
        transactionId: String?,
        planTier: String,
        amountAzn: Double,
        currency: String,
        status: String,
        createdAt: String,
        verifiedAt: String?
    ) {
        self.id = id
        self.userId = userId
        self.orderId = orderId
        self.transactionId = transactionId
        self.planTier = planTier
        self.amountAzn = amountAzn
        self.currency = currency
        self.status = status
        self.createdAt = createdAt
        self.verifiedAt = verifiedAt
    }
}

public struct AppConfigRecord: Codable, Equatable, Sendable {
    public var logoUrl: String?
    public var androidIconUrl: String?
    public var iosIconUrl: String?
    public var weeklyPriceAzn: Double
    public var monthlyPriceAzn: Double
    public var yearlyPriceAzn: Double
    public var freeCreditsDefault: Int

    public static let `default` = AppConfigRecord(
        logoUrl: nil,
        androidIconUrl: nil,
        iosIconUrl: nil,
        weeklyPriceAzn: 1.0,
        monthlyPriceAzn: 1.0,
        yearlyPriceAzn: 1.0,
        freeCreditsDefault: 5
    )

    public init(
        logoUrl: String? = nil,
        androidIconUrl: String? = nil,
        iosIconUrl: String? = nil,
        weeklyPriceAzn: Double = 1.0,
        monthlyPriceAzn: Double = 1.0,
        yearlyPriceAzn: Double = 1.0,
        freeCreditsDefault: Int = 5
    ) {
        self.logoUrl = logoUrl
        self.androidIconUrl = androidIconUrl
        self.iosIconUrl = iosIconUrl
        self.weeklyPriceAzn = weeklyPriceAzn
        self.monthlyPriceAzn = monthlyPriceAzn
        self.yearlyPriceAzn = yearlyPriceAzn
        self.freeCreditsDefault = freeCreditsDefault
    }
}

public struct CreditConsumeResult: Sendable {
    public let allowed: Bool
    public let unlimited: Bool
    public let remaining: Int
    public let plan: String
    public let reason: String?

    public init(allowed: Bool, unlimited: Bool, remaining: Int, plan: String, reason: String? = nil) {
        self.allowed = allowed
        self.unlimited = unlimited
        self.remaining = remaining
        self.plan = plan
        self.reason = reason
    }
}

public struct EpointCreateResponse: Sendable {
    public let ok: Bool
    public let orderId: String?
    public let transaction: String?
    public let redirectUrl: String?
    public let amountAzn: Double?
    public let currency: String?
    public let error: String?

    public init(
        ok: Bool,
        orderId: String? = nil,
        transaction: String? = nil,
        redirectUrl: String? = nil,
        amountAzn: Double? = nil,
        currency: String? = nil,
        error: String? = nil
    ) {
        self.ok = ok
        self.orderId = orderId
        self.transaction = transaction
        self.redirectUrl = redirectUrl
        self.amountAzn = amountAzn
        self.currency = currency
        self.error = error
    }
}

public struct EpointVerifyResponse: Sendable {
    public let ok: Bool
    public let paid: Bool
    public let planTier: String?
    public let expiresAt: String?
    public let error: String?

    public init(
        ok: Bool,
        paid: Bool,
        planTier: String? = nil,
        expiresAt: String? = nil,
        error: String? = nil
    ) {
        self.ok = ok
        self.paid = paid
        self.planTier = planTier
        self.expiresAt = expiresAt
        self.error = error
    }
}

// MARK: - Legacy Chat Models (kept only if referenced elsewhere)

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
        PartnerBrand(id: "ck", name: "Calvin Klein", logoAssetName: "partner_logo_calvin_klein"),
        PartnerBrand(id: "fendi", name: "FENDI", logoAssetName: "partner_logo_fendi"),
        PartnerBrand(id: "mango", name: "MANGO", logoAssetName: "partner_logo_mango"),
        PartnerBrand(id: "ms", name: "M&S", logoAssetName: "partner_logo_ms"),
        PartnerBrand(id: "massimo", name: "Massimo Dutti", logoAssetName: "partner_logo_massimo_dutti")
    ]
}
