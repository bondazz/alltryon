import SwiftUI

// MARK: - iPhone 18 Pro Launch Burgundy Liquid Glass Palette (Synced with Android)

public enum LiquidGlassPalette {
    public static let burgundyDeep = Color(red: 0x28 / 255, green: 0x05 / 255, blue: 0x0E / 255)
    public static let burgundyPrimary = Color(red: 0x4D / 255, green: 0x0D / 255, blue: 0x1E / 255)
    public static let burgundyGarnet = Color(red: 0x6F / 255, green: 0x1B / 255, blue: 0x31 / 255)
    public static let burgundyRoseMist = Color(red: 0x8C / 255, green: 0x2F / 255, blue: 0x47 / 255)
    public static let burgundyRimBright = Color(red: 0xE4 / 255, green: 0x95 / 255, blue: 0xAA / 255)
    public static let burgundyRimMid = Color(red: 0xB3 / 255, green: 0x44 / 255, blue: 0x62 / 255)
    public static let burgundyRimDeep = Color(red: 0x6B / 255, green: 0x18 / 255, blue: 0x2E / 255)
    public static let burgundySheen = Color(red: 0xD6 / 255, green: 0x6A / 255, blue: 0x86 / 255)
    public static let rosePearlText = Color(red: 0xFC / 255, green: 0xEF / 255, blue: 0xF3 / 255)
    public static let roseMutedText = Color(red: 0xD9 / 255, green: 0xB2 / 255, blue: 0xBD / 255)
    public static let obsidianInk = Color(red: 0x16 / 255, green: 0x1C / 255, blue: 0x1E / 255)
    public static let mutedSlateInk = Color(red: 0x5A / 255, green: 0x65 / 255, blue: 0x6B / 255)
}

// MARK: - Unified Top-Right Burgundy -> White Ambient Backdrop

public struct LiquidGlassAmbientBackdrop: View {
    public init() {}

    public var body: some View {
        ZStack {
            Color.white

            LinearGradient(
                stops: [
                    .init(color: Color(red: 0x4A / 255, green: 0x0A / 255, blue: 0x1B / 255), location: 0.00),
                    .init(color: Color(red: 0x6E / 255, green: 0x16 / 255, blue: 0x2E / 255), location: 0.26),
                    .init(color: Color(red: 0x9E / 255, green: 0x36 / 255, blue: 0x51 / 255), location: 0.50),
                    .init(color: Color(red: 0xE5 / 255, green: 0xBE / 255, blue: 0xC8 / 255), location: 0.74),
                    .init(color: Color(red: 0xFA / 255, green: 0xF1 / 255, blue: 0xF4 / 255), location: 0.90),
                    .init(color: Color.white, location: 1.00)
                ],
                startPoint: UnitPoint(x: 0.90, y: 0.0),
                endPoint: UnitPoint(x: 0.25, y: 0.96)
            )

            RadialGradient(
                colors: [
                    Color(red: 0x3A / 255, green: 0x06 / 255, blue: 0x14 / 255).opacity(0.55),
                    Color(red: 0x5D / 255, green: 0x11 / 255, blue: 0x26 / 255).opacity(0.22),
                    Color.clear
                ],
                center: UnitPoint(x: 0.95, y: 0.04),
                startRadius: 10,
                endRadius: 340
            )
        }
        .drawingGroup()
        .ignoresSafeArea()
    }
}

// MARK: - Photorealistic Burgundy Liquid Glass Surface

public struct LiquidGlassSurface<Content: View>: View {
    public var cornerRadius: CGFloat
    public var darkTinted: Bool
    public var shadowRadius: CGFloat
    @ViewBuilder public var content: () -> Content

    public init(
        cornerRadius: CGFloat = 24,
        darkTinted: Bool = false,
        shadowRadius: CGFloat = 10,
        @ViewBuilder content: @escaping () -> Content
    ) {
        self.cornerRadius = cornerRadius
        self.darkTinted = darkTinted
        self.shadowRadius = shadowRadius
        self.content = content
    }

