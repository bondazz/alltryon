import SwiftUI

/// Renders realistic studio portrait silhouettes and fitted garment overlays with zero external asset dependencies,
/// plus the signature **Atelier Split-Curtain & Precision Loupe** interactive comparison canvas.
public struct EditorialGarmentThumbnail: View {
    @Environment(\.colorScheme) private var colorScheme
    public let garment: GarmentItem
    public let height: CGFloat

    public init(garment: GarmentItem, height: CGFloat = 160) {
        self.garment = garment
        self.height = height
    }

    public var body: some View {
        ZStack {
            LinearGradient(
                colors: [
                    Color(hex: garment.primaryHex, opacity: 0.94),
                    Color(hex: garment.secondaryHex, opacity: 0.88)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )

            // Subtle architectural weave grid
            GeometryReader { geo in
                Path { path in
                    let step: CGFloat = 18
                    var x: CGFloat = 0
                    while x < geo.size.width {
                        path.move(to: CGPoint(x: x, y: 0))
                        path.addLine(to: CGPoint(x: x, y: geo.size.height))
                        x += step
                    }
                }
                .stroke(Color.white.opacity(0.05), lineWidth: 0.5)
            }

            VStack(spacing: 10) {
                Image(systemName: garment.silhouetteSymbol)
                    .font(.system(size: min(height * 0.34, 52), weight: .light))
                    .foregroundStyle(Color(hex: garment.accentHex))
                    .shadow(color: .black.opacity(0.18), radius: 8, y: 4)

                Text(garment.sku)
                    .font(TryOnTheme.monoFont(size: 10))
                    .tracking(1.4)
                    .foregroundStyle(Color.white.opacity(0.76))
                    .padding(.horizontal, 8)
                    .padding(.vertical, 3)
                    .background(Capsule().fill(Color.black.opacity(0.24)))
            }
            .padding(12)
        }
        .frame(maxWidth: .infinity)
        .frame(height: height)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

/// Interactive Studio Comparison Canvas featuring:
/// 1. **Atelier Split-Curtain** horizontal divider comparing Original Portrait vs. Virtual Try-On Drape
/// 2. **Precision Fabric Loupe** (press-and-hold or toggle) magnifying the fabric weave and shoulder seam at `2.4×`
/// 3. **Pinch-to-Zoom** (`1.0×` to `4.0×`) with spring reset
public struct AtelierSplitCurtainCanvas: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    public let portrait: UserPortrait
    public let garment: GarmentItem
    @Binding public var splitPosition: CGFloat
    @Binding public var isLoupeActive: Bool
    public let l10n: LocalizationManager

    @State private var zoomScale: CGFloat = 1.0
    @State private var loupeLocation: CGPoint = CGPoint(x: 180, y: 170)
    @State private var isDraggingLoupe: Bool = false

    public init(
        portrait: UserPortrait,
        garment: GarmentItem,
        splitPosition: Binding<CGFloat>,
        isLoupeActive: Binding<Bool>,
        l10n: LocalizationManager
    ) {
        self.portrait = portrait
        self.garment = garment
        self._splitPosition = splitPosition
        self._isLoupeActive = isLoupeActive
        self.l10n = l10n
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        GeometryReader { geo in
            let width = max(geo.size.width, 240)
            let height = max(geo.size.height, 240)
            let clampedSplit = min(max(splitPosition, 0.08), 0.92)
            let splitX = width * clampedSplit

            ZStack(alignment: .topLeading) {
                // Layer 1: Original Portrait (Base Layer)
                portraitLayer(width: width, height: height, isFitted: false)

                // Layer 2: Virtual Try-On Fitted Layer (Revealed up to splitX from right or left)
                portraitLayer(width: width, height: height, isFitted: true)
                    .mask(
                        HStack(spacing: 0) {
                            Spacer(minLength: 0)
                                .frame(width: splitX)
                            Rectangle()
                                .frame(width: max(0, width - splitX))
                        }
                    )

                // Layer 3: Precision Fabric Loupe Overlay
                if isLoupeActive || isDraggingLoupe {
                    loupeOverlay(in: CGSize(width: width, height: height))
                }

                // Layer 4: Editorial Badges (Top Corners — never overlapping)
                HStack {
                    Text(l10n.t(.studioOriginalBadge))
                        .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                        .tracking(1.1)
                        .foregroundStyle(Color.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Capsule().fill(Color.black.opacity(0.48)))

                    Spacer(minLength: 8)

                    if zoomScale > 1.05 {
                        Button {
                            withAnimation(.spring(response: 0.35, dampingFraction: 0.8)) {
                                zoomScale = 1.0
                            }
                        } label: {
                            Text(l10n.t(.studioResetZoom))
                                .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                                .foregroundStyle(Color.white)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 5)
                                .background(Capsule().fill(palette.accent.opacity(0.88)))
                        }
                        .buttonStyle(.plain)
                    }

                    Text(l10n.t(.studioTryOnBadge))
                        .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                        .tracking(1.1)
                        .foregroundStyle(Color.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Capsule().fill(Color(hex: garment.primaryHex).opacity(0.88)))
                }
                .padding(14)

                // Layer 5: Tactile Split-Curtain Divider Handle
                ZStack {
                    Rectangle()
                        .fill(Color.white.opacity(0.92))
                        .frame(width: 1.5, height: height)
                        .shadow(color: .black.opacity(0.3), radius: 3)

                    Circle()
                        .fill(palette.elevatedSurface)
                        .frame(width: 38, height: 38)
                        .overlay(
                            Circle()
                                .strokeBorder(palette.hairlineBorder, lineWidth: 1)
                        )
                        .overlay(
                            Image(systemName: "arrow.left.and.right")
                                .font(.system(size: 13, weight: .semibold))
                                .foregroundStyle(palette.primaryText)
                        )
                        .shadow(color: .black.opacity(0.22), radius: 8, y: 3)
                }
                .position(x: splitX, y: height * 0.52)
                .gesture(
                    DragGesture(minimumDistance: 1)
                        .onChanged { value in
                            let normalized = value.location.x / width
                            splitPosition = min(max(normalized, 0.08), 0.92)
                        }
                )
            }
            .scaleEffect(zoomScale)
            .gesture(
                MagnificationGesture()
                    .onChanged { value in
                        zoomScale = min(max(value, 1.0), 4.0)
                    }
                    .onEnded { _ in
                        if zoomScale < 1.05 {
                            withAnimation(.spring(response: 0.35, dampingFraction: 0.8)) {
                                zoomScale = 1.0
                            }
                        }
                    }
            )
            .simultaneousGesture(
                LongPressGesture(minimumDuration: 0.35)
                    .sequenced(before: DragGesture(minimumDistance: 0))
                    .onChanged { value in
                        switch value {
                        case .second(true, let drag):
                            isDraggingLoupe = true
                            if let location = drag?.location {
                                loupeLocation = CGPoint(
                                    x: min(max(location.x, 60), width - 60),
                                    y: min(max(location.y, 60), height - 60)
                                )
                            }
                        default:
                            break
                        }
                    }
                    .onEnded { _ in
                        isDraggingLoupe = false
                    }
            )
            .clipShape(RoundedRectangle(cornerRadius: TryOnTheme.canvasRadius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: TryOnTheme.canvasRadius, style: .continuous)
                    .strokeBorder(palette.hairlineBorder, lineWidth: 1)
            )
        }
    }

    @ViewBuilder
    private func portraitLayer(width: CGFloat, height: CGFloat, isFitted: Bool) -> some View {
        ZStack {
            // Studio daylight backdrop
            LinearGradient(
                colors: [
                    Color(hex: portrait.primaryToneHex),
                    Color(hex: portrait.secondaryToneHex)
                ],
                startPoint: .top,
                endPoint: .bottom
            )

            // Architectural studio floor line
            VStack {
                Spacer()
                Rectangle()
                    .fill(Color.black.opacity(0.06))
                    .frame(height: height * 0.16)
            }

            // Human silhouette & fitted garment rendering
            VStack(spacing: 0) {
                Spacer(minLength: height * 0.10)

                // Head & Neck Silhouette
                Circle()
                    .fill(Color(hex: 0xD8C6B4))
                    .frame(width: min(width * 0.17, 58), height: min(width * 0.17, 58))
                    .overlay(
                        Circle().stroke(Color.black.opacity(0.08), lineWidth: 1)
                    )

                RoundedRectangle(cornerRadius: 6)
                    .fill(Color(hex: 0xCEBAA6))
                    .frame(width: 20, height: 14)

                // Torso / Garment Drape Silhouette
                ZStack {
                    RoundedRectangle(cornerRadius: 28, style: .continuous)
                        .fill(
                            isFitted
                                ? LinearGradient(
                                    colors: [
                                        Color(hex: garment.primaryHex),
                                        Color(hex: garment.secondaryHex)
                                    ],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                                : LinearGradient(
                                    colors: [
                                        Color(hex: 0xCFCBC4),
                                        Color(hex: 0xB8B3AB)
                                    ],
                                    startPoint: .top,
                                    endPoint: .bottom
                                )
                        )
                        .frame(
                            width: min(width * 0.50, 186),
                            height: min(height * 0.54, 240)
                        )
                        .shadow(color: .black.opacity(isFitted ? 0.22 : 0.10), radius: 14, y: 8)

                    if isFitted {
                        VStack(spacing: 8) {
                            Image(systemName: garment.silhouetteSymbol)
                                .font(.system(size: min(width * 0.14, 44), weight: .light))
                                .foregroundStyle(Color(hex: garment.accentHex))

                            Text(garment.brandName)
                                .font(TryOnTheme.monoFont(size: 9))
                                .tracking(1.2)
                                .foregroundStyle(Color.white.opacity(0.85))
                                .lineLimit(1)
                        }
                        .padding(.horizontal, 10)
                    }
                }

                Spacer(minLength: height * 0.08)
            }
        }
        .frame(width: width, height: height)
    }

    @ViewBuilder
    private func loupeOverlay(in size: CGSize) -> some View {
        let loupeDiameter: CGFloat = 112
        ZStack {
            Circle()
                .fill(
                    RadialGradient(
                        colors: [
                            Color(hex: garment.secondaryHex),
                            Color(hex: garment.primaryHex)
                        ],
                        center: .center,
                        startRadius: 8,
                        endRadius: 56
                    )
                )
                .frame(width: loupeDiameter, height: loupeDiameter)

            VStack(spacing: 4) {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(Color(hex: garment.accentHex))
                Text("2.4× WEAVE")
                    .font(TryOnTheme.monoFont(size: 9))
                    .foregroundStyle(.white)
                Text(garment.colorwayName)
                    .font(TryOnTheme.bodyFont(size: 9))
                    .foregroundStyle(.white.opacity(0.8))
                    .lineLimit(1)
            }
            .padding(8)
        }
        .overlay(
            Circle()
                .strokeBorder(Color.white, lineWidth: 2.5)
        )
        .shadow(color: .black.opacity(0.35), radius: 12, y: 6)
        .position(loupeLocation)
        .gesture(
            DragGesture()
                .onChanged { value in
                    loupeLocation = CGPoint(
                        x: min(max(value.location.x, 60), size.width - 60),
                        y: min(max(value.location.y, 60), size.height - 60)
                    )
                }
        )
    }
}
