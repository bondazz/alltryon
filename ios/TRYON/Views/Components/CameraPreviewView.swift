import SwiftUI
import AVFoundation

/// Native camera preview with guided silhouette framing lines and real-time `Vision` quality badge.
public struct CameraPreviewView: View {
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.adaptiveLayout) private var layout

    public let cameraService: CameraService
    public let poseReport: BodyPoseQualityReport
    public let l10n: LocalizationManager

    public init(
        cameraService: CameraService,
        poseReport: BodyPoseQualityReport,
        l10n: LocalizationManager
    ) {
        self.cameraService = cameraService
        self.poseReport = poseReport
        self.l10n = l10n
    }

    public var body: some View {
        let palette = TryOnTheme.palette(for: colorScheme)

        ZStack {
            // Camera viewport background
            LinearGradient(
                colors: [
                    Color(hex: 0x1A1A1E),
                    Color(hex: 0x28282E)
                ],
                startPoint: .top,
                endPoint: .bottom
            )

            // Architectural framing guide lines (shoulders, waist, vertical center)
            GeometryReader { geo in
                let w = geo.size.width
                let h = geo.size.height

                ZStack {
                    // Rule-of-thirds & center alignment hairlines
                    Path { path in
                        path.move(to: CGPoint(x: w * 0.5, y: h * 0.08))
                        path.addLine(to: CGPoint(x: w * 0.5, y: h * 0.92))

                        // Shoulder alignment line
                        path.move(to: CGPoint(x: w * 0.22, y: h * 0.28))
                        path.addLine(to: CGPoint(x: w * 0.78, y: h * 0.28))

                        // Waist alignment line
                        path.move(to: CGPoint(x: w * 0.28, y: h * 0.56))
                        path.addLine(to: CGPoint(x: w * 0.72, y: h * 0.56))
                    }
                    .stroke(
                        Color.white.opacity(0.28),
                        style: StrokeStyle(lineWidth: 1, dash: [5, 5])
                    )

                    // Corner framing brackets
                    RoundedRectangle(cornerRadius: 22, style: .continuous)
                        .strokeBorder(Color.white.opacity(0.35), lineWidth: 1.2)
                        .padding(18)

                    // Human posture guide icon
                    VStack(spacing: 8) {
                        Image(systemName: "figure.stand")
                            .font(.system(size: min(h * 0.34, 96), weight: .ultraLight))
                            .foregroundStyle(Color.white.opacity(0.45))

                        Text("VISION POSE • \(poseReport.detectedJointCount) JOINTS")
                            .font(TryOnTheme.monoFont(size: 10, scale: layout.fontScale))
                            .tracking(1.2)
                            .foregroundStyle(Color.white.opacity(0.78))
                    }
                }
            }

            // Top status bar inside viewfinder
            VStack {
                HStack(spacing: 8) {
                    Circle()
                        .fill(palette.success)
                        .frame(width: 8, height: 8)

                    Text(l10n.t(poseReport.status.labelKey))
                        .font(TryOnTheme.bodyFont(size: 12, scale: layout.fontScale, weight: .medium))
                        .foregroundStyle(Color.white)
                        .editorialResponsiveText(lines: 1)

                    Spacer(minLength: 4)

                    Button {
                        cameraService.toggleCameraPosition()
                    } label: {
                        Image(systemName: "arrow.triangle.2.circlepath.camera")
                            .font(.system(size: 14, weight: .medium))
                            .foregroundStyle(Color.white)
                            .padding(8)
                            .background(Circle().fill(Color.white.opacity(0.16)))
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 10)
                .background(
                    Capsule()
                        .fill(Color.black.opacity(0.45))
                )
                .padding(14)

                Spacer()
            }
        }
        .clipShape(RoundedRectangle(cornerRadius: TryOnTheme.cardRadius, style: .continuous))
    }
}
