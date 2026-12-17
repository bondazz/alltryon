import SwiftUI
import PhotosUI
#if canImport(UIKit)
import UIKit
#endif

/// Screen 05: Explore / Garment Selection — 1:1 Parity with Android, 4-language localized
public struct GarmentSelectionView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n
    @State private var pickedItem: PhotosPickerItem? = nil

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    private struct DateGroup: Identifiable {
        let id: String
        let label: String
        let items: [GarmentItem]
    }

    private var groupedByDate: [DateGroup] {
        let grouped = Dictionary(grouping: viewModel.garments) { formatLocalizedDate($0.createdAt) }
        return grouped
            .sorted { ($0.value.first?.createdAt ?? .distantPast) > ($1.value.first?.createdAt ?? .distantPast) }
            .map { DateGroup(id: $0.key, label: $0.key, items: $0.value) }
    }

    public var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 4) {
                    Text(l10n.t(.tabExplore))
                        .font(.system(size: 24, weight: .bold))
                        .foregroundStyle(.white)
                    Text(l10n.t(.exploreSubtitle))
                        .font(.system(size: 13))
                        .foregroundStyle(Color.white.opacity(0.82))
                }

                PhotosPicker(selection: $pickedItem, matching: .images) {
                    AtelierLiquidGlassCard(cornerRadius: 20) {
                        HStack(spacing: 12) {
                            LiquidGlassSurface(cornerRadius: 14, darkTinted: false, shadowRadius: 0) {
                                Image(systemName: "photo.badge.plus")
                                    .font(.system(size: 19, weight: .medium))
                                    .foregroundStyle(.white)
                                    .frame(width: 44, height: 44)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(l10n.t(.exploreUploadGarment))
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                Text(l10n.t(.exploreUploadSubtitle))
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            }
                            Spacer()
                        }
                        .padding(14)
                    }
                }
                .onChange(of: pickedItem) { _, newItem in
                    guard let newItem else { return }
                    Task {
                        if let data = try? await newItem.loadTransferable(type: Data.self) {
                            viewModel.addCustomGarment(imageData: data, assignToActiveSlot: false)
                        }
                        pickedItem = nil
                    }
                }

                if viewModel.garments.isEmpty {
                    AtelierLiquidGlassCard(cornerRadius: 22) {
                        Text(l10n.t(.exploreEmptyPrompt))
                            .font(.system(size: 13.5))
                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            .multilineTextAlignment(.center)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 38)
                            .padding(.horizontal, 16)
                    }
                } else {
                    ForEach(groupedByDate) { group in
                        VStack(alignment: .leading, spacing: 10) {
                            LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 0) {
                                Text(group.label)
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 6)
                            }

                            let cols = [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)]
                            LazyVGrid(columns: cols, spacing: 14) {
                                ForEach(group.items) { garment in
                                    let isSelected = viewModel.selectedGarment?.id == garment.id
                                    VStack(spacing: 8) {
                                        LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 8) {
                                            ZStack {
                                                GarmentImageView(garment: garment)
                                                    .aspectRatio(0.74, contentMode: .fill)
                                                    .clipped()

                                                VStack {
                                                    HStack {
                                                        Button {
                                                            viewModel.deleteGarment(id: garment.id)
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

                                                        Button {
                                                            viewModel.toggleFavorite(for: garment.id)
                                                        } label: {
                                                            LiquidGlassSurface(cornerRadius: 17, darkTinted: true, shadowRadius: 0) {
                                                                Image(systemName: garment.isFavorite ? "heart.fill" : "heart")
                                                                    .font(.system(size: 14, weight: .medium))
                                                                    .foregroundStyle(garment.isFavorite ? Color(red: 1.0, green: 0.42, blue: 0.55) : .white)
                                                                    .frame(width: 34, height: 34)
                                                            }
                                                        }
                                                        .buttonStyle(.plain)
                                                    }
                                                    .padding(8)
                                                    Spacer()
                                                }
                                            }
                                            .aspectRatio(0.74, contentMode: .fit)
                                        }
                                        .onTapGesture {
                                            viewModel.selectGarmentForStudio(garment)
                                        }

                                        Button {
                                            viewModel.selectGarmentForStudio(garment)
                                        } label: {
                                            LiquidGlassSurface(cornerRadius: 18, darkTinted: isSelected, shadowRadius: 0) {
                                                HStack(spacing: 5) {
                                                    if isSelected {
                                                        Image(systemName: "checkmark")
                                                            .font(.system(size: 12, weight: .bold))
                                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                                    }
                                                    Text(isSelected ? l10n.t(.exploreSelectedButton) : l10n.t(.exploreSelectButton))
                                                        .font(.system(size: 13, weight: .semibold))
                                                        .foregroundStyle(.white)
                                                }
                                                .frame(maxWidth: .infinity)
                                                .padding(.vertical, 9)
                                            }
                                        }
                                        .buttonStyle(.plain)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 108)
        }
    }

    private func formatLocalizedDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: l10n.currentLanguage.rawValue)
        formatter.dateFormat = "dd MMMM yyyy"
        return formatter.string(from: date)
    }
}

public struct GarmentImageView: View {
    public let garment: GarmentItem

    public init(garment: GarmentItem) {
        self.garment = garment
    }

    public var body: some View {
        #if canImport(UIKit)
        if let data = garment.customImageData, let uiImage = UIImage(data: data) {
            Image(uiImage: uiImage)
                .resizable()
                .scaledToFill()
        } else if let urlStr = garment.remoteImageUrl, let url = URL(string: urlStr) {
            AsyncImage(url: url) { img in
                img.resizable().scaledToFill()
            } placeholder: {
                Color(red: 0.96, green: 0.89, blue: 0.91)
            }
        } else {
            ZStack {
                Color(red: 0.96, green: 0.89, blue: 0.91)
                Image(systemName: "tshirt")
                    .font(.system(size: 32))
                    .foregroundStyle(LiquidGlassPalette.burgundyPrimary.opacity(0.6))
            }
        }
        #else
        Color(red: 0.96, green: 0.89, blue: 0.91)
        #endif
    }
}
