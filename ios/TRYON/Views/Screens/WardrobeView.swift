import SwiftUI

/// Screen 09 — Saved Looks / Wardrobe (`WardrobeView`):
/// Personal fashion archive containing saved try-on results, favorite garments, complete outfits,
/// and saved portraits with clean filter tabs and studio re-entry actions.
public struct WardrobeView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    @Bindable public var viewModel: TryOnViewModel
    public let l10n: LocalizationManager

    public enum WardrobeSection: Int, CaseIterable, Identifiable {
        case looks = 0
        case favorites = 1
        case outfits = 2
        case portraits = 3

        public var id: Int { rawValue }

        public var titleKey: L10nKey {
            switch self {
            case .looks: return .wardrobeTabLooks
            case .favorites: return .wardrobeTabFavorites
            case .outfits: return .wardrobeTabOutfits
            case .portraits: return .wardrobeTabPortraits
            }
        }
    }

    @State private var activeSection: WardrobeSection = .looks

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
                    Text(l10n.t(.wardrobeTitle))
                        .font(TryOnTheme.displayFont(size: 26, scale: layout.fontScale, weight: .regular))
                        .foregroundStyle(palette.primaryText)

                    Text(l10n.t(.wardrobeSubtitle))
                        .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                        .foregroundStyle(palette.secondaryText)
                        .editorialResponsiveText(lines: 2)
                }
                .padding(.top, 8)

                // Segmented Filter Pills
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(WardrobeSection.allCases) { section in
                            let isSelected = activeSection == section
                            Button {
                                withAnimation(.easeInOut(duration: 0.2)) {
                                    activeSection = section
                                }
                            } label: {
                                Text(l10n.t(section.titleKey))
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: isSelected ? .semibold : .regular))
                                    .foregroundStyle(isSelected ? palette.primaryCTAText : palette.primaryText)
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 8)
                                    .background(
                                        Capsule().fill(isSelected ? palette.primaryCTA : palette.elevatedSurface)
                                    )
                                    .overlay(
                                        Capsule().strokeBorder(palette.hairlineBorder, lineWidth: isSelected ? 0 : 1)
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }

                // Section Body
                switch activeSection {
                case .looks:
                    savedLooksGrid(palette: palette)
                case .favorites:
                    favoritesGrid(palette: palette)
                case .outfits:
                    outfitsList(palette: palette)
                case .portraits:
                    portraitsGrid(palette: palette)
                }
            }
            .padding(.horizontal, layout.horizontalPadding)
            .padding(.bottom, layout.tabBarClearance)
        }
    }

    @ViewBuilder
    private func savedLooksGrid(palette: TryOnTheme.Palette) -> some View {
        if viewModel.savedLooks.isEmpty {
            emptyStateCard(
                icon: "sparkles.rectangle.stack",
                title: l10n.t(.wardrobeEmptyLooksTitle),
                message: l10n.t(.wardrobeEmptyLooksBody),
                palette: palette
            )
        } else {
            LazyVGrid(columns: layout.twoColumnGridItems, spacing: layout.gridSpacing) {
                ForEach(viewModel.savedLooks) { look in
                    VStack(alignment: .leading, spacing: 8) {
                        EditorialGarmentThumbnail(
                            garment: look.garment,
                            height: layout.tier == .compact ? 140 : 164
                        )

                        Text(look.garment.localizedTitle(for: l10n.currentLanguage))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.primaryText)
                            .editorialResponsiveText(lines: 2)
                            .frame(height: 36, alignment: .topLeading)

                        Text(look.portrait.title)
                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                            .lineLimit(1)

                        HStack(spacing: 6) {
                            Button {
                                viewModel.currentResult = look
                                viewModel.openStudio(with: look.garment, portrait: look.portrait)
                            } label: {
                                Text(l10n.t(.wardrobeReopenInStudio))
                                    .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.primaryCTAText)
                                    .editorialResponsiveText(lines: 1)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 7)
                                    .frame(maxWidth: .infinity)
                                    .background(
                                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                                            .fill(palette.primaryCTA)
                                    )
                            }
                            .buttonStyle(.plain)

                            Button {
                                viewModel.deleteSavedLook(look)
                            } label: {
                                Image(systemName: "trash")
                                    .font(.system(size: 12))
                                    .foregroundStyle(palette.danger)
                                    .padding(7)
                                    .background(
                                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                                            .fill(palette.secondaryCanvas)
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .editorialCard(cornerRadius: 18, padding: 10)
                }
            }
        }
    }

    @ViewBuilder
    private func favoritesGrid(palette: TryOnTheme.Palette) -> some View {
        let favs = viewModel.favoriteGarments
        if favs.isEmpty {
            emptyStateCard(
                icon: "heart",
                title: l10n.t(.wardrobeEmptyFavoritesTitle),
                message: l10n.t(.wardrobeEmptyFavoritesBody),
                palette: palette
            )
        } else {
            LazyVGrid(columns: layout.twoColumnGridItems, spacing: layout.gridSpacing) {
                ForEach(favs) { garment in
                    VStack(alignment: .leading, spacing: 8) {
                        EditorialGarmentThumbnail(
                            garment: garment,
                            height: layout.tier == .compact ? 136 : 156
                        )

                        Text(garment.localizedTitle(for: l10n.currentLanguage))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.primaryText)
                            .editorialResponsiveText(lines: 2)
                            .frame(height: 36, alignment: .topLeading)

                        Button {
                            viewModel.openStudio(with: garment)
                        } label: {
                            Text(l10n.t(.exploreSelectForTryOn))
                                .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryCTAText)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 7)
                                .background(
                                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                                        .fill(palette.primaryCTA)
                                )
                        }
                        .buttonStyle(.plain)
                    }
                    .editorialCard(cornerRadius: 18, padding: 10)
                }
            }
        }
    }

    @ViewBuilder
    private func outfitsList(palette: TryOnTheme.Palette) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            ForEach(viewModel.savedOutfits) { outfit in
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text(outfit.title)
                            .font(TryOnTheme.displayFont(size: 18, scale: layout.fontScale))
                            .foregroundStyle(palette.primaryText)
                        Spacer()
                        Text("\(outfit.garmentIds.count) PIECES")
                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                    }

                    HStack(spacing: 8) {
                        ForEach(viewModel.garments.filter { outfit.garmentIds.contains($0.id) }) { piece in
                            Button {
                                viewModel.openStudio(with: piece)
                            } label: {
                                EditorialGarmentThumbnail(garment: piece, height: 74)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .editorialCard(cornerRadius: 18, padding: 14)
            }
        }
    }

    @ViewBuilder
    private func portraitsGrid(palette: TryOnTheme.Palette) -> some View {
        LazyVGrid(columns: layout.twoColumnGridItems, spacing: layout.gridSpacing) {
            ForEach(viewModel.portraits) { portrait in
                VStack(alignment: .leading, spacing: 8) {
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(
                            LinearGradient(
                                colors: [
                                    Color(hex: portrait.primaryToneHex),
                                    Color(hex: portrait.secondaryToneHex)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        )
                        .frame(height: 132)
                        .overlay(
                            Image(systemName: "person.fill")
                                .font(.system(size: 40, weight: .ultraLight))
                                .foregroundStyle(Color.black.opacity(0.35))
                        )

                    Text(portrait.title)
                        .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(palette.primaryText)
                        .lineLimit(1)

                    Button {
                        viewModel.openStudio(portrait: portrait)
                    } label: {
                        Text(l10n.t(.photoUseSelected))
                            .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.primaryCTAText)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 7)
                            .background(
                                RoundedRectangle(cornerRadius: 10, style: .continuous)
                                    .fill(palette.primaryCTA)
                            )
                    }
                    .buttonStyle(.plain)
                }
                .editorialCard(cornerRadius: 18, padding: 10)
            }
        }
    }

    @ViewBuilder
    private func emptyStateCard(icon: String, title: String, message: String, palette: TryOnTheme.Palette) -> some View {
        VStack(spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 34, weight: .ultraLight))
                .foregroundStyle(palette.secondaryText)

            Text(title)
                .font(TryOnTheme.displayFont(size: 18, scale: layout.fontScale))
                .foregroundStyle(palette.primaryText)
                .multilineTextAlignment(.center)

            Text(message)
                .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                .foregroundStyle(palette.secondaryText)
                .multilineTextAlignment(.center)
                .editorialResponsiveText(lines: 3)
        }
        .frame(maxWidth: .infinity)
        .editorialCard(cornerRadius: 20, padding: 26)
    }
}
