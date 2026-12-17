import Foundation
import SwiftUI
#if canImport(UIKit)
import UIKit
#endif

/// Process-level cold-start splash guard: splash video plays ONCE per fresh process launch
/// and NEVER replays when returning from another app or background!
public enum AppSessionGuard {
    @MainActor public static var hasPlayedSplashThisProcess: Bool = false
}

/// Primary application state coordinator (`@MainActor @Observable`) synced 1:1 with Android:
/// - Real Supabase Auth (Email Sign-In/Sign-Up, Password Reset, Google OAuth deep-link callback)
/// - Keychain-persisted session tokens + live `alltryon_profiles` sync (`isAdmin`, `subscriptionPlan`, `freeTryonRemaining`, `subscriptionExpiresAt`)
/// - Tamper-proof server credit check via `alltryon_consume_tryon_credit` RPC before every Try-On generation
/// - Real Epoint.az payment checkout & server-side verification (zero client-side plan bypass)
/// - Live Support Ticket Chat backed by `alltryon_support_tickets` & `alltryon_support_messages`
/// - Dynamic `alltryon_app_config` (logo, icons, AZN pricing) & `alltryon_notifications`
/// - Full Admin Panel management
@MainActor
@Observable
public final class TryOnViewModel {
    // MARK: - App Flow & Navigation
    public var showLaunchSplash: Bool
    public var hasCompletedOnboarding: Bool
    public var isAuthenticated: Bool
    public var activeTab: AppTab = .home
    public var showNotificationScreen: Bool = false
    public var showAdminPanel: Bool = false
    public var autoDeletePhotosAfter24h: Bool

    // MARK: - Auth & User Account
    public var userId: String
    public var accessToken: String?
    public var userDisplayName: String
    public var userEmail: String?
    public var avatarPresetIndex: Int
    public var isAdmin: Bool
    public var subscriptionExpiresAt: String?
    public var authLoading: Bool = false
    public var authErrorMessage: String? = nil
    public var authInfoMessage: String? = nil
    public var statusToastMessage: String? = nil

    // MARK: - App Config (Branding & Pricing)
    public var appConfig: AppConfigRecord = .default

    // MARK: - Epoint Payment State
    public var pendingPaymentOrderId: String? = nil
    public var paymentLoading: Bool = false
    public var paymentStatusMessage: String? = nil
    public var paymentErrorMessage: String? = nil

    // MARK: - Portraits & Garments (Persistent)
    public var portraits: [UserPortrait]
    public var selectedPortrait: UserPortrait
    public var garments: [GarmentItem]
    public var selectedGarment: GarmentItem?
    public var secondaryGarment: GarmentItem? = nil
    public var tertiaryGarment: GarmentItem? = nil
    public var activeGarmentSlotIndex: Int = 1

    // MARK: - Try-On Studio & Generation State
    public var isGenerating: Bool = false
    public var generationErrorMessage: String? = nil
    public var currentResult: TryOnResultItem? = nil
    public var showPhotoSetupSheet: Bool = false
    public var showGarmentSourceSheet: Bool = false
    public var showPaywallSheet: Bool = false
    public var freeTryOnRemaining: Int
    public var subscriptionPlan: SubscriptionPlanTier

    // MARK: - Wardrobe, Notifications & Live Support
    public var savedLooks: [TryOnResultItem] = []
    public var savedOutfits: [SavedOutfitCombination] = []
    public var elapsedSeconds: Double = 0.0
    public var currentStage: TryOnPipelineStage = .poseDetection
    public var notifications: [AppNotification] = []

    public var supportTickets: [SupportTicket] = []
    public var activeSupportTicket: SupportTicket? = nil
    public var supportMessages: [SupportMessage] = []
    public var supportLoading: Bool = false
    public var supportErrorMessage: String? = nil

    // MARK: - Admin State
    public var adminProfiles: [UserProfileRecord] = []
    public var adminPayments: [PaymentRecord] = []
    public var adminTickets: [SupportTicket] = []
    public var adminLoading: Bool = false
    public var adminFeedbackMessage: String? = nil

    private var activeGenerationTask: Task<Void, Never>?

    private enum Keys {
        static let onboarding = "com.tryon.atelier.hasCompletedOnboarding"
        static let authenticated = "com.tryon.atelier.isAuthenticated"
        static let userId = "com.tryon.atelier.userId"
        static let displayName = "com.tryon.atelier.displayName"
        static let email = "com.tryon.atelier.email"
        static let avatarIndex = "com.tryon.atelier.avatarPresetIndex"
        static let autoDelete24h = "com.tryon.atelier.autoDelete24h"
        static let portraitsData = "com.tryon.atelier.savedPortraits"
        static let garmentsData = "com.tryon.atelier.savedGarments"
        static let freeCredits = "com.tryon.atelier.freeTryOnRemaining"
        static let subPlan = "com.tryon.atelier.subscriptionPlan"
        static let subExpires = "com.tryon.atelier.subscriptionExpiresAt"
        static let isAdmin = "com.tryon.atelier.isAdmin"
        static let pendingOrderId = "com.tryon.atelier.pendingOrderId"
        static let keychainAccessToken = "alltryon_access_token"
        static let keychainRefreshToken = "alltryon_refresh_token"
    }

