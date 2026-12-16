import SwiftUI
import AVKit
#if canImport(UIKit)
import UIKit
#endif

/// Screen 01: Silent 120fps Cold-Start Splash Screen (`Alltryon-Atelier-120fps.mp4`, 4.90s).
/// Plays ONCE per fresh process launch; never replays when returning from background.
public struct LaunchView: View {
    public let onSplashFinished: () -> Void

    @State private var hasFinished = false
    @State private var player: AVPlayer? = nil

    public init(onSplashFinished: @escaping () -> Void) {
        self.onSplashFinished = onSplashFinished
    }

    public var body: some View {
        ZStack {
            // Instant 0ms visual anchor matching exact first frame of Alltryon-Atelier-120fps.mp4
            Image("splash_frame_first")
                .resizable()
                .scaledToFill()
                .ignoresSafeArea()

            if let player {
                SilentSplashPlayerRepresentable(player: player)
                    .ignoresSafeArea()
            }
        }
        .onAppear {
            startSilentSplash()
        }
        .onDisappear {
            player?.pause()
            player = nil
        }
    }

    private func startSilentSplash() {
        if let url = Bundle.main.url(forResource: "splash_video", withExtension: "mp4") {
            let item = AVPlayerItem(url: url)
            let avPlayer = AVPlayer(playerItem: item)
            avPlayer.isMuted = true
            avPlayer.volume = 0.0
            avPlayer.actionAtItemEnd = .pause
            self.player = avPlayer

            NotificationCenter.default.addObserver(
                forName: .AVPlayerItemDidPlayToEndTime,
                object: item,
                queue: .main
            ) { _ in
                Task { @MainActor in
                    finishOnce()
                }
            }
            avPlayer.play()
        }

        // Safety timeout: 3.25s (Alltryon-Atelier-3s-120fps.mp4 is 3.00s)
        Task { @MainActor in
            try? await Task.sleep(nanoseconds: 3_250_000_000)
            finishOnce()
        }
    }

    @MainActor
    private func finishOnce() {
        guard !hasFinished else { return }
        hasFinished = true
        player?.pause()
        onSplashFinished()
    }
}

#if canImport(UIKit)
private struct SilentSplashPlayerRepresentable: UIViewRepresentable {
    let player: AVPlayer

    func makeUIView(context: Context) -> PlayerContainerView {
        let view = PlayerContainerView()
        view.playerLayer.player = player
        view.playerLayer.videoGravity = .resizeAspectFill
        return view
    }

    func updateUIView(_ uiView: PlayerContainerView, context: Context) {
        uiView.playerLayer.player = player
    }

    final class PlayerContainerView: UIView {
        override static var layerClass: AnyClass { AVPlayerLayer.self }
        var playerLayer: AVPlayerLayer { layer as! AVPlayerLayer }
    }
}
#else
private struct SilentSplashPlayerRepresentable: View {
    let player: AVPlayer
    var body: some View { VideoPlayer(player: player) }
}
#endif
