import SwiftUI

/// Screen 07 — Generation Progress State (`GenerationProgressOverlay`):
/// Displays honest 5-stage synthesis progress (`Pose Detection` → `Body Segmentation` → `Garment Alignment` →
/// `High-Fidelity Synthesis` → `Quality Validation`), live elapsed timer, cancel button, and safe backgrounding
/// so the user can continue browsing the catalog while synthesis completes.
public struct GenerationProgressOverlay: View {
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
            Color.black.opacity(0.56)
                .ignoresSafeArea()

            VStack(alignment: .leading, spacing: 18) {
                // Header & Elapsed Timer
                HStack(alignment: .top) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(l10n.t(.progressHeaderTitle))
                            .font(TryOnTheme.displayFont(size: 22, scale: layout.fontScale, weight: .regular))
                            .foregroundStyle(palette.primaryText)
                            .editorialResponsiveText(lines: 2)

                        Text(l10n.t(.progressSubtitle))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                            .editorialResponsiveText(lines: 2)
                    }

                    Spacer(minLength: 8)

                    Text(String(format: "%.1fs", viewModel.elapsedSeconds))
                        .font(TryOnTheme.monoFont(size: 12, scale: layout.fontScale))
                        .foregroundStyle(palette.accent)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(Capsule().fill(palette.secondaryCanvas))
                }

                // Linear Progress Bar
                ProgressView(value: viewModel.currentStage.progressFraction)
                    .tint(palette.primaryCTA)

                // 5 Honest Pipeline Stages List
                VStack(alignment: .leading, spacing: 10) {
                    ForEach(TryOnPipelineStage.allCases) { stage in
                        let isCompleted = stage.rawValue < viewModel.currentStage.rawValue
                        let isCurrent = stage == viewModel.currentStage

                        HStack(spacing: 10) {
                            Image(
                                systemName: isCompleted
                                    ? "checkmark.circle.fill"
                                    : (isCurrent ? "sparkles" : "circle")
                            )
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(
                                isCompleted ? palette.success : (isCurrent ? palette.primaryText : palette.secondaryText.opacity(0.5))
                            )
                            .frame(width: 20)

                            Text(l10n.t(stage.labelKey))
                                .font(
                                    TryOnTheme.bodyFont(
                                        size: 13,
                                        scale: layout.fontScale,
                                        weight: isCurrent ? .semibold : .regular
                                    )
                                )
                                .foregroundStyle(isCurrent || isCompleted ? palette.primaryText : palette.secondaryText)
                                .editorialResponsiveText(lines: 1)

                            Spacer()
                        }
                    }
                }
                .padding(12)
                .background(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .fill(palette.secondaryCanvas)
                )

                Text(l10n.t(.progressBackgroundHint))
                    .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                    .foregroundStyle(palette.secondaryText)
                    .editorialResponsiveText(lines: 2)

                // Safe Backgrounding & Cancel Buttons
                VStack(spacing: 8) {
                    Button {
                        viewModel.moveGenerationToBackground()
                    } label: {
                        Text(l10n.t(.progressContinueBrowsing))
                            .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                            .foregroundStyle(palette.primaryCTAText)
                            .frame(maxWidth: .infinity)
                            .frame(height: 46)
                            .background(
                                RoundedRectangle(cornerRadius: 14, style: .continuous)
                                    .fill(palette.primaryCTA)
                            )
                    }
                    .buttonStyle(.plain)

                    Button {
                        viewModel.cancelGeneration()
                    } label: {
                        Text(l10n.t(.progressCancelJob))
                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .medium))
                            .foregroundStyle(palette.danger)
                            .frame(maxWidth: .infinity)
                            .frame(height: 38)
                    }
                    .buttonStyle(.plain)
                }
            }
            .editorialCard(cornerRadius: 24, padding: 20)
            .padding(.horizontal, layout.horizontalPadding)
        }
    }
}
