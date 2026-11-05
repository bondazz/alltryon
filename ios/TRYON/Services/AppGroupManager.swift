import Foundation
import UIKit
import CoreGraphics

/// Shared App Group Configuration for seamless cross-extension communication between
/// the alltryon iOS Share Extension, Safari Web Extension, and the main App.
public enum AppGroupConfig {
    public static let suiteName = "group.com.tryon.app"
    public static let sharedGarmentKey = "alltryon_shared_garment_payload"
    public static let pendingDeepLinkKey = "alltryon_pending_deeplink"
    public static let urlScheme = "alltryon"

    public static var sharedUserDefaults: UserDefaults? {
        UserDefaults(suiteName: suiteName)
    }

    public static var sharedContainerURL: URL? {
        FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: suiteName)
    }
}

/// DTO payload serialized into App Group shared storage.
public struct SharedGarmentPayload: Codable, Identifiable {
    public let id: String
    public let sourceApp: String // e.g. "Instagram", "Safari", "Zara", "Trendyol"
    public let sourceURL: String?
    public let relativeImagePath: String
    public let detectedCategory: String // "dresses", "jackets", "tops", "pants"
    public let timestamp: Date

    public init(
        id: String = UUID().uuidString,
        sourceApp: String,
        sourceURL: String? = nil,
        relativeImagePath: String,
        detectedCategory: String = "jackets",
        timestamp: Date = Date()
    ) {
        self.id = id
        self.sourceApp = sourceApp
        self.sourceURL = sourceURL
        self.relativeImagePath = relativeImagePath
        self.detectedCategory = detectedCategory
        self.timestamp = timestamp
    }
}