    public init(skipSplashForTesting: Bool = false) {
        let ud = UserDefaults.standard

        if skipSplashForTesting || AppSessionGuard.hasPlayedSplashThisProcess {
            self.showLaunchSplash = false
        } else {
            self.showLaunchSplash = true
            AppSessionGuard.hasPlayedSplashThisProcess = true
        }

        self.hasCompletedOnboarding = ud.bool(forKey: Keys.onboarding)
        let savedToken = KeychainService.shared.readToken(for: Keys.keychainAccessToken)
        self.accessToken = savedToken
        self.isAuthenticated = ud.bool(forKey: Keys.authenticated) && !(savedToken ?? "").isEmpty

        let resolvedUserId = ud.string(forKey: Keys.userId) ?? ""
        self.userId = resolvedUserId
        self.userDisplayName = ud.string(forKey: Keys.displayName) ?? "Member"
        self.userEmail = ud.string(forKey: Keys.email)
        self.isAdmin = ud.bool(forKey: Keys.isAdmin)
        self.subscriptionExpiresAt = ud.string(forKey: Keys.subExpires)
        self.pendingPaymentOrderId = ud.string(forKey: Keys.pendingOrderId)

        self.autoDeletePhotosAfter24h = ud.bool(forKey: Keys.autoDelete24h)
        self.freeTryOnRemaining = max(0, ud.integer(forKey: Keys.freeCredits))
        self.subscriptionPlan = SubscriptionPlanTier(rawValue: ud.string(forKey: Keys.subPlan) ?? "free") ?? .free

        let savedAvatar = ud.integer(forKey: Keys.avatarIndex)
        if (1...12).contains(savedAvatar) {
            self.avatarPresetIndex = savedAvatar
        } else {
            let randomIdx = AvatarPresets.randomIndex()
            self.avatarPresetIndex = randomIdx
            ud.set(randomIdx, forKey: Keys.avatarIndex)
        }

        let loadedPortraits = Self.loadCodable([UserPortrait].self, key: Keys.portraitsData) ?? []
        self.portraits = loadedPortraits
        self.selectedPortrait = loadedPortraits.first ?? UserPortrait(
            id: "default-studio-model",
            title: "Model",
            isSampleModel: true
        )

        let loadedGarments = Self.loadCodable([GarmentItem].self, key: Keys.garmentsData) ?? []
        self.garments = loadedGarments
        self.selectedGarment = loadedGarments.first

        // Hydrate live app config, profile, notifications, and support tickets
        Task {
            await loadAppConfig()
            if self.isAuthenticated {
                await refreshUserProfile()
                await loadNotifications()
                await loadSupportTickets()
            }
        }
    }

    // MARK: - Computed Properties

    public var unreadNotificationsCount: Int {
        notifications.filter { !$0.isRead }.count
    }

    public var favoriteGarments: [GarmentItem] {
        garments.filter(\.isFavorite)
    }

    public func priceAzn(for plan: SubscriptionPlanTier) -> Double {
        switch plan {
        case .free: return 0.0
        case .weekly: return appConfig.weeklyPriceAzn
        case .monthly: return appConfig.monthlyPriceAzn
        case .yearly: return appConfig.yearlyPriceAzn
        }
    }

    public func formattedPriceAzn(for plan: SubscriptionPlanTier) -> String {
        if plan == .free { return "0 AZN" }
        return String(format: "%.2f AZN", priceAzn(for: plan))
    }

    // MARK: - Splash & Onboarding

    public func finishLaunch() {
        AppSessionGuard.hasPlayedSplashThisProcess = true
        showLaunchSplash = false
    }

    public func completeOnboarding() {
        hasCompletedOnboarding = true
        UserDefaults.standard.set(true, forKey: Keys.onboarding)
    }

    // MARK: - Deep Links (Google OAuth & Epoint Payment Callback)

    public func handleIncomingURL(_ url: URL) {
        guard url.scheme?.lowercased() == "alltryon" else { return }
        let host = url.host?.lowercased() ?? ""

        if host == "auth-callback" {
            handleOAuthCallback(url: url)
        } else if host == "payment-result" {
            let comps = URLComponents(url: url, resolvingAgainstBaseURL: false)
            let orderIdFromQuery = comps?.queryItems?.first(where: { $0.name == "order_id" })?.value
            let resolvedOrderId = (orderIdFromQuery?.isEmpty == false) ? orderIdFromQuery : pendingPaymentOrderId
            if let orderId = resolvedOrderId, !orderId.isEmpty {
                verifyEpointPayment(orderId: orderId)
            }
        }
    }