    public var body: some View {
        let shape = RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        content()
            .background {
                ZStack {
                    shape.fill(.ultraThinMaterial)
                    shape.fill(
                        LinearGradient(
                            colors: darkTinted
                                ? [
                                    Color(red: 0x42 / 255, green: 0x0A / 255, blue: 0x19 / 255).opacity(0.86),
                                    Color(red: 0x2A / 255, green: 0x05 / 255, blue: 0x0F / 255).opacity(0.92),
                                    Color(red: 0x1F / 255, green: 0x03 / 255, blue: 0x0B / 255).opacity(0.94)
                                ]
                                : [
                                    Color(red: 0x6B / 255, green: 0x19 / 255, blue: 0x2E / 255).opacity(0.62),
                                    Color(red: 0x49 / 255, green: 0x0D / 255, blue: 0x1D / 255).opacity(0.52),
                                    Color(red: 0x5D / 255, green: 0x15 / 255, blue: 0x28 / 255).opacity(0.64)
                                ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    // Top specular crystal meniscus highlight
                    shape.fill(
                        LinearGradient(
                            stops: [
                                .init(color: LiquidGlassPalette.burgundySheen.opacity(0.28), location: 0.0),
                                .init(color: .clear, location: 0.30)
                            ],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
                }
            }
            .clipShape(shape)
            .overlay {
                shape
                    .strokeBorder(
                        LinearGradient(
                            colors: [
                                LiquidGlassPalette.burgundyRimBright.opacity(0.82),
                                LiquidGlassPalette.burgundyRimMid.opacity(0.56),
                                LiquidGlassPalette.burgundyRimDeep.opacity(0.45),
                                LiquidGlassPalette.burgundyRimBright.opacity(0.66)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ),
                        lineWidth: 1
                    )
            }
            .shadow(
                color: shadowRadius > 0 ? Color(red: 0x1A / 255, green: 0x02 / 255, blue: 0x08 / 255).opacity(0.32) : .clear,
                radius: shadowRadius,
                y: shadowRadius > 0 ? 5 : 0
            )
    }
}

// MARK: - Frosted Light Liquid Glass Card (for high-contrast forms, settings, lists)

public struct AtelierLiquidGlassCard<Content: View>: View {
    public var cornerRadius: CGFloat
    @ViewBuilder public var content: () -> Content

    public init(cornerRadius: CGFloat = 22, @ViewBuilder content: @escaping () -> Content) {
        self.cornerRadius = cornerRadius
        self.content = content
    }

    public var body: some View {
        let shape = RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        content()
            .background {
                ZStack {
                    shape.fill(.ultraThinMaterial)
                    shape.fill(
                        LinearGradient(
                            colors: [
                                Color(red: 1.0, green: 0.98, blue: 0.99).opacity(0.76),
                                Color(red: 0.96, green: 0.89, blue: 0.91).opacity(0.60),
                                Color(red: 1.0, green: 0.97, blue: 0.98).opacity(0.72)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    shape.fill(
                        LinearGradient(
                            stops: [
                                .init(color: Color.white.opacity(0.50), location: 0.0),
                                .init(color: .clear, location: 0.28)
                            ],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
                }
            }
            .clipShape(shape)
            .overlay {
                shape.strokeBorder(
                    LinearGradient(
                        colors: [
                            Color.white.opacity(0.92),
                            LiquidGlassPalette.burgundyRimBright.opacity(0.60),
                            LiquidGlassPalette.burgundyRimMid.opacity(0.38),
                            Color.white.opacity(0.80)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    ),
                    lineWidth: 1
                )
            }
            .shadow(color: Color(red: 0x3A / 255, green: 0x07 / 255, blue: 0x15 / 255).opacity(0.18), radius: 10, y: 5)
    }
}

// MARK: - Primary & Secondary Burgundy Liquid Glass Buttons

public struct AtelierPrimaryButton: View {
    public let title: String
    public var systemIcon: String? = nil
    public var isEnabled: Bool = true
    public let action: () -> Void

    public init(_ title: String, systemIcon: String? = nil, isEnabled: Bool = true, action: @escaping () -> Void) {
        self.title = title
        self.systemIcon = systemIcon
        self.isEnabled = isEnabled
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                if let systemIcon {
                    Image(systemName: systemIcon)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                }
                Text(title)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundStyle(.white)
                    .lineLimit(1)
            }
            .frame(maxWidth: .infinity)
            .frame(height: 54)
            .background {
                Capsule()
                    .fill(
                        LinearGradient(
                            colors: isEnabled
                                ? [
                                    Color(red: 0x7B / 255, green: 0x19 / 255, blue: 0x34 / 255),
                                    Color(red: 0x4D / 255, green: 0x0A / 255, blue: 0x1C / 255),
                                    Color(red: 0x2F / 255, green: 0x04 / 255, blue: 0x10 / 255)
                                ]
                                : [Color.gray.opacity(0.45), Color.gray.opacity(0.35)],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
            }
            .overlay {
                Capsule()
                    .strokeBorder(
                        LinearGradient(
                            colors: [
                                Color(red: 1.0, green: 0.84, blue: 0.89).opacity(0.85),
                                LiquidGlassPalette.burgundyRimMid.opacity(0.55),
                                Color(red: 1.0, green: 0.77, blue: 0.84).opacity(0.55)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ),
                        lineWidth: 1
                    )
            }
            .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.42), radius: 12, y: 6)
        }
        .disabled(!isEnabled)
        .buttonStyle(.plain)
    }
}

public struct AtelierSecondaryButton: View {
    public let title: String
    public var systemIcon: String? = nil
    public let action: () -> Void

    public init(_ title: String, systemIcon: String? = nil, action: @escaping () -> Void) {
        self.title = title
        self.systemIcon = systemIcon
        self.action = action
    }

    public var body: some View {
        Button(action: action) {
            LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 6) {
                HStack(spacing: 6) {
                    if let systemIcon {
                        Image(systemName: systemIcon)
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                    }
                    Text(title)
                        .font(.system(size: 13.5, weight: .semibold))
                        .foregroundStyle(.white)
                        .lineLimit(1)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 46)
                .padding(.horizontal, 12)
            }
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Sculpted Ticket-Notch Liquid Glass Try-On Bar (ONLY "Start" is clickable!)

public struct LiquidGlassTryOnBar: View {
    @Environment(LocalizationManager.self) private var l10n
    public let onStartClick: () -> Void

    public init(onStartClick: @escaping () -> Void) {
        self.onStartClick = onStartClick
    }

    public var body: some View {
        LiquidGlassSurface(cornerRadius: 34, darkTinted: false, shadowRadius: 14) {
            HStack(spacing: 0) {
                // Left sculptural camera medallion (non-clickable decorative anchor)
                ZStack {
                    Circle()
                        .fill(
                            LinearGradient(
                                colors: [
                                    Color(red: 0x5B / 255, green: 0x0F / 255, blue: 0x24 / 255),
                                    Color(red: 0x35 / 255, green: 0x06 / 255, blue: 0x13 / 255)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        )
                        .overlay(
                            Circle().strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.65), lineWidth: 1)
                        )
                        .frame(width: 48, height: 48)
                    Image(systemName: "camera")
                        .font(.system(size: 19, weight: .medium))
                        .foregroundStyle(.white)
                }
                .padding(.leading, 8)

                // Perforated vertical divider dots
                VStack(spacing: 4) {
                    ForEach(0..<5, id: \.self) { _ in
                        Circle()
                            .fill(Color.white.opacity(0.55))
                            .frame(width: 2.5, height: 2.5)
                    }
                }
                .padding(.horizontal, 12)

                // Label
                Text(l10n.t(.tabStudio))
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundStyle(.white)
                    .tracking(-0.3)

                Spacer()

                // ONLY clickable pill: "Start ↗"
                Button(action: onStartClick) {
                    HStack(spacing: 6) {
                        Text(l10n.t(.homeStartCTA))
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                        Image(systemName: "arrow.up.right")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                    }
                    .padding(.horizontal, 20)
                    .frame(height: 44)
                    .background {
                        Capsule()
                            .fill(
                                LinearGradient(
                                    colors: [
                                        Color(red: 0x62 / 255, green: 0x0F / 255, blue: 0x25 / 255),
                                        Color(red: 0x38 / 255, green: 0x05 / 255, blue: 0x12 / 255)
                                    ],
                                    startPoint: .top,
                                    endPoint: .bottom
                                )
                            )
                    }
                    .overlay {
                        Capsule()
                            .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.75), lineWidth: 1)
                    }
                    .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.45), radius: 8, y: 3)
                }
                .buttonStyle(.plain)
                .padding(.trailing, 8)
            }
            .frame(height: 64)
        }
    }
}

// MARK: - Dynamic App Brand Logo (loads remote logoUrl if configured, falls back to local asset)

public struct AppBrandLogoView: View {
    public let logoUrl: String?
    public let height: CGFloat

    public init(logoUrl: String?, height: CGFloat = 36) {
        self.logoUrl = logoUrl
        self.height = height
    }

    public var body: some View {
        if let urlStr = logoUrl, !urlStr.isEmpty, let url = URL(string: urlStr) {
            AsyncImage(url: url) { phase in
                switch phase {
                case .success(let image):
                    image
                        .resizable()
                        .scaledToFit()
                        .frame(height: height)
                default:
                    Image("alltryon_logo_white")
                        .resizable()
                        .scaledToFit()
                        .frame(height: height)
                }
            }
        } else {
            Image("alltryon_logo_white")
                .resizable()
                .scaledToFit()
                .frame(height: height)
        }
    }
}
