import SwiftUI

/// Screen 01 — Launch / Brand Entry:
/// Minimal monogram & editorial wordmark `TRYON` with zero artificial delay and smooth opacity transition.
public struct LaunchView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    public let l10n: LocalizationManager
    public let onFinished: () -> Void

    @State private var appeared: Bool = false

    public init(l10n: LocalizationManager, onFinished: @escaping () -> Void) {
        self.l10n = l10n
        self.onFinished = onFinished
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        ZStack {
            palette.primaryCanvas
                .ignoresSafeArea()

            VStack(spacing: 18) {
                Spacer()

                // Minimalist Atelier Monogram Emblem
                ZStack {
                    Circle()
                        .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                        .frame(width: 72, height: 72)

                    Text("T")
                        .font(TryOnTheme.displayFont(size: 32, scale: layout.fontScale, weight: .light))
                        .foregroundStyle(palette.primaryText)
                }
                .scaleEffect(appeared ? 1.0 : 0.94)
                .opacity(appeared ? 1.0 : 0.0)

                Text(l10n.t(.appTitle))
                    .font(TryOnTheme.displayFont(size: 38, scale: layout.fontScale, weight: .regular))
                    .tracking(8)
                    .foregroundStyle(palette.primaryText)
                    .editorialResponsiveText(lines: 1)

                Text(l10n.t(.quietLuxurySubtitle))
                    .font(TryOnTheme.monoFont(size: 11, scale: layout.fontScale))
                    .tracking(1.4)
                    .foregroundStyle(palette.secondaryText)
                    .multilineTextAlignment(.center)
                    .editorialResponsiveText(lines: 2)
                    .padding(.horizontal, layout.horizontalPadding)

                Spacer()

                Text("ATELIER EDITION • iOS")
                    .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                    .tracking(2.0)
                    .foregroundStyle(palette.secondaryText.opacity(0.75))
                    .padding(.bottom, 24)
            }
        }
        .onAppear {
            withAnimation(.easeOut(duration: 0.35)) {
                appeared = true
            }
            Task { @MainActor in
                try? await Task.sleep(for: .milliseconds(450))
                onFinished()
            }
        }
    }
}
