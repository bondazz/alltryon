import Foundation
import SwiftUI

/// Primary application state coordinator (`@MainActor @Observable`) managing:
/// - Launch & onboarding state (with zero forced registration)
/// - Active tab & sheets
/// - User portraits, `Vision` quality reports, and retention policies
/// - Curated & custom garments, search/category filtering, and favorites
/// - Asynchronous Try-On job execution, stage tracking, cancellation, and background browsing banner
/// - Saved wardrobe looks, outfits, and one-tap privacy data erasure
@MainActor
@Observable
public final class TryOnViewModel {
    // MARK: - App Flow & Navigation
    public var showLaunchSplash: Bool = true
    public var hasCompletedOnboarding: Bool
    public var activeTab: AppTab = .home
    public var appearancePreference: AppearancePreference = .system
    public var retentionPolicy: PortraitRetentionPolicy = .days30

    // MARK: - Auth & Privacy State
    public var isSignedIn: Bool = false
    public var userDisplayName: String = "Atelier Guest"
    public var userEmail: String? = nil
    public var backendConnected: Bool = false
    public var aiProviderModeLabel: String = "Atelier-Diffusion-v3 • Neural Engine"
    public var statusToastMessage: String? = nil

    // MARK: - Portraits & Garments
    public var portraits: [UserPortrait]
    public var selectedPortrait: UserPortrait
    public var garments: [GarmentItem]
    public var selectedGarment: GarmentItem

    // MARK: - Explore Filters
    public var selectedCategory: GarmentCategory = .all
    public var searchQuery: String = ""
    public var showFavoritesOnly: Bool = false
    public var inspectedGarment: GarmentItem? = nil

    // MARK: - Try-On Studio & Generation State
    public var isGenerating: Bool = false
    public var isJobRunningInBackground: Bool = false
    public var currentStage: TryOnPipelineStage = .poseDetection
    public var elapsedSeconds: Double = 0.0
    public var currentResult: TryOnResultItem? = nil
    public var showResultSheet: Bool = false
    public var showPhotoSetupSheet: Bool = false

    /// Split-curtain comparison position (`0.0` = full original, `1.0` = full try-on, default `0.62`).
    public var splitCurtainPosition: CGFloat = 0.62
    /// Whether the precision fabric loupe mode is active on the studio canvas.
    public var isLoupeEnabled: Bool = false

    // MARK: - Wardrobe State
    public var savedLooks: [TryOnResultItem] = []
    public var savedOutfits: [SavedOutfitCombination] = []

    private var activeGenerationTask: Task<Void, Never>?
    private var timerTask: Task<Void, Never>?

    private static let onboardingKey = "com.tryon.atelier.hasCompletedOnboarding"

    public init(skipSplashForTesting: Bool = false) {
        let initialPortraits = EditorialCatalogSeed.defaultPortraits
        let initialGarments = EditorialCatalogSeed.garments

        self.portraits = initialPortraits
        self.selectedPortrait = initialPortraits[0]
        self.garments = initialGarments
        self.selectedGarment = initialGarments[0]
        self.hasCompletedOnboarding = UserDefaults.standard.bool(forKey: Self.onboardingKey)

        if skipSplashForTesting {
            self.showLaunchSplash = false
        }

        // Seed one initial saved look so the user can immediately experience Split-Curtain & Wardrobe
        let initialResult = TryOnResultItem(
            id: "seed-result-01",
            jobId: "job-atelier-init",
            portrait: initialPortraits[0],
            garment: initialGarments[0],
            createdAt: .now.addingTimeInterval(-3600),
            processingDurationMs: 2140,
            providerName: "Atelier-Diffusion-v3",
            qualityScore: 0.99,
            isSavedToWardrobe: true
        )
        self.currentResult = initialResult
        self.savedLooks = [initialResult]
        self.savedOutfits = [
            SavedOutfitCombination(
                title: "Milano Autumn Editorial",
                garmentIds: ["garment-cashmere-coat", "garment-silk-shirt", "garment-pleated-trouser"]
            )
        ]
    }

    // MARK: - Computed Properties

    public var filteredGarments: [GarmentItem] {
        garments.filter { item in
            let matchesCategory = (selectedCategory == .all) || (item.category == selectedCategory)
            let matchesFavorite = !showFavoritesOnly || item.isFavorite
            let trimmed = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
            let matchesSearch: Bool
            if trimmed.isEmpty {
                matchesSearch = true
            } else {
                let localizedNames = item.nameByLang.values.joined(separator: " ").lowercased()
                matchesSearch = localizedNames.contains(trimmed) ||
                    item.brandName.lowercased().contains(trimmed) ||
                    item.fabricComposition.lowercased().contains(trimmed) ||
                    item.colorwayName.lowercased().contains(trimmed)
            }
            return matchesCategory && matchesFavorite && matchesSearch
        }
    }

    public var favoriteGarments: [GarmentItem] {
        garments.filter(\.isFavorite)
    }

    // MARK: - Onboarding & Navigation Actions

    public func completeOnboarding() {
        hasCompletedOnboarding = true
        UserDefaults.standard.set(true, forKey: Self.onboardingKey)
    }

    public func openStudio(with garment: GarmentItem? = nil, portrait: UserPortrait? = nil) {
        if let garment {
            selectedGarment = garment
        }
        if let portrait {
            selectedPortrait = portrait
        }
        activeTab = .studio
    }

    // MARK: - Portrait & Garment Actions