    // MARK: - Auth (Real Supabase Auth + Google OAuth)

    public func signIn(email: String, password: String) {
        let trimmedEmail = email.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedEmail.isEmpty, !password.isEmpty else {
            authErrorMessage = LocalizationManager.shared.t(.authErrorEmptyFields)
            return
        }
        authErrorMessage = nil
        authInfoMessage = nil
        authLoading = true
        Task {
            do {
                let session = try await SupabaseService.shared.signIn(email: trimmedEmail, password: password)
                await completeAuthenticatedSession(session, isNewRegistration: false)
            } catch {
                authErrorMessage = error.localizedDescription
            }
            authLoading = false
        }
    }

    public func signUp(fullName: String, email: String, password: String) {
        let trimmedEmail = email.trimmingCharacters(in: .whitespacesAndNewlines)
        let trimmedName = fullName.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedName.isEmpty, !trimmedEmail.isEmpty, password.count >= 6 else {
            authErrorMessage = LocalizationManager.shared.t(.authErrorInvalidSignUp)
            return
        }
        authErrorMessage = nil
        authInfoMessage = nil
        authLoading = true
        Task {
            do {
                let session = try await SupabaseService.shared.signUp(fullName: trimmedName, email: trimmedEmail, password: password)
                await completeAuthenticatedSession(session, isNewRegistration: true)
            } catch {
                authErrorMessage = error.localizedDescription
            }
            authLoading = false
        }
    }

    public func signInWithGoogle() {
        authErrorMessage = nil
        authInfoMessage = nil
        #if canImport(UIKit)
        if let url = URL(string: SupabaseConfig.googleOAuthURL) {
            UIApplication.shared.open(url)
        }
        #endif
    }

    public func handleOAuthCallback(url: URL) {
        let params = extractURLParams(from: url)
        guard let token = params["access_token"], !token.isEmpty else {
            if let errDesc = params["error_description"] ?? params["error"] {
                authErrorMessage = errDesc.removingPercentEncoding ?? errDesc
            }
            return
        }
        let refreshToken = params["refresh_token"]
        authLoading = true
        authErrorMessage = nil
        Task {
            do {
                let session = try await SupabaseService.shared.fetchUserFromAccessToken(
                    accessToken: token,
                    refreshToken: refreshToken
                )
                await completeAuthenticatedSession(session, isNewRegistration: false)
            } catch {
                authErrorMessage = error.localizedDescription
            }
            authLoading = false
        }
    }

    public func resetPassword(email: String) {
        let trimmed = email.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else {
            authErrorMessage = LocalizationManager.shared.t(.authErrorEmptyFields)
            return
        }
        authErrorMessage = nil
        authInfoMessage = nil
        authLoading = true
        Task {
            do {
                try await SupabaseService.shared.resetPassword(email: trimmed)
                authInfoMessage = "\(LocalizationManager.shared.t(.authResetLinkSent)) (\(trimmed))"
            } catch {
                authErrorMessage = error.localizedDescription
            }
            authLoading = false
        }
    }

    public func signOut() {
        isAuthenticated = false
        accessToken = nil
        isAdmin = false
        subscriptionPlan = .free
        freeTryOnRemaining = 0
        subscriptionExpiresAt = nil
        showAdminPanel = false
        showNotificationScreen = false
        activeSupportTicket = nil
        supportTickets = []
        supportMessages = []
        notifications = []

        KeychainService.shared.deleteToken(for: Keys.keychainAccessToken)
        KeychainService.shared.deleteToken(for: Keys.keychainRefreshToken)

        let ud = UserDefaults.standard
        ud.set(false, forKey: Keys.authenticated)
        ud.set(false, forKey: Keys.isAdmin)
        ud.removeObject(forKey: Keys.subExpires)
    }

