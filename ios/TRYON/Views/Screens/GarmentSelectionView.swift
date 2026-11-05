import SwiftUI
import PhotosUI

/// Screen 05 — Garment Selection / Explore (`GarmentSelectionView`):
/// Supports Tops, Shirts, Jackets, Dresses, Pants, Skirts, and Complete Outfits;
/// includes search bar, favorites filter, fabric/cut inspection sheet, and custom garment gallery upload.
public struct GarmentSelectionView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    @Bindable public var viewModel: TryOnViewModel
    public let l10n: LocalizationManager

    @State private var customGarmentPickerItem: PhotosPickerItem? = nil

    public init(viewModel: TryOnViewModel, l10n: LocalizationManager) {
        self.viewModel = viewModel
        self.l10n = l10n
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        ScrollView(.vertical, showsIndicators: false) {
            VStack(alignment: .leading, spacing: layout.sectionSpacing) {
                // Header + Upload Custom Garment Button
                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(l10n.t(.exploreTitle))
                            .font(TryOnTheme.displayFont(size: 26, scale: layout.fontScale, weight: .regular))
                            .foregroundStyle(palette.primaryText)
                            .editorialResponsiveText(lines: 1)

                        Text(l10n.t(.exploreSubtitle))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                            .editorialResponsiveText(lines: 2)
                    }

                    Spacer(minLength: 4)

                    PhotosPicker(selection: $customGarmentPickerItem, matching: .images) {
                        HStack(spacing: 6) {
                            Image(systemName: "plus.viewfinder")
                                .font(.system(size: 13, weight: .semibold))
                            Text(l10n.t(.exploreUploadGarment))
                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                                .editorialResponsiveText(lines: 1)
                        }
                        .foregroundStyle(palette.primaryCTAText)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 9)
                        .background(Capsule().fill(palette.primaryCTA))
                    }
                    .buttonStyle(.plain)
                }
                .padding(.top, 8)

                // Search & Favorites Filter Row
                HStack(spacing: 10) {
                    HStack(spacing: 8) {
                        Image(systemName: "magnifyingglass")
                            .font(.system(size: 14))
                            .foregroundStyle(palette.secondaryText)

                        TextField(l10n.t(.exploreSearchPlaceholder), text: $viewModel.searchQuery)
                            .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale))
                            .foregroundStyle(palette.primaryText)

                        if !viewModel.searchQuery.isEmpty {
                            Button {
                                viewModel.searchQuery = ""
                            } label: {
                                Image(systemName: "xmark.circle.fill")
                                    .foregroundStyle(palette.secondaryText)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 10)
                    .background(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .fill(palette.elevatedSurface)
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                    )

                    Button {
                        withAnimation(.easeInOut(duration: 0.2)) {
                            viewModel.showFavoritesOnly.toggle()
                        }
                    } label: {
                        HStack(spacing: 5) {
                            Image(systemName: viewModel.showFavoritesOnly ? "heart.fill" : "heart")
                                .font(.system(size: 13, weight: .semibold))
                            if layout.tier != .compact {
                                Text(l10n.t(.exploreFavoritesOnly))
                                    .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .medium))
                                    .lineLimit(1)
                            }
                        }
                        .foregroundStyle(viewModel.showFavoritesOnly ? palette.primaryCTAText : palette.primaryText)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 10)
                        .background(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .fill(viewModel.showFavoritesOnly ? palette.primaryCTA : palette.elevatedSurface)
                        )
                        .overlay(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                        )
                    }
                    .buttonStyle(.plain)
                }

                // Horizontal Category Pills
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(GarmentCategory.allCases) { category in
                            let isSelected = viewModel.selectedCategory == category
                            Button {
                                withAnimation(.easeInOut(duration: 0.2)) {
                                    viewModel.selectedCategory = category
                                }
                            } label: {
                                Text(l10n.t(category.titleKey))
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

                // Adaptive 2-Column Garment Grid or Empty State
                let items = viewModel.filteredGarments
                if items.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "hanger")
                            .font(.system(size: 36, weight: .ultraLight))
                            .foregroundStyle(palette.secondaryText)
                        Text(l10n.t(.exploreEmptyStateTitle))
                            .font(TryOnTheme.displayFont(size: 18, scale: layout.fontScale))
                            .foregroundStyle(palette.primaryText)
                        Text(l10n.t(.exploreEmptyStateMessage))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .editorialCard(cornerRadius: 20, padding: 28)
                } else {
                    LazyVGrid(columns: layout.twoColumnGridItems, spacing: layout.gridSpacing) {
                        ForEach(items) { garment in
                            garmentCard(garment, palette: palette)
                        }
                    }
                }
            }
            .padding(.horizontal, layout.horizontalPadding)
            .padding(.bottom, layout.tabBarClearance)
        }
        .sheet(item: $viewModel.inspectedGarment) { item in
            garmentDetailSheet(item, palette: palette)
                .presentationDetents([.medium, .large])
        }
        .onChange(of: customGarmentPickerItem) { _, newItem in
            guard let newItem else { return }
            Task {
                let data = try? await newItem.loadTransferable(type: Data.self)
                viewModel.uploadCustomGarment(
                    title: "Custom Atelier Piece #\(viewModel.garments.count + 1)",
                    category: viewModel.selectedCategory,
                    imageData: data
                )
            }
        }
    }

    @ViewBuilder
    private func garmentCard(_ garment: GarmentItem, palette: TryOnTheme.Palette) -> some View {
        let isSelected = viewModel.selectedGarment.id == garment.id
        VStack(alignment: .leading, spacing: 8) {
            ZStack(alignment: .topTrailing) {
                EditorialGarmentThumbnail(
                    garment: garment,
                    height: layout.tier == .compact ? 140 : 164
                )

                Button {
                    viewModel.toggleFavorite(for: garment.id)
                } label: {
                    Image(systemName: garment.isFavorite ? "heart.fill" : "heart")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(garment.isFavorite ? Color.red : Color.white)
                        .padding(8)
                        .background(Circle().fill(Color.black.opacity(0.36)))
                }
                .buttonStyle(.plain)
                .padding(8)
            }

            Text(garment.brandName)
                .font(TryOnTheme.monoFont(size: 9, scale: layout.fontScale))
                .tracking(1.1)
                .foregroundStyle(palette.secondaryText)
                .lineLimit(1)

            Text(garment.localizedTitle(for: l10n.currentLanguage))
                .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                .foregroundStyle(palette.primaryText)
                .editorialResponsiveText(lines: 2)
                .frame(height: 36, alignment: .topLeading)

            Text(garment.colorwayName)
                .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale))
                .foregroundStyle(palette.secondaryText)
                .lineLimit(1)

            HStack(spacing: 6) {
                Button {
                    viewModel.openStudio(with: garment)
                } label: {
                    Text(l10n.t(.exploreSelectForTryOn))
                        .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale, weight: .semibold))
                        .foregroundStyle(isSelected ? palette.primaryCTAText : palette.primaryText)
                        .editorialResponsiveText(lines: 1)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 7)
                        .frame(maxWidth: .infinity)
                        .background(
                            RoundedRectangle(cornerRadius: 10, style: .continuous)
                                .fill(isSelected ? palette.primaryCTA : palette.secondaryCanvas)
                        )
                }
                .buttonStyle(.plain)

                Button {
                    viewModel.inspectedGarment = garment
                } label: {
                    Image(systemName: "info.circle")
                        .font(.system(size: 14))
                        .foregroundStyle(palette.primaryText)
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

    @ViewBuilder
    private func garmentDetailSheet(_ garment: GarmentItem, palette: TryOnTheme.Palette) -> some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    EditorialGarmentThumbnail(garment: garment, height: 210)

                    Text(garment.brandName)
                        .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                        .tracking(1.4)
                        .foregroundStyle(palette.secondaryText)

                    Text(garment.localizedTitle(for: l10n.currentLanguage))
                        .font(TryOnTheme.displayFont(size: 22, scale: layout.fontScale))
                        .foregroundStyle(palette.primaryText)

                    VStack(alignment: .leading, spacing: 12) {
                        specRow(label: l10n.t(.exploreFabricLabel), value: garment.fabricComposition, palette: palette)
                        specRow(label: l10n.t(.exploreFitProfileLabel), value: garment.fitProfile, palette: palette)
                        specRow(label: l10n.t(.exploreDrapeNotesLabel), value: garment.drapeNotes, palette: palette)
                        specRow(label: l10n.t(.exploreColorwayLabel), value: garment.colorwayName, palette: palette)
                    }
                    .editorialCard(cornerRadius: 16, padding: 14)

                    Button {
                        viewModel.inspectedGarment = nil
                        viewModel.openStudio(with: garment)
                    } label: {
                        Text(l10n.t(.exploreSelectForTryOn))
                            .font(TryOnTheme.bodyFont(size: 15, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.primaryCTAText)
                            .frame(maxWidth: .infinity)
                            .frame(height: layout.primaryButtonHeight)
                            .background(
                                RoundedRectangle(cornerRadius: 16, style: .continuous)
                                    .fill(palette.primaryCTA)
                            )
                    }
                    .buttonStyle(.plain)
                }
                .padding(layout.horizontalPadding)
            }
            .background(palette.primaryCanvas.ignoresSafeArea())
            .navigationTitle(l10n.t(.exploreInspectGarment))
            #if os(iOS)
            .navigationBarTitleDisplayMode(.inline)
            #endif
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(l10n.t(.actionClose)) {
                        viewModel.inspectedGarment = nil
                    }
                }
            }
        }
    }

    @ViewBuilder
    private func specRow(label: String, value: String, palette: TryOnTheme.Palette) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(label.uppercased())
                .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                .foregroundStyle(palette.secondaryText)
            Text(value)
                .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                .foregroundStyle(palette.primaryText)
                .editorialResponsiveText(lines: 3)
        }
    }
}
