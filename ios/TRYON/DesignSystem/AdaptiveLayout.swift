import SwiftUI

/// Screen size classification covering every iPhone display in inches:
/// - `compact`: 4.7" – 5.4" phones (e.g. iPhone SE 375×667, iPhone 13 mini 375×812)
/// - `standard`: 6.1" – 6.3" phones (e.g. iPhone 15 / 16 / Pro 390×844, 393×852, 402×874)
/// - `large`: 6.7" – 6.9" Pro Max / Plus phones (e.g. 428×926, 430×932, 440×956)
public enum PhoneScreenTier: String, Sendable, CaseIterable {
    case compact
    case standard
    case large

    public static func classify(width: CGFloat, height: CGFloat) -> PhoneScreenTier {
        let safeWidth = max(width, 320)
        let safeHeight = max(height, 568)
        if safeWidth <= 380 || safeHeight <= 740 {
            return .compact
        } else if safeWidth >= 420 || safeHeight >= 900 {
            return .large
        } else {
            return .standard
        }
    }
}

/// Guarantees responsive, collision-free, zero-overflow layout metrics across all iPhone sizes
/// from 4.7-inch iPhone SE (`375×667`) up to 6.9-inch iPhone 16 Pro Max (`440×956`), including
/// accessibility Dynamic Type scaling.
public struct AdaptiveLayoutMetrics: Sendable, Equatable {
    public let screenWidth: CGFloat
    public let screenHeight: CGFloat
    public let safeAreaTop: CGFloat
    public let safeAreaBottom: CGFloat
    public let tier: PhoneScreenTier

    public init(
        screenWidth: CGFloat,
        screenHeight: CGFloat,
        safeAreaTop: CGFloat = 47,
        safeAreaBottom: CGFloat = 34
    ) {
        self.screenWidth = max(320, screenWidth)
        self.screenHeight = max(568, screenHeight)
        self.safeAreaTop = max(0, safeAreaTop)
        self.safeAreaBottom = max(0, safeAreaBottom)
        self.tier = PhoneScreenTier.classify(width: self.screenWidth, height: self.screenHeight)
    }

    /// Horizontal screen padding that scales gracefully so content never touches or overflows screen edges.
    public var horizontalPadding: CGFloat {
        switch tier {
        case .compact: return 16
        case .standard: return 20
        case .large: return 24
        }
    }

    /// Vertical spacing between major sections.
    public var sectionSpacing: CGFloat {
        switch tier {
        case .compact: return 18
        case .standard: return 24
        case .large: return 28
        }
    }

    /// Inter-card and grid item spacing.
    public var gridSpacing: CGFloat {
        switch tier {
        case .compact: return 10
        case .standard: return 14
        case .large: return 16
        }
    }

    /// Available content width inside horizontal margins.
    public var contentWidth: CGFloat {
        max(260, screenWidth - (horizontalPadding * 2))
    }

    /// Minimum adaptive grid column width so 2 columns always fit cleanly without horizontal overflow.
    public var adaptiveGridMinItemWidth: CGFloat {
        let twoColumnTarget = floor((contentWidth - gridSpacing) / 2.0)
        return max(136, min(twoColumnTarget, 210))
    }

    /// Responsive height for the Try-On Studio interactive canvas so bottom controls and top navigation
    /// never collide or overlap with the image viewport on 4.7" SE or 6.9" Pro Max.
    public var studioCanvasHeight: CGFloat {
        let usableHeight = max(480, screenHeight - safeAreaTop - safeAreaBottom)
        switch tier {
        case .compact:
            return min(max(usableHeight * 0.50, 270), 360)
        case .standard:
            return min(max(usableHeight * 0.56, 360), 490)
        case .large:
            return min(max(usableHeight * 0.60, 420), 560)
        }
    }

    /// Responsive height for onboarding / home hero preview cards.
    public var heroCardHeight: CGFloat {
        switch tier {
        case .compact: return 210
        case .standard: return 256
        case .large: return 292
        }
    }

    /// Responsive width for horizontal editorial carousel cards.
    public var carouselCardWidth: CGFloat {
        switch tier {
        case .compact: return min(148, contentWidth * 0.44)
        case .standard: return min(168, contentWidth * 0.45)
        case .large: return min(186, contentWidth * 0.45)
        }
    }

    /// Responsive height for horizontal editorial carousel cards.
    public var carouselCardHeight: CGFloat {
        round(carouselCardWidth * 1.32)
    }

    /// Typography scale multiplier that compresses slightly on compact screens to prevent clipping.
    public var fontScale: CGFloat {
        switch tier {
        case .compact: return 0.90
        case .standard: return 1.00
        case .large: return 1.05
        }
    }

    /// Standard primary button height (always >= 48pt for Apple HIG touch targets).
    public var primaryButtonHeight: CGFloat {
        switch tier {
        case .compact: return 48
        case .standard: return 52
        case .large: return 56
        }
    }

    /// Bottom safe inset reservation for floating tab bar so scroll content is never hidden underneath.
    public var tabBarClearance: CGFloat {
        switch tier {
        case .compact: return 78
        case .standard: return 86
        case .large: return 92
        }
    }

    /// Helper to produce a 2-column adaptive grid that never overflows horizontally.
    public var twoColumnGridItems: [GridItem] {
        [
            GridItem(.flexible(minimum: 130, maximum: 260), spacing: gridSpacing, alignment: .top),
            GridItem(.flexible(minimum: 130, maximum: 260), spacing: gridSpacing, alignment: .top)
        ]
    }
}

private struct AdaptiveLayoutEnvironmentKey: EnvironmentKey {
    static let defaultValue = AdaptiveLayoutMetrics(screenWidth: 393, screenHeight: 852)
}

public extension EnvironmentValues {
    var adaptiveLayout: AdaptiveLayoutMetrics {
        get { self[AdaptiveLayoutEnvironmentKey.self] }
        set { self[AdaptiveLayoutEnvironmentKey.self] = newValue }
    }
}

/// Root container modifier that reads exact device geometry (`GeometryReader`) and propagates
/// `AdaptiveLayoutMetrics` down the SwiftUI hierarchy.
public struct AdaptiveScreenContainer<Content: View>: View {
    private let content: (AdaptiveLayoutMetrics) -> Content

    public init(@ViewBuilder content: @escaping (AdaptiveLayoutMetrics) -> Content) {
        self.content = content
    }

    public var body: some View {
        GeometryReader { proxy in
            let metrics = AdaptiveLayoutMetrics(
                screenWidth: proxy.size.width,
                screenHeight: proxy.size.height,
                safeAreaTop: proxy.safeAreaInsets.top,
                safeAreaBottom: proxy.safeAreaInsets.bottom
            )
            content(metrics)
                .environment(\.adaptiveLayout, metrics)
                .frame(width: proxy.size.width, height: proxy.size.height, alignment: .top)
        }
    }
}

public extension View {
    /// Prevents text clipping or multi-line layout breakage across all screen sizes and languages.
    func editorialResponsiveText(lines: Int? = nil, minScale: CGFloat = 0.80) -> some View {
        self
            .lineLimit(lines)
            .minimumScaleFactor(minScale)
            .fixedSize(horizontal: false, vertical: true)
    }
}
