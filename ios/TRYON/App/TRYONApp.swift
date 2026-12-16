import SwiftUI

/// Entry point for the TRYON Luxury Virtual Try-On iOS Application.
@main
public struct TRYONApp: App {
    @State private var viewModel = TryOnViewModel()
    @State private var localizationManager = LocalizationManager()

    public init() {}

    public var body: some Scene {
        WindowGroup {
            RootCoordinatorView(viewModel: viewModel)
                .environment(localizationManager)
                .tint(LiquidGlassPalette.burgundyPrimary)
        }
    }
}
