import SwiftUI

/// Screen 10: Profile & Atelier Settings — 100% Parity with Android:
/// - Burgundy Liquid Glass cards, buttons, chips, and icon containers
/// - 12-Avatar Horizontal Picker (persisted in UserDefaults & Supabase)
/// - Model & Fitting Photo card with Liquid Glass "Change" button
/// - Language (AZ/EN/TR/RU) & Appearance (System/Light/Dark) Liquid Glass chips
/// - 24h Auto-Delete toggle (default OFF), NO AI visual consent toggle, Clear Data & Sign Out
public struct ProfileSettingsView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                // 1. Header
                HStack(spacing: 12) {
                    Button {
                        viewModel.activeTab = .home
                    } label: {
                        LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 6) {
                            Image(systemName: "chevron.left")
                                .font(.system(size: 16, weight: .semibold))
                                .foregroundStyle(.white)
                                .frame(width: 40, height: 40)
                        }
                    }
                    .buttonStyle(.plain)

                    VStack(alignment: .leading, spacing: 1) {
                        Text("Profil")
                            .font(.system(size: 22, weight: .bold))
                            .foregroundStyle(.white)
                        Text("alltryon atelier account")
                            .font(.system(size: 13))
                            .foregroundStyle(Color.white.opacity(0.82))
                    }
                    Spacer()
                }

                // 2. Identity Card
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
                                LiquidGlassSurface(cornerRadius: 10, darkTinted: true, shadowRadius: 2) {
                                    Text("MEMBER")
                                        .font(.system(size: 9, weight: .bold))
                                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                        .padding(.horizontal, 8)
                                        .padding(.vertical, 2)
                                }
                            }
                            Text(viewModel.userEmail ?? "member@alltryon.app")
                                .font(.system(size: 13))
                                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                        }
                        Spacer()
                    }
                    .padding(16)
                }

                // 2b. 12-Avatar Picker Palette
                AtelierLiquidGlassCard(cornerRadius: 22) {
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text("Profil Şəkli Seçimi")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            Spacer()
                            Text("\(viewModel.avatarPresetIndex) / 12")
                                .font(.system(size: 11, weight: .medium))
                                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                        }

                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 10) {
                                ForEach(1...12, id: \.self) { idx in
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
                                                LiquidGlassSurface(cornerRadius: 9, darkTinted: true, shadowRadius: 2) {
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
                            }
                            .padding(.vertical, 2)
                        }
                    }
                    .padding(14)
                }

                // 3. Model & Fitting Photo Card
                AtelierLiquidGlassCard(cornerRadius: 22) {
                    HStack(spacing: 12) {
                        LiquidGlassSurface(cornerRadius: 14, darkTinted: false, shadowRadius: 4) {
                            Image(systemName: "camera")
                                .font(.system(size: 18, weight: .medium))
                                .foregroundStyle(.white)
                                .frame(width: 44, height: 44)
                        }
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Model & Fitting Photo")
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
                            LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 4) {
                                Text("Change")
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

                // 4. Language & Appearance Card
                AtelierLiquidGlassCard(cornerRadius: 22) {
                    VStack(alignment: .leading, spacing: 14) {
                        // Language
                        VStack(alignment: .leading, spacing: 8) {
                            Label("Dil Seçimi", systemImage: "globe")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            HStack(spacing: 8) {
                                ForEach(AppLanguage.allCases) { lang in
                                    let selected = l10n.language == lang
                                    glassChip(title: lang.rawValue.uppercased(), selected: selected) {
                                        l10n.language = lang
                                    }
                                }
                            }
                        }

                        Divider().opacity(0.4)

                        // Appearance
                        VStack(alignment: .leading, spacing: 8) {
                            Label("Görünüş", systemImage: "paintpalette")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            HStack(spacing: 8) {
                                ForEach([
                                    (AppearancePreference.system, "Sistem"),
                                    (AppearancePreference.light, "İşıqlı"),
                                    (AppearancePreference.dark, "Qaranlıq")
                                ], id: \.0) { pref, label in
                                    glassChip(title: label, selected: viewModel.appearancePreference == pref) {
                                        viewModel.appearancePreference = pref
                                    }
                                }
                            }
                        }
                    }
                    .padding(14)
                }

                // 5. Privacy & Data Controls (24h auto-delete default OFF, NO AI consent toggle)
                AtelierLiquidGlassCard(cornerRadius: 22) {
                    VStack(spacing: 12) {
                        Toggle(isOn: Binding(
                            get: { viewModel.autoDeletePhotosAfter24h },
                            set: { viewModel.toggleAutoDelete24h($0) }
                        )) {
                            VStack(alignment: .leading, spacing: 2) {
                                Text("Şəkillərin 24 saat sonra təmizlənməsi")
                                    .font(.system(size: 13, weight: .medium))
                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                Text("Aktiv edildikdə yüklənmiş şəkillər 24 saat sonra silinir")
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
                                Text("Bütün şəxsi məlumatları sil")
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
                                Text("Hesabdan çıxış et")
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

                // 6. Security Footer
                HStack(spacing: 6) {
                    Circle().fill(Color.green).frame(width: 6, height: 6)
                    Text("alltryon AI Engine • End-to-End Encrypted")
                        .font(.system(size: 11))
                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                }
                .frame(maxWidth: .infinity)
                .padding(.top, 4)
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 108)
        }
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
                        .fill(
                            selected
                                ? LinearGradient(
                                    colors: [Color(red: 0x7A / 255, green: 0x18 / 255, blue: 0x33 / 255), Color(red: 0x47 / 255, green: 0x08 / 255, blue: 0x18 / 255)],
                                    startPoint: .top,
                                    endPoint: .bottom
                                )
                                : LinearGradient(
                                    colors: [Color.white.opacity(0.72), Color(red: 0.95, green: 0.89, blue: 0.91).opacity(0.58)],
                                    startPoint: .top,
                                    endPoint: .bottom
                                )
                        )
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
}
