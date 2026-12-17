import SwiftUI

/// Root Coordinator — 1:1 Parity with Android (`TryOnAppRoot.kt`):
/// - Cold-start silent 120fps splash video (plays ONCE per process launch, never on background resume)
/// - Burgundy Liquid Glass AuthView (Email + Google OAuth deep-link)
/// - Unified Burgundy -> White Ambient Backdrop behind all 5 pre-warmed tabs for 0ms instant switching
/// - NotificationCenterView rendered inside main shell so LiquidWaterBottomBar remains visible
/// - LiquidWaterBottomBar automatically hides when keyboard is open in Support Chat
/// - Admin Panel presented as fullScreenCover when `currentUser.isAdmin == true`
public struct RootCoordinatorView: View {
    @Bindable public var viewModel: TryOnViewModel
    @State private var isChatKeyboardOpen: Bool = false

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        ZStack {
            if viewModel.showLaunchSplash {
                LaunchView {
                    withAnimation(.easeOut(duration: 0.25)) {
                        viewModel.finishLaunch()
                    }
                }
                .transition(.opacity)
            } else if !viewModel.hasCompletedOnboarding {
                OnboardingView {
                    withAnimation(.easeOut(duration: 0.25)) {
                        viewModel.completeOnboarding()
                    }
                }
                .transition(.opacity)
            } else if !viewModel.isAuthenticated {
                AuthView(viewModel: viewModel)
                    .transition(.opacity)
            } else {
                mainAppShell
            }
        }
        .onOpenURL { url in
            viewModel.handleIncomingURL(url)
        }
        .sheet(isPresented: $viewModel.showPhotoSetupSheet) {
            PhotoSetupView(viewModel: viewModel) {
                viewModel.showPhotoSetupSheet = false
            }
        }
        .fullScreenCover(isPresented: $viewModel.showPaywallSheet) {
            SubscriptionPlansView(viewModel: viewModel) {
                viewModel.showPaywallSheet = false
            }
        }
        .fullScreenCover(isPresented: $viewModel.showAdminPanel) {
            AdminPanelView(viewModel: viewModel) {
                viewModel.showAdminPanel = false
            }
        }
    }

    private var mainAppShell: some View {
        ZStack(alignment: .bottom) {
            // Single shared Burgundy -> White Ambient Backdrop
            LiquidGlassAmbientBackdrop()

            // Pre-warmed 5-Tab ZStack for instant 0ms switching with preserved scroll & image state
            ZStack {
                StudioHomeView(viewModel: viewModel)
                    .opacity(isTabVisible(.home) ? 1 : 0)
                    .allowsHitTesting(isTabVisible(.home))

                GarmentSelectionView(viewModel: viewModel)
                    .opacity(isTabVisible(.explore) ? 1 : 0)
                    .allowsHitTesting(isTabVisible(.explore))

                TryOnStudioView(viewModel: viewModel)
                    .opacity(isTabVisible(.studio) ? 1 : 0)
                    .allowsHitTesting(isTabVisible(.studio))

                AiStylistChatView(viewModel: viewModel, isKeyboardFocused: $isChatKeyboardOpen)
                    .opacity(isTabVisible(.chat) ? 1 : 0)
                    .allowsHitTesting(isTabVisible(.chat))

                ProfileSettingsView(viewModel: viewModel)
                    .opacity(isTabVisible(.profile) ? 1 : 0)
                    .allowsHitTesting(isTabVisible(.profile))

                // Notifications Overlay INSIDE shell so bottom navbar stays visible!
                if viewModel.showNotificationScreen {
                    NotificationCenterView(viewModel: viewModel)
                        .transition(.opacity)
                }
            }

            // Hide Waterline Bottom Navbar when typing in Support Chat; show everywhere else (including Notifications!)
            let hideBottomBar = !viewModel.showNotificationScreen && viewModel.activeTab == .chat && isChatKeyboardOpen
            if !hideBottomBar {
                LiquidWaterBottomBar(activeTab: $viewModel.activeTab) { selected in
                    if viewModel.showNotificationScreen {
                        viewModel.showNotificationScreen = false
                    }
                    viewModel.activeTab = selected
                    if selected == .chat {
                        Task { await viewModel.loadSupportTickets() }
                    }
                }
                .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
    }

    private func isTabVisible(_ tab: AppTab) -> Bool {
        !viewModel.showNotificationScreen && viewModel.activeTab == tab
    }
}
