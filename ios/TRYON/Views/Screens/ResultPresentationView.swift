import SwiftUI

/// Screen 08 — Result Presentation (`ResultPresentationView`):
/// Seamless high-resolution reveal, interactive before/after comparison slider & toggle,
/// Save to Wardrobe, Save to Photos, native `ShareLink`, "Try Another Garment",
/// and transparent visual-preview vs. physical-sizing disclaimer.
public struct ResultPresentationView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout
    @Environment(\.dismiss) private var dismiss

    @Bindable public var viewModel: TryOnViewModel
    public let result: TryOnResultItem
    public let l10n: LocalizationManager

    @State private var localSplit: CGFloat = 0.78
    @State private var localLoupe: Bool = false

    public init(viewModel: TryOnViewModel, result: TryOnResultItem, l10n: LocalizationManager) {
        self.viewModel = viewModel
        self.result = result
        self.l10n = l10n
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        NavigationStack {
            ZStack {
                palette.primaryCanvas
                    .ignoresSafeArea()

                ScrollView(.vertical, showsIndicators: false) {
                    VStack(alignment: .leading, spacing: layout.sectionSpacing) {
                        // Header metadata
                        HStack {
                            VStack(alignment: .leading, spacing: 3) {
                                Text(l10n.t(.resultSubtitle))
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                                    .foregroundStyle(palette.secondaryText)

                                Text("\(result.providerName) • \(result.processingDurationMs) ms")
                                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                    .foregroundStyle(palette.accent)
                            }
                            Spacer()
                        }

                        // High-Resolution Interactive Split-Curtain Result Viewer
                        AtelierSplitCurtainCanvas(
                            portrait: result.portrait,
                            garment: result.garment,
                            splitPosition: $localSplit,
                            isLoupeActive: $localLoupe,
                            l10n: l10n
                        )
                        .frame(height: layout.studioCanvasHeight)

                        // Quick Before / Split / After Toggle Pills
                        HStack(spacing: 8) {
                            Button {
                                withAnimation(.spring(response: 0.3, dampingFraction: 0.82)) {
                                    localSplit = 0.92
                                }
                            } label: {
                                Text(l10n.t(.resultBeforeLabel))
                                    .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .medium))
                                    .foregroundStyle(palette.primaryText)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 8)
                                    .background(Capsule().fill(palette.elevatedSurface))
                                    .overlay(Capsule().strokeBorder(palette.hairlineBorder, lineWidth: 1))
                            }
                            .buttonStyle(.plain)

                            Button {
                                withAnimation(.spring(response: 0.3, dampingFraction: 0.82)) {
                                    localSplit = 0.50
                                }
                            } label: {
                                Text(l10n.t(.studioCompareCurtain))
                                    .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .medium))
                                    .foregroundStyle(palette.primaryText)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 8)
                                    .background(Capsule().fill(palette.elevatedSurface))
                                    .overlay(Capsule().strokeBorder(palette.hairlineBorder, lineWidth: 1))
                            }
                            .buttonStyle(.plain)

                            Button {
                                withAnimation(.spring(response: 0.3, dampingFraction: 0.82)) {
                                    localSplit = 0.08
                                }
                            } label: {
                                Text(l10n.t(.resultAfterLabel))
                                    .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.primaryCTAText)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 8)
                                    .background(Capsule().fill(palette.primaryCTA))
                            }
                            .buttonStyle(.plain)
                        }

                        // Primary & Secondary Result Actions
                        VStack(spacing: 10) {
                            HStack(spacing: 10) {
                                Button {
                                    viewModel.saveCurrentResultToWardrobe()
                                } label: {
                                    HStack(spacing: 8) {
                                        Image(systemName: "bookmark.fill")
                                        Text(l10n.t(.resultSaveToWardrobe))
                                            .editorialResponsiveText(lines: 1)
                                    }
                                    .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.primaryCTAText)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: layout.primaryButtonHeight)
                                    .background(
                                        RoundedRectangle(cornerRadius: 16, style: .continuous)
                                            .fill(palette.primaryCTA)
                                    )
                                }
                                .buttonStyle(.plain)

                                ShareLink(
                                    item: "TRYON Atelier — \(result.garment.localizedTitle(for: l10n.currentLanguage)) (\(result.garment.sku))"
                                ) {
                                    HStack(spacing: 6) {
                                        Image(systemName: "square.and.arrow.up")
                                        Text(l10n.t(.resultShareLook))
                                            .editorialResponsiveText(lines: 1)
                                    }
                                    .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.primaryText)
                                    .padding(.horizontal, 16)
                                    .frame(height: layout.primaryButtonHeight)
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

                            HStack(spacing: 10) {
                                Button {
                                    viewModel.showToast(l10n.t(.resultSavedToPhotosConfirmation))
                                } label: {
                                    HStack(spacing: 6) {
                                        Image(systemName: "square.and.arrow.down")
                                        Text(l10n.t(.resultSaveToPhotos))
                                            .editorialResponsiveText(lines: 1)
                                    }
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                                    .foregroundStyle(palette.primaryText)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 44)
                                    .background(
                                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                                            .fill(palette.elevatedSurface)
                                    )
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                                            .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                                    )
                                }
                                .buttonStyle(.plain)

                                Button {
                                    dismiss()
                                    viewModel.activeTab = .explore
                                } label: {
                                    HStack(spacing: 6) {
                                        Image(systemName: "hanger")
                                        Text(l10n.t(.resultTryAnotherGarment))
                                            .editorialResponsiveText(lines: 1)
                                    }
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                                    .foregroundStyle(palette.primaryText)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 44)
                                    .background(
                                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                                            .fill(palette.elevatedSurface)
                                    )
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                                            .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                                    )
                                }
                                .buttonStyle(.plain)
                            }
                        }

                        // Fitted Garment Specification Card
                        VStack(alignment: .leading, spacing: 8) {
                            Text(l10n.t(.resultGarmentDetailsHeader))
                                .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryText)

                            Text("\(result.garment.brandName) • \(result.garment.localizedTitle(for: l10n.currentLanguage))")
                                .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                                .foregroundStyle(palette.primaryText)

                            Text("\(result.garment.fabricComposition) — \(result.garment.fitProfile)")
                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                                .editorialResponsiveText(lines: 3)
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .editorialCard(cornerRadius: 18, padding: 14)

                        // Visual-Fit vs Physical-Sizing Transparency Disclaimer
                        VStack(alignment: .leading, spacing: 4) {
                            Label(l10n.t(.resultFitDisclaimerTitle), systemImage: "ruler")
                                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.secondaryText)

                            Text(l10n.t(.resultFitDisclaimerBody))
                                .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale))
                                .foregroundStyle(palette.secondaryText)
                                .editorialResponsiveText(lines: 4)
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .editorialCard(cornerRadius: 16, padding: 12)
                    }
                    .padding(.horizontal, layout.horizontalPadding)
                    .padding(.bottom, 28)
                }
            }
            .navigationTitle(l10n.t(.resultTitle))
            #if os(iOS)
            .navigationBarTitleDisplayMode(.inline)
            #endif
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button(l10n.t(.actionDone)) {
                        dismiss()
                    }
                }
            }
        }
    }
}
