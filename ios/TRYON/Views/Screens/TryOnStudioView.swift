import SwiftUI

/// Screen 06 — Try-On Studio (`TryOnStudioView` — THE SIGNATURE EXPERIENCE):
/// Full-width responsive visual canvas featuring:
/// - **Atelier Split-Curtain** horizontal comparison slider (Original vs. Virtual Try-On)
/// - **Precision Fabric Loupe** toggle & press-and-hold magnification (`2.4×`)
/// - Contextual portrait + garment selector pills
/// - Single dominant primary CTA (`Generate Try-On`) + clean non-overlapping secondary actions
public struct TryOnStudioView: View {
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

        ZStack {
            ScrollView(.vertical, showsIndicators: false) {
                VStack(alignment: .leading, spacing: layout.tier == .compact ? 12 : 16) {
                    // Compact Top Header Bar
                    HStack(alignment: .center, spacing: 10) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(l10n.t(.studioTitle))
                                .font(TryOnTheme.displayFont(size: 24, scale: layout.fontScale, weight: .regular))
                                .foregroundStyle(palette.primaryText)
                                .editorialResponsiveText(lines: 1)

                            Text(l10n.t(.studioSubtitle))
                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                                .editorialResponsiveText(lines: 1)
                        }

                        Spacer(minLength: 6)

                        // Precision Loupe Toggle Pill
                        Button {
                            withAnimation(.spring(response: 0.3, dampingFraction: 0.8)) {
                                viewModel.isLoupeEnabled.toggle()
                            }
                        } label: {
                            HStack(spacing: 5) {
                                Image(systemName: viewModel.isLoupeEnabled ? "magnifyingglass.circle.fill" : "magnifyingglass")
                                    .font(.system(size: 13, weight: .semibold))
                                Text(l10n.t(.studioInspectLoupe))
                                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                    .lineLimit(1)
                            }
                            .foregroundStyle(viewModel.isLoupeEnabled ? palette.primaryCTAText : palette.primaryText)
                            .padding(.horizontal, 11)
                            .padding(.vertical, 7)
                            .background(
                                Capsule().fill(viewModel.isLoupeEnabled ? palette.primaryCTA : palette.elevatedSurface)
                            )
                            .overlay(
                                Capsule().strokeBorder(palette.hairlineBorder, lineWidth: 1)
                            )
                        }
                        .buttonStyle(.plain)
                    }
                    .padding(.top, 6)

                    // SIGNATURE HERO CANVAS: Atelier Split-Curtain & Precision Loupe
                    AtelierSplitCurtainCanvas(
                        portrait: viewModel.selectedPortrait,
                        garment: viewModel.selectedGarment,
                        splitPosition: $viewModel.splitCurtainPosition,
                        isLoupeActive: $viewModel.isLoupeEnabled,
                        l10n: l10n
                    )
                    .frame(height: layout.studioCanvasHeight)

                    // Interactive Split-Curtain Slider Control Row
                    HStack(spacing: 10) {
                        Text(l10n.t(.resultBeforeLabel).uppercased())
                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)

                        Slider(value: $viewModel.splitCurtainPosition, in: 0.08...0.92)
                            .tint(palette.primaryCTA)

                        Text(l10n.t(.resultAfterLabel).uppercased())
                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                            .foregroundStyle(palette.primaryText)
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .fill(palette.elevatedSurface)
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                    )

