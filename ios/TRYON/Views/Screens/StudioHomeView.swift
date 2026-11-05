import SwiftUI

/// Screen 03 — Home / Studio Entry (`StudioHomeView`):
/// Features a subtle personalized editorial greeting, one unmistakable dominant `"Try Something On"` hero CTA,
/// visual shortcut to resume the active session, curated editorial pieces, and quick photo/catalog entry actions.
public struct StudioHomeView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    @Bindable public var viewModel: TryOnViewModel
    public let l10n: LocalizationManager

    public init(viewModel: TryOnViewModel, l10n: LocalizationManager) {
        self.viewModel = viewModel
        self.l10n = l10n
    }

    private var timeGreetingKey: L10nKey {
        let hour = Calendar.current.component(.hour, from: .now)
        if hour < 12 {
            return .homeGreetingMorning
        } else if hour < 18 {
            return .homeGreetingAfternoon
        } else {
            return .homeGreetingEvening
        }
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        ScrollView(.vertical, showsIndicators: false) {
            VStack(alignment: .leading, spacing: layout.sectionSpacing) {
                // Editorial Top Bar
                HStack(alignment: .center, spacing: 12) {
                    VStack(alignment: .leading, spacing: 3) {
                        Text(l10n.t(timeGreetingKey).uppercased())
                            .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                            .tracking(1.6)
                            .foregroundStyle(palette.secondaryText)

                        Text(l10n.t(.appTitle))
                            .font(TryOnTheme.displayFont(size: 28, scale: layout.fontScale, weight: .regular))
                            .tracking(4)
                            .foregroundStyle(palette.primaryText)
                    }

                    Spacer(minLength: 8)

                    // Quick Language Switcher Pill
                    Menu {
                        ForEach(AppLanguage.allCases) { lang in
                            Button {
                                l10n.currentLanguage = lang
                            } label: {
                                Label(
                                    "\(lang.shortCode) — \(lang.displayName)",
                                    systemImage: l10n.currentLanguage == lang ? "checkmark" : "globe"
                                )
                            }
                        }
                    } label: {
                        HStack(spacing: 5) {
                            Image(systemName: "globe")
                                .font(.system(size: 12))
                            Text(l10n.currentLanguage.shortCode)
                                .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                        }
                        .foregroundStyle(palette.primaryText)
                        .padding(.horizontal, 11)
                        .padding(.vertical, 7)
                        .background(Capsule().fill(palette.elevatedSurface))
                        .overlay(Capsule().strokeBorder(palette.hairlineBorder, lineWidth: 1))
                    }
                }
                .padding(.top, 8)

                // Dominant Hero CTA Card ("Try Something On")
                Button {
                    viewModel.activeTab = .studio
                } label: {
                    VStack(alignment: .leading, spacing: 16) {
                        HStack(alignment: .top) {
                            VStack(alignment: .leading, spacing: 6) {
                                Text("ATELIER FITTING STUDIO")
                                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                    .tracking(1.6)
                                    .foregroundStyle(palette.primaryCTAText.opacity(0.75))

                                Text(l10n.t(.homeEditorialHeadline))
                                    .font(TryOnTheme.displayFont(size: 23, scale: layout.fontScale, weight: .regular))
                                    .foregroundStyle(palette.primaryCTAText)
                                    .multilineTextAlignment(.leading)
                                    .editorialResponsiveText(lines: 3)
                            }
                            Spacer(minLength: 8)
                            Image(systemName: "sparkles")
                                .font(.system(size: 22, weight: .light))
                                .foregroundStyle(palette.primaryCTAText)
                                .padding(12)
                                .background(Circle().fill(Color.white.opacity(0.12)))
                        }

                        Text(l10n.t(.homeHeroCTASubtitle))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                            .foregroundStyle(palette.primaryCTAText.opacity(0.84))
                            .multilineTextAlignment(.leading)
                            .editorialResponsiveText(lines: 2)

                        HStack(spacing: 10) {
                            Text(l10n.t(.homeHeroCTATitle))
                                .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryCTA)
                                .editorialResponsiveText(lines: 1)
                            Image(systemName: "arrow.up.right")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.primaryCTA)
                        }
                        .padding(.horizontal, 18)
                        .padding(.vertical, 12)
                        .background(
                            Capsule().fill(palette.primaryCTAText)
                        )
                    }
                    .padding(layout.tier == .compact ? 18 : 22)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(
                        RoundedRectangle(cornerRadius: TryOnTheme.canvasRadius, style: .continuous)
                            .fill(palette.primaryCTA)
                    )
                }
                .buttonStyle(.plain)

                // Quick Two-Tile Action Row (Select Portrait / Browse Catalog)
                HStack(spacing: layout.gridSpacing) {
                    Button {
                        viewModel.showPhotoSetupSheet = true
                    } label: {
                        HStack(spacing: 10) {
                            Image(systemName: "camera.viewfinder")
                                .font(.system(size: 18, weight: .regular))
                                .foregroundStyle(palette.primaryText)
                                .frame(width: 36, height: 36)
                                .background(Circle().fill(palette.secondaryCanvas))

                            VStack(alignment: .leading, spacing: 2) {
                                Text(l10n.t(.homeQuickUploadPhoto))
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.primaryText)
                                    .editorialResponsiveText(lines: 1)
                                Text(viewModel.selectedPortrait.title)
                                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                    .foregroundStyle(palette.secondaryText)
                                    .lineLimit(1)
                            }
                            Spacer(minLength: 0)
                        }
                        .editorialCard(cornerRadius: 18, padding: 12)
                    }
                    .buttonStyle(.plain)

                    Button {
                        viewModel.activeTab = .explore
                    } label: {
                        HStack(spacing: 10) {
                            Image(systemName: "square.grid.2x2")
                                .font(.system(size: 18, weight: .regular))
                                .foregroundStyle(palette.primaryText)
                                .frame(width: 36, height: 36)
                                .background(Circle().fill(palette.secondaryCanvas))

                            VStack(alignment: .leading, spacing: 2) {
                                Text(l10n.t(.homeBrowseGarments))
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.primaryText)
                                    .editorialResponsiveText(lines: 1)
                                Text("\(viewModel.garments.count) PIECES")
                                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                    .foregroundStyle(palette.secondaryText)
                                    .lineLimit(1)
                            }
                            Spacer(minLength: 0)
                        }
                        .editorialCard(cornerRadius: 18, padding: 12)
                    }
                    .buttonStyle(.plain)
                }

                // Resume Active Session Shortcut
                Button {
                    viewModel.activeTab = .studio
                } label: {
                    HStack(spacing: 14) {
                        EditorialGarmentThumbnail(garment: viewModel.selectedGarment, height: 68)
                            .frame(width: 56)

                        VStack(alignment: .leading, spacing: 4) {
                            Text(l10n.t(.homeContinueSessionTitle))
                                .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryText)
                                .editorialResponsiveText(lines: 1)

                            Text("\(viewModel.selectedPortrait.title) × \(viewModel.selectedGarment.localizedTitle(for: l10n.currentLanguage))")
                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                                .editorialResponsiveText(lines: 2)
                        }

                        Spacer(minLength: 4)

                        Image(systemName: "chevron.right")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundStyle(palette.secondaryText)
                    }
                    .editorialCard(cornerRadius: 18, padding: 12)
                }
                .buttonStyle(.plain)

                // Curated Editorial Pieces Horizontal Carousel
                VStack(alignment: .leading, spacing: 12) {
                    HStack(alignment: .firstTextBaseline) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(l10n.t(.homeCuratedSectionTitle))
                                .font(TryOnTheme.displayFont(size: 20, scale: layout.fontScale, weight: .regular))
                                .foregroundStyle(palette.primaryText)
                                .editorialResponsiveText(lines: 1)

                            Text(l10n.t(.homeCuratedSectionSubtitle))
                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                                .editorialResponsiveText(lines: 1)
                        }
                        Spacer()
                        Button {
                            viewModel.activeTab = .explore
                        } label: {
                            Text(l10n.t(.homeViewAll))
                                .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                                .foregroundStyle(palette.accent)
                        }
                        .buttonStyle(.plain)
                    }

                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: layout.gridSpacing) {
                            ForEach(viewModel.garments) { piece in
                                Button {
                                    viewModel.openStudio(with: piece)
                                } label: {
                                    VStack(alignment: .leading, spacing: 8) {
                                        EditorialGarmentThumbnail(
                                            garment: piece,
                                            height: layout.carouselCardHeight * 0.72
                                        )

                                        Text(piece.brandName)
                                            .font(TryOnTheme.monoFont(size: 9, scale: layout.fontScale))
                                            .tracking(1.1)
                                            .foregroundStyle(palette.secondaryText)
                                            .lineLimit(1)

                                        Text(piece.localizedTitle(for: l10n.currentLanguage))
                                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                                            .foregroundStyle(palette.primaryText)
                                            .editorialResponsiveText(lines: 2)
                                            .frame(height: 34, alignment: .topLeading)
                                    }
                                    .frame(width: layout.carouselCardWidth)
                                    .editorialCard(cornerRadius: 18, padding: 10)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.vertical, 2)
                    }
                }

                // Recently Tried Looks Section
                if !viewModel.savedLooks.isEmpty {
                    VStack(alignment: .leading, spacing: 12) {
                        Text(l10n.t(.homeRecentSectionTitle))
                            .font(TryOnTheme.displayFont(size: 20, scale: layout.fontScale, weight: .regular))
                            .foregroundStyle(palette.primaryText)

                        ForEach(viewModel.savedLooks.prefix(2)) { look in
                            Button {
                                viewModel.currentResult = look
                                viewModel.openStudio(with: look.garment, portrait: look.portrait)
                            } label: {
                                HStack(spacing: 12) {
                                    EditorialGarmentThumbnail(garment: look.garment, height: 60)
                                        .frame(width: 52)

                                    VStack(alignment: .leading, spacing: 3) {
                                        Text(look.garment.localizedTitle(for: l10n.currentLanguage))
                                            .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .medium))
                                            .foregroundStyle(palette.primaryText)
                                            .editorialResponsiveText(lines: 1)

                                        Text("\(look.portrait.title) • \(look.processingDurationMs) ms")
                                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                            .foregroundStyle(palette.secondaryText)
                                            .lineLimit(1)
                                    }

                                    Spacer(minLength: 4)

                                    Image(systemName: "arrow.up.forward.circle")
                                        .font(.system(size: 18, weight: .light))
                                        .foregroundStyle(palette.primaryText)
                                }
                                .editorialCard(cornerRadius: 16, padding: 12)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(.horizontal, layout.horizontalPadding)
            .padding(.bottom, layout.tabBarClearance)
        }
    }
}
