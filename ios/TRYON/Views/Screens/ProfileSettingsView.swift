import SwiftUI

/// Screen 10: Profile & Settings — 1:1 Parity with Android:
/// - Shadow-free refined Burgundy Liquid Glass badges, crown icon box, and buttons (1pt translucent hairline borders)
/// - Appearance mode selector completely removed
/// - Admin Panel entry card visible ONLY when `viewModel.isAdmin == true`
/// - 12-Avatar Horizontal Picker, Model Photo, 4-Language Picker (AZ/EN/TR/RU), Privacy & Sign Out
public struct ProfileSettingsView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                headerSection
                identityCard
                if viewModel.isAdmin {
                    adminEntryCard
                }
                subscriptionPlanCard
                avatarPickerCard
                modelPhotoCard
                languageCard
                privacyCard
                securityFooter
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 108)
        }
        .task {
            await viewModel.refreshUserProfile()
        }
    }

    private var headerSection: some View {
        HStack(spacing: 12) {
            Button {
                viewModel.activeTab = .home
            } label: {
                LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 0) {
                    Image(systemName: "chevron.left")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(.white)
                        .frame(width: 40, height: 40)
                }
            }
            .buttonStyle(.plain)

            VStack(alignment: .leading, spacing: 1) {
                Text(l10n.t(.tabProfile))
                    .font(.system(size: 22, weight: .bold))
                    .foregroundStyle(.white)
                Text(l10n.t(.profileAccountSubtitle))
                    .font(.system(size: 13))
                    .foregroundStyle(Color.white.opacity(0.82))
            }
            Spacer()
        }
    }

    private var identityCard: some View {
        AtelierLiquidGlassCard(cornerRadius: 22) {
            HStack(spacing: 14) {
                Image(AvatarPresets.imageName(for: viewModel.avatarPresetIndex))
                    .resizable()
                    .scaledToFill()
                    .frame(width: 56, height: 56)
                    .clipShape(Circle())
                    .overlay(Circle().strokeBorder(LiquidGlassPalette.burgundyRimBright, lineWidth: 1.5))

                VStack(alignment: .leading, spacing: 4) {
                    HStack(spacing: 6) {
                        Text(viewModel.userDisplayName)
                            .font(.system(size: 17, weight: .bold))
                            .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            .lineLimit(1)

                        // Shadow-free refined Burgundy Liquid Glass badge with crisp 1pt hairline border
                        LiquidGlassSurface(cornerRadius: 10, darkTinted: true, shadowRadius: 0) {
                            Text(viewModel.isAdmin ? l10n.t(.profileAdminBadge) : l10n.t(.profileMemberBadge))
                                .font(.system(size: 9, weight: .bold))
                                .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                .padding(.horizontal, 8)
                                .padding(.vertical, 3)
                        }
                    }
                    Text(viewModel.userEmail ?? "member@alltryon.app")
                        .font(.system(size: 13))
                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                        .lineLimit(1)
                }
                Spacer()
            }
            .padding(16)
        }
    }

    private var adminEntryCard: some View {
        Button {
            viewModel.showAdminPanel = true
        } label: {
            LiquidGlassSurface(cornerRadius: 22, darkTinted: true, shadowRadius: 0) {
                HStack(spacing: 12) {
                    LiquidGlassSurface(cornerRadius: 14, darkTinted: false, shadowRadius: 0) {
                        Image(systemName: "shield.lefthalf.filled")
                            .font(.system(size: 18, weight: .semibold))
                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                            .frame(width: 44, height: 44)
                    }
                    VStack(alignment: .leading, spacing: 2) {
                        Text(l10n.t(.adminPanelTitle))
                            .font(.system(size: 15, weight: .bold))
                            .foregroundStyle(.white)
                        Text(l10n.t(.adminPanelSubtitle))
                            .font(.system(size: 12))
                            .foregroundStyle(LiquidGlassPalette.roseMutedText)
                    }
                    Spacer()
                    Image(systemName: "chevron.right")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                }
                .padding(14)
            }
        }
        .buttonStyle(.plain)
    }

    private var subscriptionPlanCard: some View {
        AtelierLiquidGlassCard(cornerRadius: 22) {
            HStack(spacing: 12) {
                // Shadow-free refined crown icon box with 1pt hairline border
                LiquidGlassSurface(cornerRadius: 14, darkTinted: true, shadowRadius: 0) {
                    Image(systemName: "crown")
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                        .frame(width: 44, height: 44)
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text(viewModel.subscriptionPlan.localizedTitle(l10n))
                        .font(.system(size: 14.5, weight: .bold))
                        .foregroundStyle(LiquidGlassPalette.obsidianInk)
                    Text(
                        viewModel.subscriptionPlan == .free
                        ? "\(viewModel.freeTryOnRemaining) / \(viewModel.appConfig.freeCreditsDefault) \(l10n.t(.plansFreeRemainingSuffix))"
                        : l10n.t(.plansUnlimitedActive)
                    )
                    .font(.system(size: 12))
                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                }
                Spacer()
                Button {
                    viewModel.showPaywallSheet = true
                } label: {
                    // Shadow-free refined Plans button with 1pt hairline border
                    LiquidGlassSurface(cornerRadius: 16, darkTinted: true, shadowRadius: 0) {
                        Text(l10n.t(.profilePlansButton))
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 7)
                    }
                }
                .buttonStyle(.plain)
            }
            .padding(14)
        }
    }

    private var avatarPickerCard: some View {
        AtelierLiquidGlassCard(cornerRadius: 22) {
            VStack(alignment: .leading, spacing: 10) {
                HStack {
                    Text(l10n.t(.profileAvatarPickerTitle))
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(LiquidGlassPalette.obsidianInk)
                    Spacer()
                    Text("\(viewModel.avatarPresetIndex) / 12")
                        .font(.system(size: 11, weight: .medium))
                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                }

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(1..<13, id: \.self) { idx in
                            avatarPresetItem(idx: idx)
                        }
                    }
                    .padding(.vertical, 2)
                }
            }
            .padding(14)
        }
    }

    @ViewBuilder
    private func avatarPresetItem(idx: Int) -> some View {
        let selected = viewModel.avatarPresetIndex == idx
        Button {
            viewModel.selectAvatarPreset(idx)
        } label: {
            ZStack(alignment: .bottomTrailing) {
                Image(AvatarPresets.imageName(for: idx))
                    .resizable()
                    .scaledToFill()
                    .frame(width: 56, height: 56)
                    .clipShape(Circle())
                    .overlay(
                        Circle().strokeBorder(
                            selected ? LiquidGlassPalette.burgundyPrimary : LiquidGlassPalette.burgundyRimBright.opacity(0.5),
                            lineWidth: selected ? 2.5 : 1
                        )
                    )
                if selected {
                    LiquidGlassSurface(cornerRadius: 9, darkTinted: true, shadowRadius: 0) {
                        Image(systemName: "checkmark")
                            .font(.system(size: 9, weight: .bold))
                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                            .frame(width: 18, height: 18)
                    }
                }
            }
        }
        .buttonStyle(.plain)
    }

    private var modelPhotoCard: some View {
        AtelierLiquidGlassCard(cornerRadius: 22) {
            HStack(spacing: 12) {
                LiquidGlassSurface(cornerRadius: 14, darkTinted: false, shadowRadius: 0) {
                    Image(systemName: "camera")
                        .font(.system(size: 18, weight: .medium))
                        .foregroundStyle(.white)
                        .frame(width: 44, height: 44)
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text(l10n.t(.profileModelPhotoTitle))
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(LiquidGlassPalette.obsidianInk)
                    Text(viewModel.selectedPortrait.title)
                        .font(.system(size: 12))
                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                }
                Spacer()
                Button {
                    viewModel.showPhotoSetupSheet = true
                } label: {
                    LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 0) {
                        Text(l10n.t(.profileChangeButton))
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 7)
                    }
                }
                .buttonStyle(.plain)
            }
            .padding(14)
        }
    }

    private var languageCard: some View {
        AtelierLiquidGlassCard(cornerRadius: 22) {
            VStack(alignment: .leading, spacing: 8) {
                Label(l10n.t(.profileLanguageSection), systemImage: "globe")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                HStack(spacing: 8) {
                    ForEach(AppLanguage.allCases) { lang in
                        glassChip(title: lang.rawValue.uppercased(), selected: l10n.currentLanguage == lang) {
                            l10n.currentLanguage = lang
                        }
                    }
                }
            }
            .padding(14)
        }
    }

    private var privacyCard: some View {
        AtelierLiquidGlassCard(cornerRadius: 22) {
            VStack(spacing: 12) {
                Toggle(isOn: Binding(
                    get: { viewModel.autoDeletePhotosAfter24h },
                    set: { viewModel.toggleAutoDelete24h($0) }
                )) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(l10n.t(.profileAutoDeleteTitle))
                            .font(.system(size: 13, weight: .medium))
                            .foregroundStyle(LiquidGlassPalette.obsidianInk)
                        Text(l10n.t(.profileAutoDeleteDesc))
                            .font(.system(size: 11))
                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                    }
                }
                .tint(LiquidGlassPalette.burgundyPrimary)

                Divider().opacity(0.4)

                Button {
                    viewModel.clearAllPersonalData()
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "trash")
                            .foregroundStyle(.red)
                        Text(l10n.t(.profileClearDataButton))
                            .font(.system(size: 13, weight: .medium))
                            .foregroundStyle(.red)
                        Spacer()
                    }
                    .padding(.vertical, 4)
                }
                .buttonStyle(.plain)

                Divider().opacity(0.4)

                Button {
                    viewModel.signOut()
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "rectangle.portrait.and.arrow.right")
                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                        Text(l10n.t(.profileSignOut))
                            .font(.system(size: 13, weight: .medium))
                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                        Spacer()
                    }
                    .padding(.vertical, 4)
                }
                .buttonStyle(.plain)
            }
            .padding(14)
        }
    }

    private var securityFooter: some View {
        HStack(spacing: 6) {
            Circle().fill(Color.green).frame(width: 6, height: 6)
            Text(l10n.t(.profileSecurityFooter))
                .font(.system(size: 11))
                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
        }
        .frame(maxWidth: .infinity)
        .padding(.top, 4)
    }

    @ViewBuilder
    private func glassChip(title: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 12, weight: selected ? .bold : .medium))
                .foregroundStyle(selected ? .white : LiquidGlassPalette.burgundyPrimary)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 9)
                .background {
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(chipGradient(selected: selected))
                }
                .overlay {
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .strokeBorder(
                            selected ? LiquidGlassPalette.burgundyRimBright.opacity(0.85) : Color.white.opacity(0.85),
                            lineWidth: 1
                        )
                }
        }
        .buttonStyle(.plain)
    }

    private func chipGradient(selected: Bool) -> LinearGradient {
        if selected {
            return LinearGradient(
                colors: [
                    Color(red: 0x7A / 255, green: 0x18 / 255, blue: 0x33 / 255),
                    Color(red: 0x47 / 255, green: 0x08 / 255, blue: 0x18 / 255)
                ],
                startPoint: .top,
                endPoint: .bottom
            )
        }
        return LinearGradient(
            colors: [
                Color.white.opacity(0.72),
                Color(red: 0.95, green: 0.89, blue: 0.91).opacity(0.58)
            ],
            startPoint: .top,
            endPoint: .bottom
        )
    }
}