                    // Contextual Selector Row: Active Portrait Pill + Active Garment Pill
                    HStack(spacing: layout.gridSpacing) {
                        // Change Portrait Selector Card
                        Button {
                            viewModel.showPhotoSetupSheet = true
                        } label: {
                            HStack(spacing: 10) {
                                Circle()
                                    .fill(Color(hex: viewModel.selectedPortrait.primaryToneHex))
                                    .frame(width: 34, height: 34)
                                    .overlay(
                                        Image(systemName: "person.fill")
                                            .font(.system(size: 14))
                                            .foregroundStyle(Color.black.opacity(0.55))
                                    )

                                VStack(alignment: .leading, spacing: 2) {
                                    Text(l10n.t(.studioChangePhoto).uppercased())
                                        .font(TryOnTheme.monoFont(size: 9, scale: layout.fontScale))
                                        .foregroundStyle(palette.secondaryText)
                                    Text(viewModel.selectedPortrait.title)
                                        .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                                        .foregroundStyle(palette.primaryText)
                                        .lineLimit(1)
                                }
                                Spacer(minLength: 0)
                            }
                            .editorialCard(cornerRadius: 16, padding: 10)
                        }
                        .buttonStyle(.plain)

                        // Change Garment Selector Card
                        Button {
                            viewModel.activeTab = .explore
                        } label: {
                            HStack(spacing: 10) {
                                RoundedRectangle(cornerRadius: 8, style: .continuous)
                                    .fill(Color(hex: viewModel.selectedGarment.primaryHex))
                                    .frame(width: 34, height: 34)
                                    .overlay(
                                        Image(systemName: viewModel.selectedGarment.silhouetteSymbol)
                                            .font(.system(size: 14))
                                            .foregroundStyle(Color(hex: viewModel.selectedGarment.accentHex))
                                    )

                                VStack(alignment: .leading, spacing: 2) {
                                    Text(l10n.t(.studioChangeGarment).uppercased())
                                        .font(TryOnTheme.monoFont(size: 9, scale: layout.fontScale))
                                        .foregroundStyle(palette.secondaryText)
                                    Text(viewModel.selectedGarment.localizedTitle(for: l10n.currentLanguage))
                                        .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                                        .foregroundStyle(palette.primaryText)
                                        .lineLimit(1)
                                }
                                Spacer(minLength: 0)
                            }
                            .editorialCard(cornerRadius: 16, padding: 10)
                        }
                        .buttonStyle(.plain)
                    }

                    // Quick Garment Switcher Strip
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(viewModel.garments) { item in
                                let isSelected = item.id == viewModel.selectedGarment.id
                                Button {
                                    withAnimation(.easeInOut(duration: 0.2)) {
                                        viewModel.selectedGarment = item
                                    }
                                } label: {
                                    HStack(spacing: 6) {
                                        Circle()
                                            .fill(Color(hex: item.primaryHex))
                                            .frame(width: 12, height: 12)
                                        Text(item.localizedTitle(for: l10n.currentLanguage))
                                            .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: isSelected ? .semibold : .regular))
                                            .foregroundStyle(isSelected ? palette.primaryCTAText : palette.primaryText)
                                            .lineLimit(1)
                                    }
                                    .padding(.horizontal, 12)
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

                    // Single Dominant Primary CTA ("Generate Try-On") + Secondary Utility Actions
                    HStack(spacing: 10) {
                        Button {
                            viewModel.startTryOnGeneration()
                        } label: {
                            HStack(spacing: 8) {
                                Image(systemName: "sparkles")
                                    .font(.system(size: 15, weight: .semibold))
                                Text(l10n.t(.studioGenerateCTA))
                                    .font(TryOnTheme.bodyFont(size: 15, scale: layout.fontScale, weight: .semibold))
                                    .editorialResponsiveText(lines: 1)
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

                        // Save to Wardrobe Quick Button
                        Button {
                            viewModel.saveCurrentResultToWardrobe()
                        } label: {
                            Image(systemName: "bookmark.fill")
                                .font(.system(size: 16, weight: .medium))
                                .foregroundStyle(palette.primaryText)
                                .frame(width: layout.primaryButtonHeight, height: layout.primaryButtonHeight)
                                .background(
                                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                                        .fill(palette.elevatedSurface)
                                )
                                .overlay(
                                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                                        .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                                )
                        }
                        .buttonStyle(.plain)

                        // Expand Full Result Reveal Sheet
                        if viewModel.currentResult != nil {
                            Button {
                                viewModel.showResultSheet = true
                            } label: {
                                Image(systemName: "arrow.up.left.and.arrow.down.right")
                                    .font(.system(size: 15, weight: .medium))
                                    .foregroundStyle(palette.primaryText)
                                    .frame(width: layout.primaryButtonHeight, height: layout.primaryButtonHeight)
                                    .background(
                                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                                            .fill(palette.elevatedSurface)
                                    )
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                                            .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                                    )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .padding(.horizontal, layout.horizontalPadding)
                .padding(.bottom, layout.tabBarClearance)
            }

            // Screen 07 Overlay when actively generating in foreground
            if viewModel.isGenerating && !viewModel.isJobRunningInBackground {
                GenerationProgressOverlay(viewModel: viewModel, l10n: l10n)
                    .transition(.opacity)
            }
        }
    }
}
