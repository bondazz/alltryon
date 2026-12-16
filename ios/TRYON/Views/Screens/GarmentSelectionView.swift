import SwiftUI
import PhotosUI
#if canImport(UIKit)
import UIKit
#endif

/// Screen 05: Explore / Geyim Seçimi — 100% Parity with Android:
/// - NO search bar, NO category filters
/// - Liquid Glass custom garment upload card
/// - Grouped by formatted date (left-aligned Burgundy Liquid Glass pill)
/// - 2-column grid: NO text beneath images, top-left Liquid Glass Delete, top-right Liquid Glass Favorite Heart,
///   sole bottom Liquid Glass "Geyimi seç" / "Seçildi" button
public struct GarmentSelectionView: View {
    @Bindable public var viewModel: TryOnViewModel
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
        let grouped = Dictionary(grouping: viewModel.garments) { formatAzerbaijaniDate($0.createdAt) }
        return grouped
            .sorted { ($0.value.first?.createdAt ?? .distantPast) > ($1.value.first?.createdAt ?? .distantPast) }
            .map { DateGroup(id: $0.key, label: $0.key, items: $0.value) }
    }

    public var body: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                // Header
                VStack(alignment: .leading, spacing: 4) {
                    Text("Explore")
                        .font(.system(size: 24, weight: .bold))
                        .foregroundStyle(.white)
                    Text("Kolleksiyadakı geyimləri seçin və ya öz qarderobunuzdan əlavə edin")
                        .font(.system(size: 13))
                        .foregroundStyle(Color.white.opacity(0.82))
                }

                // Upload Custom Garment Liquid Glass Card
                PhotosPicker(selection: $pickedItem, matching: .images) {
                    AtelierLiquidGlassCard(cornerRadius: 20) {
                        HStack(spacing: 12) {
                            LiquidGlassSurface(cornerRadius: 14, darkTinted: false, shadowRadius: 4) {
                                Image(systemName: "photo.badge.plus")
                                    .font(.system(size: 19, weight: .medium))
                                    .foregroundStyle(.white)
                                    .frame(width: 44, height: 44)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text("Öz geyimini yüklə")
                                    .font(.system(size: 15, weight: .semibold))
                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                Text("Qalereyadan yeni geyim şəkli əlavə edin")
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
                        Text("Heç bir geyim yoxdur.\nYuxarıdakı düymə ilə qalereyadan geyim əlavə edin.")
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
                            // Date Pill
                            LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 4) {
                                Text(group.label)
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(.white)
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 6)
                            }

                            // 2-Column Grid
                            let cols = [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)]
                            LazyVGrid(columns: cols, spacing: 14) {
                                ForEach(group.items) { garment in
                                    let isSelected = viewModel.selectedGarment?.id == garment.id
                                    VStack(spacing: 8) {
                                        // Image Card
                                        LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 8) {
                                            ZStack {
                                                GarmentImageView(garment: garment)
                                                    .aspectRatio(0.74, contentMode: .fill)
                                                    .clipped()

                                                // Top-Left Delete + Top-Right Favorite
                                                VStack {
                                                    HStack {
                                                        Button {
                                                            viewModel.deleteGarment(id: garment.id)
                                                        } label: {
                                                            LiquidGlassSurface(cornerRadius: 17, darkTinted: true, shadowRadius: 4) {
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
                                                            LiquidGlassSurface(cornerRadius: 17, darkTinted: true, shadowRadius: 4) {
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

                                        // Sole bottom button: "Geyimi seç" / "Seçildi"
                                        Button {
                                            viewModel.selectGarmentForStudio(garment)
                                        } label: {
                                            LiquidGlassSurface(cornerRadius: 18, darkTinted: isSelected, shadowRadius: 4) {
                                                HStack(spacing: 5) {
                                                    if isSelected {
                                                        Image(systemName: "checkmark")
                                                            .font(.system(size: 12, weight: .bold))
                                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                                    }
                                                    Text(isSelected ? "Seçildi" : "Geyimi seç")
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

    private func formatAzerbaijaniDate(_ date: Date) -> String {
        let cal = Calendar.current
        let day = cal.component(.day, from: date)
        let month = cal.component(.month, from: date)
        let year = cal.component(.year, from: date)
        let months = ["", "Yanvar", "Fevral", "Mart", "Aprel", "May", "İyun", "İyul", "Avqust", "Sentyabr", "Oktyabr", "Noyabr", "Dekabr"]
        return String(format: "%02d %@ %d", day, months[max(1, min(12, month))], year)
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