    private func completeAuthenticatedSession(_ session: SupabaseAuthSession, isNewRegistration: Bool) async {
        userId = session.userId
        accessToken = session.accessToken
        userEmail = session.email
        userDisplayName = session.fullName
        isAuthenticated = true
        hasCompletedOnboarding = true

        KeychainService.shared.saveToken(session.accessToken, for: Keys.keychainAccessToken)
        if let refresh = session.refreshToken, !refresh.isEmpty {
            KeychainService.shared.saveToken(refresh, for: Keys.keychainRefreshToken)
        }

        let ud = UserDefaults.standard
        ud.set(true, forKey: Keys.authenticated)
        ud.set(true, forKey: Keys.onboarding)
        ud.set(session.userId, forKey: Keys.userId)
        ud.set(session.fullName, forKey: Keys.displayName)
        ud.set(session.email, forKey: Keys.email)

        if isNewRegistration {
            let randomAvatar = AvatarPresets.randomIndex()
            avatarPresetIndex = randomAvatar
            autoDeletePhotosAfter24h = false
            ud.set(randomAvatar, forKey: Keys.avatarIndex)
            ud.set(false, forKey: Keys.autoDelete24h)
        }

        // Upsert safe user preference fields, then fetch authoritative server profile (credits, plan, isAdmin)
        await SupabaseService.shared.upsertProfilePreferences(
            userId: userId,
            email: session.email,
            fullName: userDisplayName,
            avatarIndex: avatarPresetIndex,
            autoDelete24h: autoDeletePhotosAfter24h,
            accessToken: session.accessToken
        )
        await refreshUserProfile()
        await loadAppConfig()
        await loadNotifications()
        await loadSupportTickets()
    }

    public func refreshUserProfile() async {
        guard !userId.isEmpty, let token = accessToken, !token.isEmpty else { return }
        guard let profile = await SupabaseService.shared.fetchProfile(userId: userId, accessToken: token) else { return }

        userDisplayName = profile.fullName.isEmpty ? userDisplayName : profile.fullName
        if !profile.email.isEmpty { userEmail = profile.email }
        if (1...12).contains(profile.avatarIndex) { avatarPresetIndex = profile.avatarIndex }
        autoDeletePhotosAfter24h = profile.autoDelete24h
        freeTryOnRemaining = max(0, profile.freeTryonRemaining)
        subscriptionPlan = SubscriptionPlanTier(rawValue: profile.subscriptionPlan) ?? .free
        subscriptionExpiresAt = profile.subscriptionExpiresAt
        isAdmin = profile.isAdmin

        let ud = UserDefaults.standard
        ud.set(userDisplayName, forKey: Keys.displayName)
        if let email = userEmail { ud.set(email, forKey: Keys.email) }
        ud.set(avatarPresetIndex, forKey: Keys.avatarIndex)
        ud.set(autoDeletePhotosAfter24h, forKey: Keys.autoDelete24h)
        ud.set(freeTryOnRemaining, forKey: Keys.freeCredits)
        ud.set(subscriptionPlan.rawValue, forKey: Keys.subPlan)
        ud.set(subscriptionExpiresAt, forKey: Keys.subExpires)
        ud.set(isAdmin, forKey: Keys.isAdmin)
    }

    public func loadAppConfig() async {
        let fetched = await SupabaseService.shared.fetchAppConfig(accessToken: accessToken)
        appConfig = fetched
    }

    // MARK: - Epoint.az Payment Checkout & Server-Side Verification

    public func startEpointCheckout(plan: SubscriptionPlanTier, languageCode: String) {
        guard plan != .free, !paymentLoading else { return }
        paymentErrorMessage = nil
        paymentStatusMessage = nil
        paymentLoading = true

        Task {
            do {
                let res = try await SupabaseService.shared.createEpointPayment(
                    planTier: plan.rawValue,
                    language: languageCode,
                    accessToken: accessToken
                )
                if res.ok, let orderId = res.orderId, let urlStr = res.redirectUrl, let url = URL(string: urlStr) {
                    pendingPaymentOrderId = orderId
                    UserDefaults.standard.set(orderId, forKey: Keys.pendingOrderId)
                    #if canImport(UIKit)
                    await MainActor.run {
                        UIApplication.shared.open(url)
                    }
                    #endif
                } else {
                    paymentErrorMessage = res.error ?? LocalizationManager.shared.t(.plansPaymentInitFailed)
                }
            } catch {
                paymentErrorMessage = error.localizedDescription
            }
            paymentLoading = false
        }
    }

    public func verifyEpointPayment(orderId: String? = nil) {
        let targetOrder = orderId ?? pendingPaymentOrderId
        guard let resolvedOrder = targetOrder, !resolvedOrder.isEmpty, !paymentLoading else { return }
        paymentErrorMessage = nil
        paymentStatusMessage = nil
        paymentLoading = true

        Task {
            do {
                let res = try await SupabaseService.shared.verifyEpointPayment(
                    orderId: resolvedOrder,
                    accessToken: accessToken
                )
                if res.paid {
                    pendingPaymentOrderId = nil
                    UserDefaults.standard.removeObject(forKey: Keys.pendingOrderId)
                    await refreshUserProfile()
                    paymentStatusMessage = LocalizationManager.shared.t(.plansPaymentVerified)
                    showPaywallSheet = false
                } else {
                    paymentErrorMessage = res.error ?? LocalizationManager.shared.t(.plansPaymentPending)
                }
            } catch {
                paymentErrorMessage = error.localizedDescription
            }
            paymentLoading = false
        }
    }

