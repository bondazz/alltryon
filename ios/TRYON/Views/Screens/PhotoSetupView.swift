import SwiftUI
import PhotosUI

/// Screen 04 — Photo Selection / Capture (`PhotoSetupView`):
/// Supports native `AVFoundation` camera capture, `PhotosPicker` library selection, reuse of saved portraits,
/// real-time `Vision` body posture & lighting quality report, and graceful permission-denied recovery UI.
public struct PhotoSetupView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout
    @Environment(\.dismiss) private var dismiss

    @Bindable public var viewModel: TryOnViewModel
    public let l10n: LocalizationManager

    @State private var cameraService = CameraService()
    @State private var selectedPhotoItem: PhotosPickerItem? = nil
    @State private var isAnalyzingPhoto: Bool = false

    public init(viewModel: TryOnViewModel, l10n: LocalizationManager) {
        self.viewModel = viewModel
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
                        // Subtitle
                        Text(l10n.t(.photoSetupSubtitle))
                            .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale))
                            .foregroundStyle(palette.secondaryText)
                            .editorialResponsiveText(lines: 3)

                        // Native Camera Viewfinder or Permission Recovery Card
                        if cameraService.authorizationState == .denied || cameraService.authorizationState == .restricted {
                            VStack(alignment: .leading, spacing: 12) {
                                Label(l10n.t(.photoCameraPermissionTitle), systemImage: "camera.metering.unknown")
                                    .font(TryOnTheme.bodyFont(size: 15, scale: layout.fontScale, weight: .semibold))
                                    .foregroundStyle(palette.warning)

                                Text(l10n.t(.photoCameraPermissionMessage))
                                    .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale))
                                    .foregroundStyle(palette.secondaryText)
                                    .editorialResponsiveText(lines: 3)
                            }
                            .editorialCard(cornerRadius: 18, padding: 16)
                        } else {
                            CameraPreviewView(
                                cameraService: cameraService,
                                poseReport: viewModel.selectedPortrait.poseReport,
                                l10n: l10n
                            )
                            .frame(height: layout.tier == .compact ? 230 : 280)
                        }

                        // Primary Capture & PhotosPicker Row
                        ViewThatFits(in: .horizontal) {
                            HStack(spacing: layout.gridSpacing) {
                                cameraCaptureButton(palette: palette)
                                libraryPickerButton(palette: palette)
                            }

                            VStack(spacing: 10) {
                                cameraCaptureButton(palette: palette)
                                libraryPickerButton(palette: palette)
                            }
                        }

                        // Saved Portraits Grid
                        VStack(alignment: .leading, spacing: 12) {
                            Text(l10n.t(.photoSavedPortraits))
                                .font(TryOnTheme.displayFont(size: 19, scale: layout.fontScale, weight: .regular))
                                .foregroundStyle(palette.primaryText)

                            LazyVGrid(columns: layout.twoColumnGridItems, spacing: layout.gridSpacing) {
                                ForEach(viewModel.portraits) { portrait in
                                    let isSelected = portrait.id == viewModel.selectedPortrait.id
                                    VStack(alignment: .leading, spacing: 8) {
                                        ZStack(alignment: .topTrailing) {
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
                                                        .font(.system(size: 42, weight: .ultraLight))
                                                        .foregroundStyle(Color.black.opacity(0.32))
                                                )

                                            if isSelected {
                                                Image(systemName: "checkmark.circle.fill")
                                                    .font(.system(size: 18))
                                                    .foregroundStyle(palette.primaryCTA)
                                                    .padding(8)
                                            }
                                        }

                                        Text(portrait.title)
                                            .font(TryOnTheme.bodyFont(size: 13, scale: layout.fontScale, weight: .semibold))
                                            .foregroundStyle(palette.primaryText)
                                            .lineLimit(1)

                                        Text(portrait.aspectRatioDescription)
                                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                            .foregroundStyle(palette.secondaryText)
                                            .lineLimit(1)

                                        HStack(spacing: 8) {
                                            Button {
                                                viewModel.selectedPortrait = portrait
                                            } label: {
                                                Text(l10n.t(.photoUseSelected))
                                                    .font(TryOnTheme.bodyFont(size: 11, scale: layout.fontScale, weight: .medium))
                                                    .foregroundStyle(isSelected ? palette.primaryCTAText : palette.primaryText)
                                                    .editorialResponsiveText(lines: 1)
                                                    .padding(.horizontal, 10)
                                                    .padding(.vertical, 6)
                                                    .frame(maxWidth: .infinity)
                                                    .background(
                                                        Capsule().fill(isSelected ? palette.primaryCTA : palette.secondaryCanvas)
                                                    )
                                            }
                                            .buttonStyle(.plain)

                                            if viewModel.portraits.count > 1 {
                                                Button {
                                                    viewModel.deletePortrait(portrait)
                                                } label: {
                                                    Image(systemName: "trash")
                                                        .font(.system(size: 12))
                                                        .foregroundStyle(palette.danger)
                                                        .padding(6)
                                                        .background(Circle().fill(palette.secondaryCanvas))
                                                }
                                                .buttonStyle(.plain)
                                            }
                                        }
                                    }
                                    .editorialCard(cornerRadius: 18, padding: 10)
                                }
                            }
                        }

                        // Posture & Lighting Guide Card
                        VStack(alignment: .leading, spacing: 10) {
                            Label(l10n.t(.photoPoseGuideTitle), systemImage: "viewfinder.circle")
                                .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                                .foregroundStyle(palette.primaryText)

                            guideRow(icon: "figure.stand", text: l10n.t(.photoPoseGuideTipStandStraight), palette: palette)
                            guideRow(icon: "sun.max", text: l10n.t(.photoPoseGuideTipLighting), palette: palette)
                            guideRow(icon: "tshirt", text: l10n.t(.photoPoseGuideTipFittedClothing), palette: palette)
                        }
                        .editorialCard(cornerRadius: 18, padding: 14)
                    }
                    .padding(.horizontal, layout.horizontalPadding)
                    .padding(.bottom, 28)
                }
            }
            .navigationTitle(l10n.t(.photoSetupTitle))
            #if os(iOS)
            .navigationBarTitleDisplayMode(.inline)
            #endif
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button(l10n.t(.actionDone)) {
                        dismiss()
                    }
                    .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                }
            }
            .onChange(of: selectedPhotoItem) { _, newItem in
                guard let newItem else { return }
                Task {
                    isAnalyzingPhoto = true
                    let data = try? await newItem.loadTransferable(type: Data.self)
                    let report = await VisionBodyAnalyzer.shared.analyzePortraitData(data ?? Data())
                    let newPortrait = UserPortrait(
                        title: "Library Portrait • 0\(viewModel.portraits.count + 1)",
                        createdAt: .now,
                        aspectRatioDescription: "3:4 • Vision Verified",
                        primaryToneHex: 0xE5E0D8,
                        secondaryToneHex: 0xC4BCB0,
                        poseReport: report,
                        isSampleModel: false,
                        imageData: data
                    )
                    viewModel.addPortrait(newPortrait)
                    isAnalyzingPhoto = false
                }
            }
        }
    }

    @ViewBuilder
    private func cameraCaptureButton(palette: TryOnTheme.Palette) -> some View {
        Button {
            Task {
                let granted = await cameraService.requestCameraAccess()
                if granted {
                    let captured = await cameraService.captureStudioPortrait(existingCount: viewModel.portraits.count)
                    viewModel.addPortrait(captured)
                }
            }
        } label: {
            HStack(spacing: 8) {
                Image(systemName: "camera.fill")
                    .font(.system(size: 14, weight: .semibold))
                Text(l10n.t(.photoCaptureCamera))
                    .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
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
    }

    @ViewBuilder
    private func libraryPickerButton(palette: TryOnTheme.Palette) -> some View {
        PhotosPicker(selection: $selectedPhotoItem, matching: .images) {
            HStack(spacing: 8) {
                Image(systemName: "photo.on.rectangle")
                    .font(.system(size: 14, weight: .semibold))
                Text(l10n.t(.photoChooseLibrary))
                    .font(TryOnTheme.bodyFont(size: 14, scale: layout.fontScale, weight: .semibold))
                    .editorialResponsiveText(lines: 1)
            }
            .foregroundStyle(palette.primaryText)
            .frame(maxWidth: .infinity)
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

    @ViewBuilder
    private func guideRow(icon: String, text: String, palette: TryOnTheme.Palette) -> some View {
        HStack(alignment: .top, spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(palette.accent)
                .frame(width: 20)
            Text(text)
                .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale))
                .foregroundStyle(palette.secondaryText)
                .editorialResponsiveText(lines: 3)
        }
    }
}
