import SwiftUI

#if !TESTING_LIBRARY_ONLY
@main
#endif
public struct TRYONApp: App {
    @State private var viewModel = TryOnViewModel()
    @State private var l10n = LocalizationManager.shared

    public init() {}

    public var body: some Scene {
        WindowGroup {
            RootCoordinatorView(viewModel: viewModel, l10n: l10n)
                .onOpenURL { url in
                    handleIncomingURL(url)
                }
                .onAppear {
                    checkForPendingAppGroupGarment()
                }
        }
    }

    private func handleIncomingURL(_ url: URL) {
        guard url.scheme == AppGroupConfig.urlScheme else { return }

        if url.host == "lens-import" {
            checkForPendingAppGroupGarment()
        }
    }

    private func checkForPendingAppGroupGarment() {
        guard let data = AppGroupConfig.sharedUserDefaults?.data(forKey: AppGroupConfig.sharedGarmentKey),
              let payload = try? JSONDecoder().decode(SharedGarmentPayload.self, from: data) else {
            return
        }

        // Clean processed payload
        AppGroupConfig.sharedUserDefaults?.removeObject(forKey: AppGroupConfig.sharedGarmentKey)

        if let containerURL = AppGroupConfig.sharedContainerURL {
            let imageURL = containerURL.appendingPathComponent(payload.relativeImagePath)
            if FileManager.default.fileExists(atPath: imageURL.path) {
                viewModel.activeTab = .studio
                viewModel.selectedGarment = GarmentItem(
                    id: payload.id,
                    titleAz: "Lens: \(payload.sourceApp) Geyimi",
                    titleEn: "Lens: \(payload.sourceApp) Garment",
                    titleTr: "Lens: \(payload.sourceApp) Giysisi",
                    titleRu: "Lens: Одежда из \(payload.sourceApp)",
                    brand: payload.sourceApp,
                    category: .jackets,
                    fabricCompositionAz: "Lens tərəfindən aşkar edilmiş parça",
                    fabricCompositionEn: "Lens detected apparel",
                    fabricCompositionTr: "Lens ile algılanan giysi",
                    fabricCompositionRu: "Ткань, распознанная Lens",
                    silhouetteNoteAz: "Lens avtomatik analizi",
                    silhouetteNoteEn: "Lens automated analysis",
                    silhouetteNoteTr: "Lens otomatik analiz",
                    silhouetteNoteRu: "Автоматический анализ Lens",
                    primaryColorHex: 0xFF171B1A,
                    secondaryColorHex: 0xFF2A312E,
                    accentColorHex: 0xFFD7F17A,
                    isCustomUpload: true,
                    customImageUri: imageURL.path
                )
            }
        }
    }
}