    // MARK: - Avatar & Preferences

    public func selectAvatarPreset(_ index: Int) {
        let clamped = max(1, min(12, index))
        avatarPresetIndex = clamped
        UserDefaults.standard.set(clamped, forKey: Keys.avatarIndex)
        Task {
            await SupabaseService.shared.upsertProfilePreferences(
                userId: userId,
                email: userEmail ?? "",
                fullName: userDisplayName,
                avatarIndex: clamped,
                autoDelete24h: autoDeletePhotosAfter24h,
                accessToken: accessToken
            )
        }
    }

    public func toggleAutoDelete24h(_ enabled: Bool) {
        autoDeletePhotosAfter24h = enabled
        UserDefaults.standard.set(enabled, forKey: Keys.autoDelete24h)
        Task {
            await SupabaseService.shared.upsertProfilePreferences(
                userId: userId,
                email: userEmail ?? "",
                fullName: userDisplayName,
                avatarIndex: avatarPresetIndex,
                autoDelete24h: enabled,
                accessToken: accessToken
            )
        }
    }

    // MARK: - Portraits CRUD

    public func addPortrait(imageData: Data, title: String = "Model") {
        let portraitId = UUID().uuidString
        let portrait = UserPortrait(
            id: portraitId,
            title: title,
            isSampleModel: false,
            imageData: imageData
        )
        portraits.insert(portrait, at: 0)
        selectedPortrait = portrait
        persistPortraits()

        Task {
            let key = CloudflareR2Service.shared.makeUserScopedKey(folder: "portraits", displayName: userDisplayName)
            if let url = try? await CloudflareR2Service.shared.uploadFile(key: key, data: imageData) {
                if let idx = portraits.firstIndex(where: { $0.id == portraitId }) {
                    portraits[idx].remoteImageUrl = url
                    if selectedPortrait.id == portraitId {
                        selectedPortrait.remoteImageUrl = url
                    }
                    persistPortraits()
                }
                await SupabaseService.shared.insertPortrait(
                    id: portraitId,
                    userId: userId,
                    title: title,
                    imageUrl: url,
                    accessToken: accessToken
                )
            }
        }
    }

    public func selectPortrait(_ portrait: UserPortrait) {
        selectedPortrait = portrait
    }

    public func deletePortrait(id: String) {
        portraits.removeAll { $0.id == id }
        if selectedPortrait.id == id {
            selectedPortrait = portraits.first ?? UserPortrait(
                id: "default-studio-model",
                title: "Model",
                isSampleModel: true
            )
        }
        persistPortraits()
        Task {
            await SupabaseService.shared.deletePortrait(id: id, accessToken: accessToken)
        }
    }

    // MARK: - Garments CRUD

    public func addCustomGarment(imageData: Data, assignToActiveSlot: Bool = false) {
        let garmentId = UUID().uuidString
        let newGarment = GarmentItem(
            id: garmentId,
            sku: "CUSTOM-\(Int.random(in: 1000...9999))",
            brandName: "alltryon",
            nameByLang: ["az": "Geyim", "en": "Garment", "tr": "Kıyafet", "ru": "Одежда"],
            category: .tops,
            fabricComposition: "",
            fitProfile: "",
            drapeNotes: "",
            colorwayName: "",
            primaryHex: 0x4D0D1E,
            secondaryHex: 0x6F1B31,
            accentHex: 0xE495AA,
            silhouetteSymbol: "tshirt",
            isFavorite: false,
            isUserUploaded: true,
            customImageData: imageData,
            createdAt: .now
        )
        garments.insert(newGarment, at: 0)
        if assignToActiveSlot {
            assignGarmentToSlot(newGarment, slot: activeGarmentSlotIndex)
        } else if selectedGarment == nil {
            selectedGarment = newGarment
        }
        persistGarments()

        Task {
            let key = CloudflareR2Service.shared.makeUserScopedKey(folder: "garments", displayName: userDisplayName)
            if let url = try? await CloudflareR2Service.shared.uploadFile(key: key, data: imageData) {
                if let idx = garments.firstIndex(where: { $0.id == garmentId }) {
                    garments[idx].remoteImageUrl = url
                    persistGarments()
                }
                await SupabaseService.shared.insertGarment(
                    id: garmentId,
                    userId: userId,
                    title: "Garment",
                    imageUrl: url,
                    accessToken: accessToken
                )
            }
        }
    }

    public func assignGarmentToSlot(_ garment: GarmentItem, slot: Int) {
        switch slot {
        case 2: secondaryGarment = garment
        case 3: tertiaryGarment = garment
        default: selectedGarment = garment
        }
    }

    public func removeGarmentFromSlot(_ slot: Int) {
        switch slot {
        case 2: secondaryGarment = nil
        case 3: tertiaryGarment = nil
        default: selectedGarment = nil
        }
    }

