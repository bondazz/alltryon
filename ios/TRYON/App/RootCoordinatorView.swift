import SwiftUI

/// Root coordinator view managing:
/// - Screen 01 (`LaunchView`)
/// - Screen 02 (`OnboardingView`)
/// - 5-Tab Atelier Navigation Shell (`Home`, `Explore`, `Try On`, `Wardrobe`, `Profile`)
/// - Safe-area-aware floating tab bar that never collides with scrollable content
/// - Background synthesis notification pill & status toast banner
public struct RootCoordinatorView: View {
    @Environment(\.colorScheme) private var colorScheme

    @Bindable public var viewModel: TryOnViewModel
    @Bindable public var l10n: LocalizationManager

    public init(viewModel: TryOnViewModel, l10n: LocalizationManager) {
        self.viewModel = viewModel
        self.l10n = l10n
    }

    public var body: some View {
        AdaptiveScreenContainer { layout in
            let palette = TryOnTheme.palette(for: colorScheme)

            ZStack(alignment: .bottom) {
                palette.primaryCanvas
                    .ignoresSafeArea()

                if viewModel.showLaunchSplash {
                    LaunchView(l10n: l10n) {
                        withAnimation(.easeInOut(duration: 0.3)) {
                            viewModel.showLaunchSplash = false
                        }
                    }
                } else if !viewModel.hasCompletedOnboarding {
                    OnboardingView(l10n: l10n) {
                        withAnimation(.easeInOut(duration: 0.3)) {
                            viewModel.completeOnboarding()
                        }
                    }
                } else {
                    // Main 5-Tab Atelier Content
                    ZStack(alignment: .top) {
                        Group {
                            switch viewModel.activeTab {
                            case .home:
                                StudioHomeView(viewModel: viewModel, l10n: l10n)
                            case .explore:
                                GarmentSelectionView(viewModel: viewModel, l10n: l10n)
                            case .studio:
                                TryOnStudioView(viewModel: viewModel, l10n: l10n)
                            case .wardrobe:
                                WardrobeView(viewModel: viewModel, l10n: l10n)
                            case .profile:
                                ProfileSettingsView(viewModel: viewModel, l10n: l10n)
                            }
                        }
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)

                        // Floating Background Job Pill or Toast Notification
                        VStack(spacing: 8) {
                            if viewModel.isGenerating && viewModel.isJobRunningInBackground {
                                Button {
                                    viewModel.isJobRunningInBackground = false
                                    viewModel.activeTab = .studio
                                } label: {
                                    HStack(spacing: 10) {
                                        ProgressView()
                                            .tint(palette.primaryCTAText)
                                            .scaleEffect(0.85)

                                        Text(l10n.t(.progressBannerRunning))
                                            .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                                            .foregroundStyle(palette.primaryCTAText)
                                            .lineLimit(1)

                                        Text(String(format: "%.1fs", viewModel.elapsedSeconds))
                                            .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                                            .foregroundStyle(palette.primaryCTAText.opacity(0.8))
                                    }
                                    .padding(.horizontal, 16)
                                    .padding(.vertical, 10)
                                    .background(Capsule().fill(palette.primaryCTA))
                                    .shadow(color: .black.opacity(0.18), radius: 10, y: 4)
                                }
                                .buttonStyle(.plain)
                            }

                            if let toast = viewModel.statusToastMessage {
                                HStack(spacing: 8) {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundStyle(palette.success)
                                    Text(toast)
                                        .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .medium))
                                        .foregroundStyle(palette.primaryText)
                                        .lineLimit(2)
                                }
                                .padding(.horizontal, 16)
                                .padding(.vertical, 10)
                                .background(
                                    Capsule().fill(palette.elevatedSurface)
                                )
                                .overlay(
                                    Capsule().strokeBorder(palette.hairlineBorder, lineWidth: 1)
                                )
                                .shadow(color: .black.opacity(0.14), radius: 10, y: 4)
                                .transition(.move(edge: .top).combined(with: .opacity))
                            }
                        }
                        .padding(.top, 6)
                        .padding(.horizontal, layout.horizontalPadding)
                    }

                    // Responsive Bottom Editorial Tab Bar
                    editorialTabBar(layout: layout, palette: palette)
                }
            }
            .preferredColorScheme(viewModel.appearancePreference.colorScheme)
            .sheet(isPresented: $viewModel.showPhotoSetupSheet) {
                PhotoSetupView(viewModel: viewModel, l10n: l10n)
            }
            .sheet(isPresented: $viewModel.showResultSheet) {
                if let result = viewModel.currentResult {
                    ResultPresentationView(viewModel: viewModel, result: result, l10n: l10n)
                }
            }
        }
    }

    @ViewBuilder
    private func editorialTabBar(layout: AdaptiveLayoutMetrics, palette: TryOnTheme.Palette) -> some View {
        HStack(spacing: 0) {
            ForEach(AppTab.allCases) { tab in
                let isSelected = viewModel.activeTab == tab
                let isCenterStudio = (tab == .studio)

                Button {
                    withAnimation(.spring(response: 0.28, dampingFraction: 0.84)) {
                        viewModel.activeTab = tab
                    }
                } label: {
                    VStack(spacing: 4) {
                        Image(systemName: tab.systemIcon)
                            .font(.system(size: isCenterStudio ? 17 : 15, weight: isSelected ? .semibold : .regular))
                            .foregroundStyle(
                                isCenterStudio
                                    ? (isSelected ? palette.primaryCTAText : palette.primaryText)
                                    : (isSelected ? palette.primaryText : palette.secondaryText)
                            )
                            .frame(width: isCenterStudio ? 38 : 28, height: 28)
                            .background(
                                Group {
                                    if isCenterStudio {
                                        Capsule().fill(isSelected ? palette.primaryCTA : palette.secondaryCanvas)
                                    } else {
                                        Color.clear
                                    }
                                }
                            )

                        Text(l10n.t(tab.titleKey))
                            .font(TryOnTheme.bodyFont(size: 10, scale: layout.fontScale, weight: isSelected ? .semibold : .regular))
                            .foregroundStyle(isSelected ? palette.primaryText : palette.secondaryText)
                            .lineLimit(1)
                            .minimumScaleFactor(0.75)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 10)
        .padding(.bottom, max(layout.safeAreaBottom * 0.25, 4))
        .background(
            RoundedRectangle(cornerRadius: 26, style: .continuous)
                .fill(palette.elevatedSurface.opacity(0.96))
                .overlay(
                    RoundedRectangle(cornerRadius: 26, style: .continuous)
                        .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                )
                .shadow(color: .black.opacity(0.08), radius: 14, y: 4)
        )
        .padding(.horizontal, layout.horizontalPadding)
        .padding(.bottom, 6)
    }
}
