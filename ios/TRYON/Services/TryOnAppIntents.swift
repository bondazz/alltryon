import Foundation
import AppIntents

/// App Intent for iOS Shortcuts, Siri, and Visual Intelligence.
/// Allows users to trigger "Try On with alltryon" directly via Action Button,
/// Back Tap, or Siri Shortcuts on iOS 17+.
@available(iOS 16.0, *)
public struct TryOnWithLensIntent: AppIntent {
    public static var title: LocalizedStringResource = "alltryon Lens • Geyimi Sına"
    public static var description = IntentDescription("Ekrandakı və ya fotodakı geyimi alltryon ilə sınaqdan keçir")

    public static var openAppWhenRun: Bool = true

    public init() {}

    @MainActor
    public func perform() async throws -> some IntentResult {
        // Triggers the main app to check for latest App Group shared garments or open studio
        AppGroupConfig.sharedUserDefaults?.set(true, forKey: AppGroupConfig.pendingDeepLinkKey)
        return .result()
    }
}