    public func addPortrait(_ portrait: UserPortrait) {
        portraits.insert(portrait, at: 0)
        selectedPortrait = portrait
    }

    public func deletePortrait(_ portrait: UserPortrait) {
        guard portraits.count > 1 else { return }
        portraits.removeAll { $0.id == portrait.id }
        if selectedPortrait.id == portrait.id, let first = portraits.first {
            selectedPortrait = first
        }
    }

    public func toggleFavorite(for garmentId: String) {
        guard let idx = garments.firstIndex(where: { $0.id == garmentId }) else { return }
        garments[idx].isFavorite.toggle()
        if selectedGarment.id == garmentId {
            selectedGarment = garments[idx]
        }
    }

    public func uploadCustomGarment(title: String, category: GarmentCategory, imageData: Data? = nil) {
        let custom = GarmentItem(
            sku: "USR-\(Int.random(in: 100...999))",
            brandName: "PERSONAL ARCHIVE",
            nameByLang: [
                "az": title,
                "en": title,
                "tr": title,
                "ru": title
            ],
            category: category == .all ? .tops : category,
            fabricComposition: "Custom Uploaded Garment",
            fitProfile: "Adaptive Personal Silhouette",
            drapeNotes: "Automatically segmented garment contour",
            colorwayName: "Custom Archive Shade",
            primaryHex: 0x4A4754,
            secondaryHex: 0x787387,
            accentHex: 0xC4BFD1,
            silhouetteSymbol: "sparkles.rectangle.stack.fill",
            isFavorite: true,
            isUserUploaded: true,
            customImageData: imageData
        )
        garments.insert(custom, at: 0)
        selectedGarment = custom
    }

    // MARK: - Virtual Try-On Pipeline Execution

    public func startTryOnGeneration() {
        cancelGeneration()
        isGenerating = true
        isJobRunningInBackground = false
        currentStage = .poseDetection
        elapsedSeconds = 0.0

        let targetPortrait = selectedPortrait
        let targetGarment = selectedGarment

        timerTask = Task { [weak self] in
            while !Task.isCancelled {
                try? await Task.sleep(for: .milliseconds(100))
                guard let self, self.isGenerating else { break }
                self.elapsedSeconds += 0.1
            }
        }

        activeGenerationTask = Task { [weak self] in
            guard let self else { return }
            do {
                let result = try await TryOnAPIClient.shared.executeTryOnJob(
                    portrait: targetPortrait,
                    garment: targetGarment
                ) { [weak self] stage in
                    await MainActor.run {
                        self?.currentStage = stage
                    }
                }
                guard !Task.isCancelled else { return }
                self.currentResult = result
                self.isGenerating = false
                self.timerTask?.cancel()
                self.splitCurtainPosition = 0.72
                if self.isJobRunningInBackground {
                    self.isJobRunningInBackground = false
                    self.showToast(LocalizationManager.shared.t(.progressBannerReady))
                } else {
                    self.showResultSheet = true
                }
            } catch {
                self.isGenerating = false
                self.isJobRunningInBackground = false
                self.timerTask?.cancel()
            }
        }
    }

    public func moveGenerationToBackground() {
        guard isGenerating else { return }
        isJobRunningInBackground = true
        activeTab = .explore
    }

    public func cancelGeneration() {
        activeGenerationTask?.cancel()
        activeGenerationTask = nil
        timerTask?.cancel()
        timerTask = nil
        isGenerating = false
        isJobRunningInBackground = false
    }

    // MARK: - Wardrobe & Result Actions

    public func saveCurrentResultToWardrobe() {
        guard var result = currentResult else { return }
        result.isSavedToWardrobe = true
        currentResult = result
        if !savedLooks.contains(where: { $0.id == result.id }) {
            savedLooks.insert(result, at: 0)
        }
        showToast(LocalizationManager.shared.t(.resultSavedConfirmation))
    }

    public func deleteSavedLook(_ look: TryOnResultItem) {
        savedLooks.removeAll { $0.id == look.id }
    }

    // MARK: - Auth, Privacy & Account Deletion

    public func signIn(provider: String, displayName: String, email: String) {
        _ = KeychainService.shared.saveToken("jwt_\(UUID().uuidString)", for: "auth_jwt")
        isSignedIn = true
        userDisplayName = displayName
        userEmail = email
    }

    public func signOut() {
        _ = KeychainService.shared.deleteToken(for: "auth_jwt")
        isSignedIn = false
        userDisplayName = "Atelier Guest"
        userEmail = nil
    }

    public func deleteAllUploadedPortraits() {
        portraits = EditorialCatalogSeed.defaultPortraits
        selectedPortrait = portraits[0]
        showToast(LocalizationManager.shared.t(.profileDeleteAccountConfirm))
    }

    public func deleteAccountAndAllData() {
        cancelGeneration()
        signOut()
        portraits = EditorialCatalogSeed.defaultPortraits
        selectedPortrait = portraits[0]
        savedLooks.removeAll()
        savedOutfits.removeAll()
        showToast(LocalizationManager.shared.t(.profileDeleteAccountConfirm))
    }

    public func refreshBackendStatus() async {
        let status = await TryOnAPIClient.shared.probeBackendHealth()
        backendConnected = status.connected
        aiProviderModeLabel = status.providerLabel
    }

    public func showToast(_ message: String) {
        statusToastMessage = message
        Task { @MainActor [weak self] in
            try? await Task.sleep(for: .seconds(2.6))
            if self?.statusToastMessage == message {
                self?.statusToastMessage = nil
            }
        }
    }
}