    public func selectGarmentForStudio(_ garment: GarmentItem) {
        assignGarmentToSlot(garment, slot: activeGarmentSlotIndex)
        activeTab = .studio
    }

    public func toggleFavorite(for garmentId: String) {
        guard let idx = garments.firstIndex(where: { $0.id == garmentId }) else { return }
        garments[idx].isFavorite.toggle()
        persistGarments()
    }

    public func deleteGarment(id: String) {
        garments.removeAll { $0.id == id }
        if selectedGarment?.id == id { selectedGarment = garments.first }
        if secondaryGarment?.id == id { secondaryGarment = nil }
        if tertiaryGarment?.id == id { tertiaryGarment = nil }
        persistGarments()
        Task {
            await SupabaseService.shared.deleteGarment(id: id, accessToken: accessToken)
        }
    }

    // MARK: - Try-On Generation (Tamper-Proof Server Credit RPC First!)

    public func generateTryOn() {
        guard !isGenerating else { return }
        generationErrorMessage = nil

        guard let primaryGarment = selectedGarment else {
            generationErrorMessage = LocalizationManager.shared.t(.studioErrorSelectGarment)
            return
        }

        let personData: Data? = selectedPortrait.imageData ?? Self.loadAssetImageData("slide_before")
        guard let modelBytes = personData else {
            generationErrorMessage = LocalizationManager.shared.t(.studioErrorNoPortrait)
            return
        }

        var garmentBytesList: [Data] = []
        for g in [primaryGarment, secondaryGarment, tertiaryGarment].compactMap({ $0 }) {
            if let data = g.customImageData {
                garmentBytesList.append(data)
            }
        }
        guard !garmentBytesList.isEmpty else {
            generationErrorMessage = LocalizationManager.shared.t(.studioErrorNoGarmentImage)
            return
        }

        isGenerating = true
        let startTime = Date()

        activeGenerationTask?.cancel()
        activeGenerationTask = Task {
            do {
                // 1. Tamper-proof server-side credit check & deduction via RPC
                let credit = try await SupabaseService.shared.consumeTryOnCredit(accessToken: accessToken)
                freeTryOnRemaining = max(0, credit.remaining)
                if let resolvedPlan = SubscriptionPlanTier(rawValue: credit.plan) {
                    subscriptionPlan = resolvedPlan
                }
                UserDefaults.standard.set(freeTryOnRemaining, forKey: Keys.freeCredits)
                UserDefaults.standard.set(subscriptionPlan.rawValue, forKey: Keys.subPlan)

                if !credit.allowed {
                    isGenerating = false
                    showPaywallSheet = true
                    return
                }

                // 2. Authorized! Run image synthesis
                let generatedBytes = try await OpenAiTryOnService.shared.generateTryOn(
                    personImageData: modelBytes,
                    garmentImagesData: garmentBytesList,
                    isUpperBody: false
                )

                let elapsedMs = Int(Date().timeIntervalSince(startTime) * 1000)
                let resultId = UUID().uuidString

                let uploadKey = CloudflareR2Service.shared.makeUserScopedKey(folder: "results", displayName: userDisplayName)
                let uploadedUrl = try? await CloudflareR2Service.shared.uploadFile(key: uploadKey, data: generatedBytes)

                let result = TryOnResultItem(
                    id: resultId,
                    jobId: "job-\(Int(Date().timeIntervalSince1970))",
                    portrait: selectedPortrait,
                    garment: primaryGarment,
                    createdAt: .now,
                    processingDurationMs: elapsedMs,
                    providerName: "alltryon",
                    qualityScore: 0.99,
                    isSavedToWardrobe: false,
                    resultImageData: generatedBytes,
                    resultImageUrl: uploadedUrl
                )
                currentResult = result
                isGenerating = false

                if let url = uploadedUrl {
                    await SupabaseService.shared.insertTryOnResult(
                        id: resultId,
                        userId: userId,
                        portraitId: selectedPortrait.id,
                        garmentId: primaryGarment.id,
                        resultImageUrl: url,
                        accessToken: accessToken
                    )
                }
            } catch {
                if !Task.isCancelled {
                    generationErrorMessage = error.localizedDescription
                    isGenerating = false
                }
            }
        }
    }

    public func cancelGeneration() {
        activeGenerationTask?.cancel()
        isGenerating = false
        generationErrorMessage = nil
    }

    public func saveCurrentResultToWardrobe() {
        guard var res = currentResult else { return }
        res.isSavedToWardrobe = true
        currentResult = res
        if !savedLooks.contains(where: { $0.id == res.id }) {
            savedLooks.insert(res, at: 0)
        }
    }

    // MARK: - Live Notifications

