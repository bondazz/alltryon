import SwiftUI

/// Screen 02 — Onboarding (First-Run Experience):
/// 3 concise editorial steps explaining the core loop (`Add your photo` → `Select clothing` → `See yourself wearing it`),
/// prominent Skip button, live language selector pill, and immediate Guest entry without forced registration.
public struct OnboardingView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    public let l10n: LocalizationManager
    public let onComplete: () -> Void

    @State private var currentStep: Int = 0

    public init(l10n: LocalizationManager, onComplete: @escaping () -> Void) {
        self.l10n = l10n
        self.onComplete = onComplete
    }

    private var steps: [(icon: String, title: L10nKey, body: L10nKey, tag: String)] {
        [
            ("camera.aperture", .onboardingStep1Title, .onboardingStep1Body, "PORTRAIT • VISION POSE"),
            ("hanger", .onboardingStep2Title, .onboardingStep2Body, "CURATED CATALOG & UPLOAD"),
            ("slider.horizontal.below.rectangle", .onboardingStep3Title, .onboardingStep3Body, "SPLIT-CURTAIN ATELIER")
        ]
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        ZStack {
            palette.primaryCanvas
                .ignoresSafeArea()

            VStack(spacing: 0) {
                // Top Bar: Language Pill + Skip Button (never collides on any screen width)
                HStack(spacing: 10) {
                    Menu {
                        ForEach(AppLanguage.allCases) { lang in
                            Button {
                                l10n.currentLanguage = lang
                            } label: {
                                Label(
                                    "\(lang.shortCode) — \(lang.displayName)",
                                    systemImage: l10n.currentLanguage == lang ? "checkmark.circle.fill" : "globe"
                                )
                            }
                        }
                    } label: {
                        HStack(spacing: 6) {
                            Image(systemName: "globe")
                                .font(.system(size: 12, weight: .medium))
                            Text(l10n.currentLanguage.shortCode)
                                .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                        }
                        .foregroundStyle(palette.primaryText)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 7)
                        .background(
                            Capsule().fill(palette.secondaryCanvas)
                        )
                        .overlay(
                            Capsule().strokeBorder(palette.hairlineBorder, lineWidth: 1)
                        )
                    }

                    Spacer(minLength: 8)

                    Button {
                        onComplete()
                    } label: {
                        Text(l10n.t(.onboardingSkip))
                            .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .medium))
                            .foregroundStyle(palette.secondaryText)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 8)
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, layout.horizontalPadding)
                .padding(.top, 12)

                // Scrollable Content Area so compact 4.7" screens never clip or overlap
                ScrollView(.vertical, showsIndicators: false) {
                    VStack(alignment: .leading, spacing: layout.sectionSpacing) {
                        // Brand Header
                        VStack(alignment: .leading, spacing: 6) {
                            Text(l10n.t(.appTitle))
                                .font(TryOnTheme.displayFont(size: 30, scale: layout.fontScale, weight: .regular))
                                .tracking(5)
                                .foregroundStyle(palette.primaryText)

                            Text(l10n.t(.appTagline))
                                .font(TryOnTheme.bodyFont(size: 15, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                                .editorialResponsiveText(lines: 2)
                        }
                        .padding(.top, 12)

                        // Interactive Editorial Visual Card for Active Step
                        let active = steps[currentStep]
                        ZStack {
                            RoundedRectangle(cornerRadius: TryOnTheme.canvasRadius, style: .continuous)
                                .fill(
                                    LinearGradient(
                                        colors: [palette.secondaryCanvas, palette.elevatedSurface],
                                        startPoint: .topLeading,
                                        endPoint: .bottomTrailing
                                    )
                                )

                            VStack(spacing: 16) {
                                Text(active.tag)
                                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                    .tracking(1.6)
                                    .foregroundStyle(palette.accent)
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 5)
                                    .background(Capsule().fill(palette.accent.opacity(0.12)))

                                Image(systemName: active.icon)
                                    .font(.system(size: layout.tier == .compact ? 42 : 54, weight: .ultraLight))
                                    .foregroundStyle(palette.primaryText)
                                    .frame(height: layout.tier == .compact ? 56 : 72)

                                VStack(spacing: 8) {
                                    Text(l10n.t(active.title))
                                        .font(TryOnTheme.displayFont(size: 22, scale: layout.fontScale, weight: .regular))
                                        .foregroundStyle(palette.primaryText)
                                        .multilineTextAlignment(.center)
                                        .editorialResponsiveText(lines: 2)

                                    Text(l10n.t(active.body))
                                        .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale))
                                        .foregroundStyle(palette.secondaryText)
                                        .multilineTextAlignment(.center)
                                        .editorialResponsiveText(lines: 4)
                                }
                                .padding(.horizontal, 16)
                            }
                            .padding(20)
                        }
                        .frame(minHeight: layout.heroCardHeight)
                        .overlay(
                            RoundedRectangle(cornerRadius: TryOnTheme.canvasRadius, style: .continuous)
                                .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                        )

                        // Step Indicator Pills (Tappable)
                        HStack(spacing: 8) {
                            ForEach(0..<steps.count, id: \.self) { index in
                                Button {
                                    withAnimation(.spring(response: 0.32, dampingFraction: 0.82)) {
                                        currentStep = index
                                    }
                                } label: {
                                    Capsule()
                                        .fill(index == currentStep ? palette.primaryText : palette.hairlineBorder)
                                        .frame(width: index == currentStep ? 34 : 12, height: 6)
                                }
                                .buttonStyle(.plain)
                            }
                            Spacer()
                            Text("0\(currentStep + 1) / 03")
                                .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                        }

                        // Compact 3-Step Overview List
                        VStack(spacing: 10) {
                            ForEach(0..<steps.count, id: \.self) { index in
                                let item = steps[index]
                                Button {
                                    withAnimation(.easeInOut(duration: 0.22)) {
                                        currentStep = index
                                    }
                                } label: {
                                    HStack(spacing: 12) {
                                        Image(systemName: item.icon)
                                            .font(.system(size: 15, weight: .medium))
                                            .foregroundStyle(index == currentStep ? palette.primaryCTAText : palette.primaryText)
                                            .frame(width: 34, height: 34)
                                            .background(
                                                Circle()
                                                    .fill(index == currentStep ? palette.primaryCTA : palette.secondaryCanvas)
                                            )

                                        VStack(alignment: .leading, spacing: 2) {
                                            Text(l10n.t(item.title))
                                                .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                                .foregroundStyle(palette.primaryText)
                                                .editorialResponsiveText(lines: 1)

                                            Text(l10n.t(item.body))
                                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                                                .foregroundStyle(palette.secondaryText)
                                                .editorialResponsiveText(lines: 2)
                                        }
                                        Spacer(minLength: 0)
                                    }
                                    .editorialCard(cornerRadius: 16, padding: 12)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    .padding(.horizontal, layout.horizontalPadding)
                    .padding(.bottom, 24)
                }

                // Pinned Safe-Area Bottom Action Footer
                VStack(spacing: 10) {
                    Button {
                        if currentStep < steps.count - 1 {
                            withAnimation(.spring(response: 0.32, dampingFraction: 0.84)) {
                                currentStep += 1
                            }
                        } else {
                            onComplete()
                        }
                    } label: {
                        HStack(spacing: 8) {
                            Text(currentStep < steps.count - 1 ? l10n.t(.onboardingContinue) : l10n.t(.onboardingStartStudio))
                                .font(TryOnTheme.bodyFont(size: 15, scale: layout.fontScale, weight: .semibold))
                                .editorialResponsiveText(lines: 1)
                            Image(systemName: "arrow.right")
                                .font(.system(size: 14, weight: .semibold))
                        }
                        .foregroundStyle(palette.primaryCTAText)
                        .frame(maxWidth: .infinity)
                        .frame(height: layout.primaryButtonHeight)
                        .background(
                            RoundedRectangle(cornerRadius: 16, style: .continuous)
                                .fill(palette.primaryCTA)
                        )
                    }
                    .buttonStyle(.plain)

                    Button {
                        onComplete()
                    } label: {
                        Text(l10n.t(.onboardingContinueAsGuest))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                            .foregroundStyle(palette.secondaryText)
                            .editorialResponsiveText(lines: 1)
                            .padding(.vertical, 4)
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, layout.horizontalPadding)
                .padding(.top, 10)
                .padding(.bottom, max(layout.safeAreaBottom, 16))
                .background(
                    palette.primaryCanvas
                        .overlay(alignment: .top) {
                            Rectangle()
                                .fill(palette.hairlineBorder)
                                .frame(height: 1)
                        }
                )
            }
        }
    }
}
