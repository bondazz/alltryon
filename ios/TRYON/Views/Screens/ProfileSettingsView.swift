import SwiftUI

/// Screen 10 — Profile, Privacy & Settings (`ProfileSettingsView`):
/// Provides Guest / Apple / Google / Email authentication, live 4-language selector (`AZ`, `EN`, `TR`, `RU`),
/// Appearance selector (`System`, `Light`, `Dark`), explicit Zero AI Training privacy guarantee,
/// portrait auto-delete policy, one-tap photo/account deletion, and Backend Integration Status inspector.
public struct ProfileSettingsView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    @Bindable public var viewModel: TryOnViewModel
    public let l10n: LocalizationManager

    public init(viewModel: TryOnViewModel, l10n: LocalizationManager) {
        self.viewModel = viewModel
        self.l10n = l10n
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        ScrollView(.vertical, showsIndicators: false) {
            VStack(alignment: .leading, spacing: layout.sectionSpacing) {
                // Header
                VStack(alignment: .leading, spacing: 4) {
                    Text(l10n.t(.profileTitle))
                        .font(TryOnTheme.displayFont(size: 26, scale: layout.fontScale, weight: .regular))
                        .foregroundStyle(palette.primaryText)

                    Text(l10n.t(.profileSubtitle))
                        .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                        .foregroundStyle(palette.secondaryText)
                        .editorialResponsiveText(lines: 2)
                }
                .padding(.top, 8)

                // Account & Authentication Card (Guest Mode + Sign in with Apple / Google / Email)
                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 12) {
                        Circle()
                            .fill(palette.secondaryCanvas)
                            .frame(width: 46, height: 46)
                            .overlay(
                                Image(systemName: viewModel.isSignedIn ? "person.crop.circle.badge.checkmark" : "person.crop.circle")
                                    .font(.system(size: 20, weight: .regular))
                                    .foregroundStyle(palette.primaryText)
                            )

                        VStack(alignment: .leading, spacing: 2) {
                            Text(viewModel.userDisplayName)
                                .font(TryOnTheme.bodyFont(size: 16, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryText)

                            Text(viewModel.isSignedIn ? l10n.t(.profileSignedInBadge) : l10n.t(.profileGuestBadge))
                                .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                .foregroundStyle(palette.accent)
                                .editorialResponsiveText(lines: 1)
                        }
                        Spacer()
                    }

                    if viewModel.isSignedIn {
                        Button {
                            viewModel.signOut()
                        } label: {
                            Text(l10n.t(.profileSignOut))
                                .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryText)
                                .frame(maxWidth: .infinity)
                                .frame(height: 44)
                                .background(
                                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                                        .fill(palette.secondaryCanvas)
                                )
                        }
                        .buttonStyle(.plain)
                    } else {
                        VStack(spacing: 8) {
                            authButton(
                                icon: "apple.logo",
                                title: l10n.t(.profileSignInApple),
                                isPrimary: true,
                                palette: palette
                            ) {
                                viewModel.signIn(provider: "Apple", displayName: "Atelier Member", email: "member@icloud.com")
                            }

                            HStack(spacing: 8) {
                                authButton(
                                    icon: "globe",
                                    title: l10n.t(.profileSignInGoogle),
                                    isPrimary: false,
                                    palette: palette
                                ) {
                                    viewModel.signIn(provider: "Google", displayName: "Atelier Member", email: "member@gmail.com")
                                }

                                authButton(
                                    icon: "envelope",
                                    title: l10n.t(.profileSignInEmail),
                                    isPrimary: false,
                                    palette: palette
                                ) {
                                    viewModel.signIn(provider: "Email", displayName: "Atelier Member", email: "atelier@tryon.app")
                                }
                            }
                        }
                    }
                }
                .editorialCard(cornerRadius: 20, padding: 16)

                // Live 4-Language Selector (AZ, EN, TR, RU)
                VStack(alignment: .leading, spacing: 10) {
                    Label(l10n.t(.profileLanguageSection), systemImage: "globe")
                        .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(palette.primaryText)

                    LazyVGrid(columns: layout.twoColumnGridItems, spacing: 8) {
                        ForEach(AppLanguage.allCases) { lang in
                            let isSelected = l10n.currentLanguage == lang
                            Button {
                                withAnimation(.easeInOut(duration: 0.2)) {
                                    l10n.currentLanguage = lang
                                }
                            } label: {
                                HStack {
                                    Text(lang.shortCode)
                                        .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                                    Text(lang.displayName)
                                        .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: isSelected ? .semibold : .regular))
                                        .lineLimit(1)
                                    Spacer()
                                    if isSelected {
                                        Image(systemName: "checkmark.circle.fill")
                                            .font(.system(size: 13))
                                    }
                                }
                                .foregroundStyle(isSelected ? palette.primaryCTAText : palette.primaryText)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 10)
                                .background(
                                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                                        .fill(isSelected ? palette.primaryCTA : palette.secondaryCanvas)
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .editorialCard(cornerRadius: 20, padding: 16)

                // Appearance Mode Selector (System / Light / Dark)
                VStack(alignment: .leading, spacing: 10) {
                    Label(l10n.t(.profileAppearanceSection), systemImage: "circle.lefthalf.filled")
                        .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(palette.primaryText)

                    HStack(spacing: 8) {
                        ForEach(AppearancePreference.allCases) { mode in
                            let isSelected = viewModel.appearancePreference == mode
                            Button {
                                viewModel.appearancePreference = mode
                            } label: {
                                Text(l10n.t(mode.titleKey))
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: isSelected ? .semibold : .regular))
                                    .foregroundStyle(isSelected ? palette.primaryCTAText : palette.primaryText)
                                    .editorialResponsiveText(lines: 1)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 10)
                                    .background(
                                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                                            .fill(isSelected ? palette.primaryCTA : palette.secondaryCanvas)
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .editorialCard(cornerRadius: 20, padding: 16)

                // Privacy & Photo Protection Section (Zero AI Training Guarantee + Retention Policy)
                VStack(alignment: .leading, spacing: 12) {
                    Label(l10n.t(.profilePrivacySection), systemImage: "lock.shield")
                        .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(palette.primaryText)

                    VStack(alignment: .leading, spacing: 4) {
                        Text(l10n.t(.profilePrivacyZeroTrainingTitle))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.success)
                        Text(l10n.t(.profilePrivacyZeroTrainingBody))
                            .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                            .editorialResponsiveText(lines: 4)
                    }
                    .padding(12)
                    .background(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .fill(palette.secondaryCanvas)
                    )

                    Text(l10n.t(.profileAutoDeleteSection))
                        .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(palette.secondaryText)

                    VStack(spacing: 6) {
                        ForEach(PortraitRetentionPolicy.allCases) { policy in
                            let isSelected = viewModel.retentionPolicy == policy
                            Button {
                                viewModel.retentionPolicy = policy
                            } label: {
                                HStack {
                                    Text(l10n.t(policy.titleKey))
                                        .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                                        .foregroundStyle(palette.primaryText)
                                    Spacer()
                                    Image(systemName: isSelected ? "largecircle.fill.circle" : "circle")
                                        .foregroundStyle(isSelected ? palette.primaryText : palette.secondaryText)
                                }
                                .padding(.horizontal, 12)
                                .padding(.vertical, 9)
                                .background(
                                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                                        .fill(palette.secondaryCanvas.opacity(0.6))
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }

                    // One-Tap Delete Uploaded Photos & Delete Account
                    Button {
                        viewModel.deleteAllUploadedPortraits()
                    } label: {
                        HStack {
                            Image(systemName: "trash")
                            Text(l10n.t(.profileDeleteAllPhotos))
                                .editorialResponsiveText(lines: 1)
                        }
                        .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                        .foregroundStyle(palette.danger)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                        .background(
                            RoundedRectangle(cornerRadius: 12, style: .continuous)
                                .strokeBorder(palette.danger.opacity(0.45), lineWidth: 1)
                        )
                    }
                    .buttonStyle(.plain)

                    Button {
                        viewModel.deleteAccountAndAllData()
                    } label: {
                        Text(l10n.t(.profileDeleteAccount))
                            .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.danger)
                            .editorialResponsiveText(lines: 2)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 8)
                    }
                    .buttonStyle(.plain)
                }
                .editorialCard(cornerRadius: 20, padding: 16)

                // Backend & AI Synthesis Integration Inspector
                VStack(alignment: .leading, spacing: 8) {
                    Label(l10n.t(.profileIntegrationSection), systemImage: "cpu")
                        .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(palette.primaryText)

                    HStack {
                        Text(l10n.t(.profileBackendStatus))
                            .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                        Spacer()
                        Text("http://127.0.0.1:8000/api/v1")
                            .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                            .foregroundStyle(palette.primaryText)
                    }

                    HStack {
                        Text(l10n.t(.profileAIProviderMode))
                            .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                        Spacer()
                        Text(viewModel.aiProviderModeLabel)
                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                            .foregroundStyle(palette.accent)
                            .lineLimit(1)
                    }
                }
                .editorialCard(cornerRadius: 20, padding: 16)
            }
            .padding(.horizontal, layout.horizontalPadding)
            .padding(.bottom, layout.tabBarClearance)
        }
        .task {
            await viewModel.refreshBackendStatus()
        }
    }

    @ViewBuilder
    private func authButton(
        icon: String,
        title: String,
        isPrimary: Bool,
        palette: TryOnTheme.Palette,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: icon)
                    .font(.system(size: 14, weight: .semibold))
                Text(title)
                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                    .editorialResponsiveText(lines: 1)
            }
            .foregroundStyle(isPrimary ? palette.primaryCTAText : palette.primaryText)
            .frame(maxWidth: .infinity)
            .frame(height: 44)
            .background(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .fill(isPrimary ? palette.primaryCTA : palette.secondaryCanvas)
            )
        }
        .buttonStyle(.plain)
    }
}
