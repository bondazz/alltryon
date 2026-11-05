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
        }
    }
}