    public func loadNotifications() async {
        guard !userId.isEmpty else { return }
        let fetched = await SupabaseService.shared.fetchNotifications(userId: userId, accessToken: accessToken)
        notifications = fetched
    }

    public func markAllNotificationsRead() {
        let unreadIds = notifications.filter { !$0.isRead }.map(\.id)
        for i in notifications.indices {
            notifications[i].isRead = true
        }
        Task {
            for id in unreadIds {
                await SupabaseService.shared.markNotificationRead(id: id, accessToken: accessToken)
            }
        }
    }

    public func handleNotificationTap(_ notif: AppNotification) {
        if let idx = notifications.firstIndex(where: { $0.id == notif.id }) {
            notifications[idx].isRead = true
        }
        showNotificationScreen = false
        if let tab = AppTab(rawValue: notif.targetTab) {
            activeTab = tab
        }
        Task {
            await SupabaseService.shared.markNotificationRead(id: notif.id, accessToken: accessToken)
        }
    }

    // MARK: - Live Support Ticket Chat

    public func loadSupportTickets() async {
        guard !userId.isEmpty else { return }
        supportLoading = true
        let list = await SupabaseService.shared.fetchSupportTickets(
            userId: userId,
            isAdmin: false,
            accessToken: accessToken
        )
        supportTickets = list
        supportLoading = false
    }

    public func createSupportTicket(subject: String, initialMessage: String) {
        let cleanSubject = subject.trimmingCharacters(in: .whitespacesAndNewlines)
        let cleanMsg = initialMessage.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanSubject.isEmpty, !cleanMsg.isEmpty else { return }
        supportLoading = true
        supportErrorMessage = nil

        Task {
            do {
                let created = try await SupabaseService.shared.createSupportTicket(
                    userId: userId,
                    userEmail: userEmail ?? "",
                    userName: userDisplayName,
                    subject: cleanSubject,
                    initialMessage: cleanMsg,
                    accessToken: accessToken
                )
                supportTickets.insert(created, at: 0)
                activeSupportTicket = created
                await refreshActiveTicketMessages()
            } catch {
                supportErrorMessage = error.localizedDescription
            }
            supportLoading = false
        }
    }

    public func openSupportTicket(_ ticket: SupportTicket) {
        activeSupportTicket = ticket
        supportMessages = []
        Task {
            await refreshActiveTicketMessages()
        }
    }

    public func refreshActiveTicketMessages() async {
        guard let ticket = activeSupportTicket else { return }
        let msgs = await SupabaseService.shared.fetchSupportMessages(
            ticketId: ticket.id,
            accessToken: accessToken
        )
        supportMessages = msgs
    }

    public func sendSupportMessage(body: String) {
        let trimmed = body.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty, let ticket = activeSupportTicket else { return }
        Task {
            do {
                let sent = try await SupabaseService.shared.sendSupportMessage(
                    ticketId: ticket.id,
                    senderId: userId,
                    senderRole: "user",
                    body: trimmed,
                    accessToken: accessToken
                )
                supportMessages.append(sent)
            } catch {
                supportErrorMessage = error.localizedDescription
            }
        }
    }

    // MARK: - Admin Panel Operations

    public func loadAdminDashboard() async {
        guard isAdmin else { return }
        adminLoading = true
        async let profilesTask = SupabaseService.shared.adminFetchAllProfiles(accessToken: accessToken)
        async let paymentsTask = SupabaseService.shared.adminFetchAllPayments(accessToken: accessToken)
        async let ticketsTask = SupabaseService.shared.fetchSupportTickets(userId: userId, isAdmin: true, accessToken: accessToken)
        async let configTask = SupabaseService.shared.fetchAppConfig(accessToken: accessToken)

        adminProfiles = await profilesTask
        adminPayments = await paymentsTask
        adminTickets = await ticketsTask
        appConfig = await configTask
        adminLoading = false
    }

    public func adminUpdateUserPlan(targetUserId: String, plan: SubscriptionPlanTier, freeCredits: Int) async {
        guard isAdmin else { return }
        do {
            try await SupabaseService.shared.adminUpdateUserProfile(
                userId: targetUserId,
                subscriptionPlan: plan.rawValue,
                freeTryonRemaining: freeCredits,
                accessToken: accessToken
            )
            if let idx = adminProfiles.firstIndex(where: { $0.id == targetUserId }) {
                adminProfiles[idx].subscriptionPlan = plan.rawValue
                adminProfiles[idx].freeTryonRemaining = freeCredits
            }
            if targetUserId == userId {
                await refreshUserProfile()
            }
            adminFeedbackMessage = LocalizationManager.shared.t(.adminSavedSuccess)
        } catch {
            adminFeedbackMessage = error.localizedDescription
        }
    }

