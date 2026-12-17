import SwiftUI
import PhotosUI
#if canImport(UIKit)
import UIKit
#endif

/// Screen 06: Virtual Try-On Studio — 1:1 Parity with Android:
/// - Top horizontal slots: Model + Garment 1 + Garment 2 + Garment 3 (+ Add)
/// - Large Liquid Glass Canvas with pure WebGL1 Mesh Drift Shader during generation
/// - Fully localized across AZ/EN/TR/RU with zero technical terms
public struct TryOnStudioView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n

    @State private var pickedGarmentItem: PhotosPickerItem? = nil
    @State private var showFullscreenResult: Bool = false
    @State private var showCameraPicker: Bool = false

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    private var hasResult: Bool {
        viewModel.currentResult?.resultImageData != nil || !(viewModel.currentResult?.resultImageUrl ?? "").isEmpty
    }

    public var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 14) {
                // Header
                VStack(alignment: .leading, spacing: 2) {
                    Text(l10n.t(.studioHeaderTitle))
                        .font(.system(size: 22, weight: .bold))
                        .foregroundStyle(.white)
                    Text(l10n.t(.studioHeaderSubtitle))
                        .font(.system(size: 13))
                        .foregroundStyle(Color.white.opacity(0.82))
                }

                // Top Row: Model + Garment 1 + Garment 2 + Garment 3
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        Button {
                            viewModel.showPhotoSetupSheet = true
                        } label: {
                            LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 6) {
                                ZStack(alignment: .bottom) {
                                    PortraitImageView(portrait: viewModel.selectedPortrait)
                                        .frame(width: 76, height: 76)
                                        .clipped()
                                    slotBottomLabel(l10n.t(.studioSlotModel))
                                }
                                .frame(width: 76, height: 76)
                            }
                        }
                        .buttonStyle(.plain)

                        garmentSlot(slot: 1, title: "\(l10n.t(.studioSlotGarment)) 1", garment: viewModel.selectedGarment, removable: false)
                        garmentSlot(slot: 2, title: "\(l10n.t(.studioSlotGarment)) 2", garment: viewModel.secondaryGarment, removable: true)

                        if let g3 = viewModel.tertiaryGarment {
                            garmentSlot(slot: 3, title: "\(l10n.t(.studioSlotGarment)) 3", garment: g3, removable: true)
                        } else {
                            Button {
                                viewModel.activeGarmentSlotIndex = 3
                                viewModel.showGarmentSourceSheet = true
                            } label: {
                                LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 4) {
                                    VStack(spacing: 4) {
                                        Image(systemName: "plus")
                                            .font(.system(size: 18, weight: .semibold))
                                            .foregroundStyle(.white)
                                        Text(l10n.t(.studioSlotAdd))
                                            .font(.system(size: 10, weight: .semibold))
                                            .foregroundStyle(Color.white.opacity(0.90))
                                    }
                                    .frame(width: 76, height: 76)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }

                // Big Preview / Mesh Drift Shader / Result Canvas
                LiquidGlassSurface(cornerRadius: 26, darkTinted: hasResult && !viewModel.isGenerating, shadowRadius: 12) {
                    ZStack {
                        if viewModel.isGenerating {
                            MeshDriftShaderView()
                        } else if hasResult, let res = viewModel.currentResult {
                            resultImage(res)
                                .frame(maxWidth: .infinity, maxHeight: .infinity)
                                .clipped()

                            VStack {
                                HStack {
                                    LiquidGlassSurface(cornerRadius: 16, darkTinted: true, shadowRadius: 0) {
                                        Text(l10n.t(.studioResultBadge))
                                            .font(.system(size: 11, weight: .bold))
                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                            .padding(.horizontal, 12)
                                            .padding(.vertical, 6)
                                    }
                                    Spacer()
                                    Button {
                                        showFullscreenResult = true
                                    } label: {
                                        LiquidGlassSurface(cornerRadius: 19, darkTinted: true, shadowRadius: 0) {
                                            Image(systemName: "arrow.up.left.and.arrow.down.right")
                                                .font(.system(size: 15, weight: .semibold))
                                                .foregroundStyle(.white)
                                                .frame(width: 38, height: 38)
                                        }
                                    }
                                    .buttonStyle(.plain)
                                }
                                .padding(12)

                                Spacer()

                                HStack {
                                    Text(l10n.t(.studioTapToZoom))
                                        .font(.system(size: 12, weight: .medium))
                                        .foregroundStyle(.white.opacity(0.95))
                                    Spacer()
                                    Button {
                                        viewModel.saveCurrentResultToWardrobe()
                                    } label: {
                                        LiquidGlassSurface(cornerRadius: 14, darkTinted: res.isSavedToWardrobe, shadowRadius: 0) {
                                            Text(res.isSavedToWardrobe ? l10n.t(.studioSavedShort) : l10n.t(.studioSaveShort))
                                                .font(.system(size: 11, weight: .semibold))
                                                .foregroundStyle(.white)
                                                .padding(.horizontal, 12)
                                                .padding(.vertical, 5)
                                        }
                                    }
                                    .buttonStyle(.plain)
                                }
                                .padding(.horizontal, 14)
                                .padding(.vertical, 12)
                                .background(
                                    LinearGradient(colors: [.clear, Color.black.opacity(0.75)], startPoint: .top, endPoint: .bottom)
                                )
                            }
                        } else {
                            PortraitImageView(portrait: viewModel.selectedPortrait)
                                .frame(maxWidth: .infinity, maxHeight: .infinity)
                                .clipped()

                            VStack {
                                HStack {
                                    LiquidGlassSurface(cornerRadius: 16, darkTinted: true, shadowRadius: 0) {
                                        Text(l10n.t(.studioPreviewBadge))
                                            .font(.system(size: 11, weight: .semibold))
                                            .foregroundStyle(.white)
                                            .padding(.horizontal, 12)
                                            .padding(.vertical, 6)
                                    }
                                    Spacer()
                                }
                                .padding(12)

                                Spacer()

                                Text(l10n.t(.studioSelectPromptHint))
                                    .font(.system(size: 12, weight: .medium))
                                    .foregroundStyle(.white.opacity(0.95))
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 12)
                                    .background(
                                        LinearGradient(colors: [.clear, Color.black.opacity(0.75)], startPoint: .top, endPoint: .bottom)
                                    )
                            }
                        }
                    }
                    .frame(height: 430)
                }
                .onTapGesture {
                    if !viewModel.isGenerating && hasResult {
                        showFullscreenResult = true
                    }
                }

                if let err = viewModel.generationErrorMessage {
                    AtelierLiquidGlassCard(cornerRadius: 18) {
                        HStack(spacing: 10) {
                            Image(systemName: "exclamationmark.circle")
                                .foregroundStyle(.red)
                            Text(err)
                                .font(.system(size: 12.5))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            Spacer()
                            Button {
                                viewModel.generationErrorMessage = nil
                            } label: {
                                Image(systemName: "xmark")
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            }
                            .buttonStyle(.plain)
                        }
                        .padding(12)
                    }
                }

                // Primary CTA
                AtelierPrimaryButton(
                    hasResult ? l10n.t(.studioRegenerateCTA) : l10n.t(.studioStartTryOnCTA),
                    systemIcon: "sparkles",
                    isEnabled: !viewModel.isGenerating
                ) {
                    viewModel.generateTryOn()
                }

                // Secondary Row: Save + Share
                HStack(spacing: 10) {
                    AtelierSecondaryButton(
                        viewModel.currentResult?.isSavedToWardrobe == true
                            ? l10n.t(.resultSavedConfirmation)
                            : l10n.t(.resultSaveToWardrobe),
                        systemIcon: "bookmark"
                    ) {
                        viewModel.saveCurrentResultToWardrobe()
                    }
                    #if canImport(UIKit)
                    if let data = viewModel.currentResult?.resultImageData,
                       let uiImg = UIImage(data: data) {
                        ShareLink(item: Image(uiImage: uiImg), preview: SharePreview("alltryon", image: Image(uiImage: uiImg))) {
                            LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 6) {
                                HStack(spacing: 6) {
                                    Image(systemName: "square.and.arrow.up")
                                        .font(.system(size: 14, weight: .semibold))
                                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                    Text(l10n.t(.resultShareLook))
                                        .font(.system(size: 13.5, weight: .semibold))
                                        .foregroundStyle(.white)
                                }
                                .frame(maxWidth: .infinity)
                                .frame(height: 46)
                            }
                        }
                    }
                    #endif
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 108)
        }
        .sheet(isPresented: $viewModel.showGarmentSourceSheet) {
            garmentSourceSheet
                .presentationDetents([.medium])
        }
        .fullScreenCover(isPresented: $showCameraPicker) {
            #if canImport(UIKit)
            NativeCameraPicker { data in
                viewModel.addCustomGarment(imageData: data, assignToActiveSlot: true)
            }
            .ignoresSafeArea()
            #endif
        }
        .fullScreenCover(isPresented: $showFullscreenResult) {
            if let res = viewModel.currentResult {
                ZStack(alignment: .topTrailing) {
                    Color.black.ignoresSafeArea()
                    resultImage(res)
                        .scaledToFit()
                        .ignoresSafeArea()
                    Button {
                        showFullscreenResult = false
                    } label: {
                        LiquidGlassSurface(cornerRadius: 22, darkTinted: true, shadowRadius: 0) {
                            Image(systemName: "xmark")
                                .font(.system(size: 17, weight: .semibold))
                                .foregroundStyle(.white)
                                .frame(width: 44, height: 44)
                        }
                    }
                    .buttonStyle(.plain)
                    .padding(20)
                }
            }
        }
    }

    @ViewBuilder
    private func garmentSlot(slot: Int, title: String, garment: GarmentItem?, removable: Bool) -> some View {
        let isSelected = viewModel.activeGarmentSlotIndex == slot
        Button {
            viewModel.activeGarmentSlotIndex = slot
            viewModel.showGarmentSourceSheet = true
        } label: {
            LiquidGlassSurface(cornerRadius: 16, darkTinted: isSelected, shadowRadius: 6) {
                ZStack {
                    if let garment {
                        GarmentImageView(garment: garment)
                            .frame(width: 76, height: 76)
                            .clipped()
                        VStack {
                            if removable {
                                HStack {
                                    Spacer()
                                    Button {
                                        viewModel.removeGarmentFromSlot(slot)
                                    } label: {
                                        LiquidGlassSurface(cornerRadius: 10, darkTinted: true, shadowRadius: 0) {
                                            Image(systemName: "xmark")
                                                .font(.system(size: 9, weight: .bold))
                                                .foregroundStyle(.white)
                                                .frame(width: 20, height: 20)
                                        }
                                    }
                                    .buttonStyle(.plain)
                                    .padding(3)
                                }
                            }
                            Spacer()
                            slotBottomLabel(title)
                        }
                    } else {
                        VStack(spacing: 4) {
                            LiquidGlassSurface(cornerRadius: 15, darkTinted: true, shadowRadius: 0) {
                                Image(systemName: "plus")
                                    .font(.system(size: 14, weight: .semibold))
                                    .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                    .frame(width: 30, height: 30)
                            }
                            Text(title)
                                .font(.system(size: 10, weight: .semibold))
                                .foregroundStyle(Color.white.opacity(0.90))
                        }
                    }
                }
                .frame(width: 76, height: 76)
            }
        }
        .buttonStyle(.plain)
    }

    private func slotBottomLabel(_ title: String) -> some View {
        Text(title)
            .font(.system(size: 10, weight: .semibold))
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 3)
            .background(
                LinearGradient(colors: [.clear, LiquidGlassPalette.burgundyDeep.opacity(0.85)], startPoint: .top, endPoint: .bottom)
            )
    }

    @ViewBuilder
    private func resultImage(_ res: TryOnResultItem) -> some View {
        #if canImport(UIKit)
        if let data = res.resultImageData, let uiImg = UIImage(data: data) {
            Image(uiImage: uiImg).resizable().scaledToFill()
        } else if let urlStr = res.resultImageUrl, let url = URL(string: urlStr) {
            AsyncImage(url: url) { img in img.resizable().scaledToFill() } placeholder: { MeshDriftShaderView() }
        } else {
            Image("slide_after").resizable().scaledToFill()
        }
        #else
        Image("slide_after").resizable().scaledToFill()
        #endif
    }

    private var garmentSourceSheet: some View {
        ZStack {
            Color(red: 0x3A / 255, green: 0x07 / 255, blue: 0x15 / 255).ignoresSafeArea()
            VStack(alignment: .leading, spacing: 14) {
                Text("\(l10n.t(.studioSlotGarment)) \(viewModel.activeGarmentSlotIndex)")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundStyle(.white)
                Text(l10n.t(.studioSourceSubtitle))
                    .font(.system(size: 13))
                    .foregroundStyle(LiquidGlassPalette.roseMutedText)

                Button {
                    viewModel.showGarmentSourceSheet = false
                    viewModel.activeTab = .explore
                } label: {
                    AtelierLiquidGlassCard(cornerRadius: 20) {
                        HStack(spacing: 14) {
                            LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 0) {
                                Image(systemName: "hanger")
                                    .font(.system(size: 18, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .frame(width: 44, height: 44)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(l10n.t(.studioSourceCatalogTitle))
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                Text(l10n.t(.studioSourceCatalogDesc))
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            }
                            Spacer()
                        }
                        .padding(14)
                    }
                }
                .buttonStyle(.plain)

                Button {
                    viewModel.showGarmentSourceSheet = false
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                        showCameraPicker = true
                    }
                } label: {
                    AtelierLiquidGlassCard(cornerRadius: 20) {
                        HStack(spacing: 14) {
                            LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 0) {
                                Image(systemName: "camera")
                                    .font(.system(size: 18, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .frame(width: 44, height: 44)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(l10n.t(.studioSourceCameraTitle))
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                Text(l10n.t(.studioSourceCameraDesc))
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            }
                            Spacer()
                        }
                        .padding(14)
                    }
                }
                .buttonStyle(.plain)

                PhotosPicker(selection: $pickedGarmentItem, matching: .images) {
                    AtelierLiquidGlassCard(cornerRadius: 20) {
                        HStack(spacing: 14) {
                            LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 0) {
                                Image(systemName: "photo.on.rectangle")
                                    .font(.system(size: 18, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .frame(width: 44, height: 44)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(l10n.t(.studioSourceGalleryTitle))
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                Text(l10n.t(.studioSourceGalleryDesc))
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            }
                            Spacer()
                        }
                        .padding(14)
                    }
                }
                .onChange(of: pickedGarmentItem) { _, newItem in
                    guard let newItem else { return }
                    Task {
                        if let data = try? await newItem.loadTransferable(type: Data.self) {
                            viewModel.addCustomGarment(imageData: data, assignToActiveSlot: true)
                            viewModel.showGarmentSourceSheet = false
                        }
                        pickedGarmentItem = nil
                    }
                }

                Spacer()
            }
            .padding(20)
        }
    }
}

public struct PortraitImageView: View {
    public let portrait: UserPortrait

    public init(portrait: UserPortrait) {
        self.portrait = portrait
    }

    public var body: some View {
        #if canImport(UIKit)
        if let data = portrait.imageData, let uiImg = UIImage(data: data) {
            Image(uiImage: uiImg).resizable().scaledToFill()
        } else if let urlStr = portrait.remoteImageUrl, let url = URL(string: urlStr) {
            AsyncImage(url: url) { img in img.resizable().scaledToFill() } placeholder: { Image("slide_before").resizable().scaledToFill() }
        } else {
            Image("slide_before").resizable().scaledToFill()
        }
        #else
        Image("slide_before").resizable().scaledToFill()
        #endif
    }
}
