import SwiftUI

/// TRYON "Quiet Luxury × Apple-Level Precision × Contemporary Fashion Editorial" design system.
/// Color palette is strictly calibrated so garment photography remains true-to-life without neon color casts.
public enum TryOnTheme {

    // MARK: - Light & Dark Palette Tokens

    public struct Palette: Sendable {
        public let primaryCanvas: Color
        public let secondaryCanvas: Color
        public let elevatedSurface: Color
        public let primaryText: Color
        public let secondaryText: Color
        public let hairlineBorder: Color
        public let primaryCTA: Color
        public let primaryCTAText: Color
        public let accent: Color
        public let success: Color
        public let warning: Color
        public let danger: Color

        public static let light = Palette(
            primaryCanvas: Color(hex: 0xF8F8F6),    // Warm Alabaster / Studio Daylight
            secondaryCanvas: Color(hex: 0xF1F1EE),  // Soft Stone
            elevatedSurface: Color(hex: 0xFFFFFF),  // Pure White Card Surface
            primaryText: Color(hex: 0x19191B),      // Deep Obsidian Ink
            secondaryText: Color(hex: 0x77777C),    // Muted Warm Slate
            hairlineBorder: Color(hex: 0xE6E6E3),   // Subtle Warm Gray
            primaryCTA: Color(hex: 0x202024),       // Charcoal Black
            primaryCTAText: Color(hex: 0xF8F8F6),   // Alabaster Text on CTA
            accent: Color(hex: 0x82768E),           // Muted Iris / Editorial Plum
            success: Color(hex: 0x2E6F4E),          // Deep Sage
            warning: Color(hex: 0xB87D2B),          // Warm Ochre
            danger: Color(hex: 0xB93838)            // Editorial Crimson
        )

        public static let dark = Palette(
            primaryCanvas: Color(hex: 0x0D0D0F),    // Deep Carbon
            secondaryCanvas: Color(hex: 0x161619),  // Graphite Studio
            elevatedSurface: Color(hex: 0x1E1E22),  // Elevated Obsidian
            primaryText: Color(hex: 0xF4F4F1),      // Soft Chalk
            secondaryText: Color(hex: 0x96969C),    // Muted Pewter
            hairlineBorder: Color(hex: 0x2A2A2F),   // Hairline Slate
            primaryCTA: Color(hex: 0xF4F4F1),       // High-Contrast Ivory
            primaryCTAText: Color(hex: 0x111113),   // Deep Ink Text on Ivory CTA
            accent: Color(hex: 0xA99BB8),           // Soft Lavender-Slate
            success: Color(hex: 0x52A87C),          // Luminous Sage
            warning: Color(hex: 0xDFA04E),          // Warm Amber
            danger: Color(hex: 0xE06262)            // Soft Coral Red
        )
    }

    public static func palette(for scheme: ColorScheme) -> Palette {
        scheme == .dark ? .dark : .light
    }

    // MARK: - Editorial Typography

    /// Editorial serif display font (`New York` / `.serif`) for fashion headers.
    public static func displayFont(size: CGFloat, scale: CGFloat = 1.0, weight: Font.Weight = .regular) -> Font {
        .system(size: round(size * scale), weight: weight, design: .serif)
    }

    /// Clean geometric body font (`SF Pro` / `.default`) for functional UI controls and labels.
    public static func bodyFont(size: CGFloat, scale: CGFloat = 1.0, weight: Font.Weight = .regular) -> Font {
        .system(size: round(size * scale), weight: weight, design: .default)
    }

    /// Technical monospaced font (`SF Mono` / `.monospaced`) for garment SKUs, aspect ratios, and timers.
    public static func monoFont(size: CGFloat, scale: CGFloat = 1.0, weight: Font.Weight = .medium) -> Font {
        .system(size: round(size * scale), weight: weight, design: .monospaced)
    }

    // MARK: - Corner Radii

    public static let cardRadius: CGFloat = 20
    public static let canvasRadius: CGFloat = 26
    public static let pillRadius: CGFloat = 999
}

public extension Color {
    init(hex: UInt32, opacity: Double = 1.0) {
        let red = Double((hex >> 16) & 0xFF) / 255.0
        let green = Double((hex >> 8) & 0xFF) / 255.0
        let blue = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: red, green: green, blue: blue, opacity: opacity)
    }
}

// MARK: - Reusable Editorial Surface Modifiers

public struct EditorialCardModifier: ViewModifier {
    @Environment(\.colorScheme) private var colorScheme
    let cornerRadius: CGFloat
    let padding: CGFloat

    public init(cornerRadius: CGFloat = TryOnTheme.cardRadius, padding: CGFloat = 16) {
        self.cornerRadius = cornerRadius
        self.padding = padding
    }

    public func body(content: Content) -> some View {
        let palette = TryOnTheme.palette(for: colorScheme)
        content
            .padding(padding)
            .background(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .fill(palette.elevatedSurface)
            )
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .strokeBorder(palette.hairlineBorder, lineWidth: 1)
            )
    }
}

public extension View {
    func editorialCard(cornerRadius: CGFloat = TryOnTheme.cardRadius, padding: CGFloat = 16) -> some View {
        modifier(EditorialCardModifier(cornerRadius: cornerRadius, padding: padding))
    }
}
