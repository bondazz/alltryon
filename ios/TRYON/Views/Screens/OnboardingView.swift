import SwiftUI

private struct EditorialOnboardingSlide: Identifiable {
    let id: Int
    let imageName: String
    let eyebrowKey: L10nKey
    let titleLine1Key: L10nKey
    let titleLine2ItalicKey: L10nKey
    let subtitleKey: L10nKey
}

/// Screen 02: Full-Bleed Edge-to-Edge Editorial Onboarding — Fully localized across AZ/EN/TR/RU
public struct OnboardingView: View {
    @Environment(LocalizationManager.self) private var l10n
    public let onComplete: () -> Void

    @State private var currentPage: Int = 0

    private let slides: [EditorialOnboardingSlide] = [
        EditorialOnboardingSlide(
            id: 0,
            imageName: "onboarding_step_1",
            eyebrowKey: .homeEyebrow,
            titleLine1Key: .onboardingSlide1Line1,
            titleLine2ItalicKey: .onboardingSlide1Line2,
            subtitleKey: .onboardingStep1Body
        ),
        EditorialOnboardingSlide(
            id: 1,
            imageName: "onboarding_step_2",
            eyebrowKey: .onboardingSlide2Eyebrow,
            titleLine1Key: .onboardingSlide2Line1,
            titleLine2ItalicKey: .onboardingSlide2Line2,
            subtitleKey: .onboardingStep2Body
        ),
        EditorialOnboardingSlide(
            id: 2,
            imageName: "onboarding_step_3",
            eyebrowKey: .onboardingSlide3Eyebrow,
            titleLine1Key: .homeHeroLine1,
            titleLine2ItalicKey: .homeHeroLine2,
            subtitleKey: .onboardingStep3Body
        )
    ]

    public init(l10n: LocalizationManager? = nil, onComplete: @escaping () -> Void) {
        self.onComplete = onComplete
    }

    public var body: some View {
        ZStack {
            Color(red: 0x34 / 255, green: 0x03 / 255, blue: 0x10 / 255)
                .ignoresSafeArea()

            GeometryReader { geo in
                TabView(selection: $currentPage) {
                    ForEach(slides) { slide in
                        ZStack {
                            Image(slide.imageName)
                                .resizable()
                                .scaledToFill()
                                .frame(width: geo.size.width, height: geo.size.height)
                                .clipped()

                            LinearGradient(
                                stops: [
                                    .init(color: Color(red: 0x28 / 255, green: 0x05 / 255, blue: 0x0E / 255).opacity(0.42), location: 0.00),
                                    .init(color: .clear, location: 0.16),
                                    .init(color: .clear, location: 0.56),
                                    .init(color: Color(red: 0x3E / 255, green: 0x04 / 255, blue: 0x14 / 255).opacity(0.88), location: 0.74),
                                    .init(color: Color(red: 0x2B / 255, green: 0x03 / 255, blue: 0x0E / 255).opacity(0.98), location: 1.00)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        }
                        .frame(width: geo.size.width, height: geo.size.height)
                        .tag(slide.id)
                    }
                }
                .tabViewStyle(.page(indexDisplayMode: .never))
            }
            .ignoresSafeArea()

            VStack {
                topBar
                Spacer()
                bottomContent
            }
        }
    }

    private var topBar: some View {
        HStack {
            Image("alltryon_logo_white")
                .resizable()
                .scaledToFit()
                .frame(height: 32)

            Spacer()

            Button(action: onComplete) {
                LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 0) {
                    Text(l10n.t(.onboardingSkip))
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                }
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 20)
        .padding(.top, 8)
    }

    private var bottomContent: some View {
        let activeSlide = slides[max(0, min(slides.count - 1, currentPage))]
        let isLastPage = currentPage == slides.count - 1

        return VStack(alignment: .leading, spacing: 14) {
            Text(l10n.t(activeSlide.eyebrowKey))
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(Color.white.opacity(0.86))
                .tracking(1.8)

            VStack(alignment: .leading, spacing: -5) {
                Text(l10n.t(activeSlide.titleLine1Key))
                    .font(.system(size: 36, weight: .bold))
                    .foregroundStyle(.white)
                    .tracking(-1.0)
                Text(l10n.t(activeSlide.titleLine2ItalicKey))
                    .font(.system(size: 38, weight: .light, design: .serif))
                    .italic()
                    .foregroundStyle(.white)
            }

            Text(l10n.t(activeSlide.subtitleKey))
                .font(.system(size: 14.5))
                .foregroundStyle(Color.white.opacity(0.84))
                .lineSpacing(3)

            HStack {
                HStack(spacing: 8) {
                    ForEach(0..<slides.count, id: \.self) { idx in
                        let selected = idx == currentPage
                        Capsule()
                            .fill(selected ? Color(red: 1.0, green: 0.84, blue: 0.89) : Color.white.opacity(0.34))
                            .frame(width: selected ? 28 : 8, height: 8)
                            .overlay {
                                if selected {
                                    Capsule().strokeBorder(Color.white.opacity(0.85), lineWidth: 0.8)
                                }
                            }
                            .animation(.spring(response: 0.30, dampingFraction: 0.72), value: currentPage)
                            .onTapGesture {
                                withAnimation(.spring(response: 0.34, dampingFraction: 0.78)) {
                                    currentPage = idx
                                }
                            }
                    }
                }

                Spacer()

                Button {
                    if isLastPage {
                        onComplete()
                    } else {
                        withAnimation(.spring(response: 0.34, dampingFraction: 0.78)) {
                            currentPage += 1
                        }
                    }
                } label: {
                    LiquidGlassSurface(cornerRadius: 28, darkTinted: isLastPage, shadowRadius: 0) {
                        HStack(spacing: 8) {
                            Text(isLastPage ? l10n.t(.homeStartCTA) : l10n.t(.onboardingContinue))
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(.white)
                            Image(systemName: isLastPage ? "sparkles" : "arrow.right")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                        }
                        .padding(.horizontal, 24)
                        .padding(.vertical, 14)
                    }
                }
                .buttonStyle(.plain)
            }
            .padding(.top, 4)
        }
        .padding(.horizontal, 24)
        .padding(.bottom, 18)
    }
}
