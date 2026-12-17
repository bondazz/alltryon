import SwiftUI
import PhotosUI

/// Screen 04: Model & Portrait Setup — 1:1 Parity with Android, fully localized & scrubbed of technical terms
public struct PhotoSetupView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n
    public let onClose: () -> Void

    @State private var pickedPortraitItem: PhotosPickerItem? = nil
    @State private var showCameraPicker: Bool = false

    public init(viewModel: TryOnViewModel, onClose: @escaping () -> Void) {
        self.viewModel = viewModel
        self.onClose = onClose
    }

    public var body: some View {
        ZStack {
            LiquidGlassAmbientBackdrop()

            ScrollView(showsIndicators: false) {
                VStack(alignment: .leading, spacing: 16) {
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(l10n.t(.photoSetupTitle))
                                .font(.system(size: 22, weight: .bold))
                                .foregroundStyle(.white)
                            Text(l10n.t(.photoSetupSubtitle))
                                .font(.system(size: 13))
                                .foregroundStyle(Color.white.opacity(0.82))
                        }
                        Spacer()
                        Button(action: onClose) {
                            LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 0) {
                                Image(systemName: "xmark")
                                    .font(.system(size: 16, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .frame(width: 40, height: 40)
                            }
                        }
                        .buttonStyle(.plain)
                    }

                    HStack(spacing: 10) {
                        PhotosPicker(selection: $pickedPortraitItem, matching: .images) {
                            HStack(spacing: 8) {
                                Image(systemName: "photo.on.rectangle.angled")
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                Text(l10n.t(.photoChooseLibrary))
                                    .font(.system(size: 14, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .lineLimit(1)
                            }
                            .frame(maxWidth: .infinity)
                            .frame(height: 52)
                            .background {
                                Capsule().fill(
                                    LinearGradient(
                                        colors: [Color(red: 0x7B / 255, green: 0x19 / 255, blue: 0x34 / 255), Color(red: 0x2F / 255, green: 0x04 / 255, blue: 0x10 / 255)],
                                        startPoint: .top,
                                        endPoint: .bottom
                                    )
                                )
                            }
                            .overlay {
                                Capsule().strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.85), lineWidth: 1)
                            }
                        }
                        .onChange(of: pickedPortraitItem) { _, newItem in
                            guard let newItem else { return }
                            Task {
                                if let data = try? await newItem.loadTransferable(type: Data.self) {
                                    viewModel.addPortrait(imageData: data, title: l10n.t(.studioSlotModel))
                                    onClose()
                                }
                                pickedPortraitItem = nil
                            }
                        }

                        Button {
                            showCameraPicker = true
                        } label: {
                            LiquidGlassSurface(cornerRadius: 26, darkTinted: false, shadowRadius: 0) {
                                HStack(spacing: 8) {
                                    Image(systemName: "camera")
                                        .font(.system(size: 15, weight: .semibold))
                                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                    Text(l10n.t(.photoCaptureCamera))
                                        .font(.system(size: 14, weight: .semibold))
                                        .foregroundStyle(.white)
                                        .lineLimit(1)
                                }
                                .frame(maxWidth: .infinity)
                                .frame(height: 52)
                            }
                        }
                        .buttonStyle(.plain)
                    }

                    if viewModel.portraits.isEmpty {
                        AtelierLiquidGlassCard(cornerRadius: 22) {
                            Text(l10n.t(.photoEmptyPrompt))
                                .font(.system(size: 13.5))
                                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                .multilineTextAlignment(.center)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 36)
                                .padding(.horizontal, 16)
                        }
                    } else {
                        let cols = [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)]
                        LazyVGrid(columns: cols, spacing: 12) {
                            ForEach(viewModel.portraits) { portrait in
                                let isSelected = portrait.id == viewModel.selectedPortrait.id
                                LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 8) {
                                    ZStack {
                                        PortraitImageView(portrait: portrait)
                                            .aspectRatio(0.74, contentMode: .fill)
                                            .clipped()

                                        VStack {
                                            HStack {
                                                Button {
                                                    viewModel.deletePortrait(id: portrait.id)
                                                } label: {
                                                    LiquidGlassSurface(cornerRadius: 17, darkTinted: true, shadowRadius: 0) {
                                                        Image(systemName: "trash")
                                                            .font(.system(size: 13.5, weight: .medium))
                                                            .foregroundStyle(.white)
                                                            .frame(width: 34, height: 34)
                                                    }
                                                }
                                                .buttonStyle(.plain)

                                                Spacer()

                                                if isSelected {
                                                    LiquidGlassSurface(cornerRadius: 17, darkTinted: true, shadowRadius: 0) {
                                                        Image(systemName: "checkmark.circle.fill")
                                                            .font(.system(size: 18, weight: .semibold))
                                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                                            .frame(width: 34, height: 34)
                                                    }
                                                }
                                            }
                                            .padding(8)
                                            Spacer()
                                        }
                                    }
                                    .aspectRatio(0.74, contentMode: .fit)
                                }
                                .overlay {
                                    if isSelected {
                                        RoundedRectangle(cornerRadius: 22, style: .continuous)
                                            .strokeBorder(LiquidGlassPalette.burgundyRimBright, lineWidth: 2)
                                    }
                                }
                                .onTapGesture {
                                    viewModel.selectPortrait(portrait)
                                    onClose()
                                }
                            }
                        }
                    }

                    AtelierLiquidGlassCard(cornerRadius: 18) {
                        HStack(spacing: 10) {
                            LiquidGlassSurface(cornerRadius: 17, darkTinted: false, shadowRadius: 0) {
                                Image(systemName: "lock.fill")
                                    .font(.system(size: 14))
                                    .foregroundStyle(.white)
                                    .frame(width: 34, height: 34)
                            }
                            Text(l10n.t(.photoPrivacyNote))
                                .font(.system(size: 12.5))
                                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                        }
                        .padding(12)
                    }

                    AtelierPrimaryButton(l10n.t(.photoUseSelected), action: onClose)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 14)
            }
        }
        .fullScreenCover(isPresented: $showCameraPicker) {
            #if canImport(UIKit)
            NativeCameraPicker { data in
                viewModel.addPortrait(imageData: data, title: l10n.t(.studioSlotModel))
                onClose()
            }
            .ignoresSafeArea()
            #endif
        }
    }
}