    public func adminToggleTicketStatus(_ ticket: SupportTicket) async {
        guard isAdmin else { return }
        let nextStatus = ticket.isResolved ? "open" : "resolved"
        do {
            try await SupabaseService.shared.adminUpdateTicketStatus(
                ticketId: ticket.id,
                status: nextStatus,
                accessToken: accessToken
            )
            if let idx = adminTickets.firstIndex(where: { $0.id == ticket.id }) {
                adminTickets[idx].status = nextStatus
            }
            adminFeedbackMessage = LocalizationManager.shared.t(.adminSavedSuccess)
        } catch {
            adminFeedbackMessage = error.localizedDescription
        }
    }

    public func adminReplyToTicket(ticketId: String, body: String) async -> SupportMessage? {
        guard isAdmin else { return nil }
        let trimmed = body.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }
        do {
            return try await SupabaseService.shared.sendSupportMessage(
                ticketId: ticketId,
                senderId: userId,
                senderRole: "admin",
                body: trimmed,
                accessToken: accessToken
            )
        } catch {
            adminFeedbackMessage = error.localizedDescription
            return nil
        }
    }

    public func adminSendNotification(userId targetUserId: String?, title: String, body: String, type: String, targetTab: String) async {
        guard isAdmin else { return }
        do {
            try await SupabaseService.shared.adminSendNotification(
                userId: targetUserId,
                title: title,
                body: body,
                type: type,
                targetTab: targetTab,
                accessToken: accessToken
            )
            adminFeedbackMessage = LocalizationManager.shared.t(.adminNotificationSent)
            await loadNotifications()
        } catch {
            adminFeedbackMessage = error.localizedDescription
        }
    }

    public func adminUploadBrandingAsset(folder: String, imageData: Data) async -> String? {
        guard isAdmin else { return nil }
        let key = CloudflareR2Service.shared.makeUserScopedKey(folder: "branding/\(folder)", displayName: "alltryon", ext: "png")
        return try? await CloudflareR2Service.shared.uploadFile(key: key, data: imageData, mimeType: "image/png")
    }

    public func adminSaveAppConfig(_ updated: AppConfigRecord) async {
        guard isAdmin else { return }
        do {
            try await SupabaseService.shared.adminUpdateAppConfig(updated, accessToken: accessToken)
            appConfig = updated
            adminFeedbackMessage = LocalizationManager.shared.t(.adminSavedSuccess)
        } catch {
            adminFeedbackMessage = error.localizedDescription
        }
    }

    // MARK: - Studio Helpers & Data Management

    public func openStudio(with garment: GarmentItem? = nil, portrait: UserPortrait? = nil) {
        if let garment { selectedGarment = garment }
        if let portrait { selectedPortrait = portrait }
        activeTab = .studio
    }

    public func deleteSavedLook(_ look: TryOnResultItem) {
        savedLooks.removeAll { $0.id == look.id }
    }

    public func showToast(_ message: String) {
        statusToastMessage = message
    }

    public func moveGenerationToBackground() {}

    public func clearAllPersonalData() {
        portraits.removeAll()
        garments.removeAll()
        savedLooks.removeAll()
        currentResult = nil
        selectedGarment = nil
        secondaryGarment = nil
        tertiaryGarment = nil
        persistPortraits()
        persistGarments()
    }

    // MARK: - Local Persistence & URL Parsing Helpers

    private func extractURLParams(from url: URL) -> [String: String] {
        var result: [String: String] = [:]
        if let comps = URLComponents(url: url, resolvingAgainstBaseURL: false) {
            for item in comps.queryItems ?? [] {
                if let val = item.value {
                    result[item.name] = val
                }
            }
            if let fragment = comps.fragment, !fragment.isEmpty {
                for pair in fragment.split(separator: "&") {
                    let parts = pair.split(separator: "=", maxSplits: 1)
                    if parts.count == 2 {
                        let k = String(parts[0])
                        let v = String(parts[1]).removingPercentEncoding ?? String(parts[1])
                        result[k] = v
                    }
                }
            }
        }
        return result
    }

    private func persistPortraits() {
        Self.saveCodable(portraits, key: Keys.portraitsData)
    }

    private func persistGarments() {
        Self.saveCodable(garments, key: Keys.garmentsData)
    }

    private static func saveCodable<T: Encodable>(_ value: T, key: String) {
        if let data = try? JSONEncoder().encode(value) {
            UserDefaults.standard.set(data, forKey: key)
        }
    }

    private static func loadCodable<T: Decodable>(_ type: T.Type, key: String) -> T? {
        guard let data = UserDefaults.standard.data(forKey: key) else { return nil }
        return try? JSONDecoder().decode(type, from: data)
    }

    private static func loadAssetImageData(_ name: String) -> Data? {
        #if canImport(UIKit)
        return UIImage(named: name)?.jpegData(compressionQuality: 0.9)
        #else
        return nil
        #endif
    }
}
