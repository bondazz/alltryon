import SwiftUI

private struct EditorialOnboardingSlide: Identifiable {
    let id: Int
    let imageName: String
    let eyebrow: String
    let titleLine1: String
    let titleLine2Italic: String
    let subtitle: String
}

/// Screen 02: Full-Bleed Editorial Onboarding (First Install Only — right after Splash)
/// - Exact Home screen typography (Sans-Serif Bold + Serif Italic in crisp pure white)
/// - 3 bespoke burgundy editorial slides (`onboarding_step_1/2/3`)
/// - Burgundy Liquid Glass Skip pill, animated page indicators, and Next / Start CTA
public struct OnboardingView: View {
    public let onComplete: () -> Void

    @State private var currentPage: Int = 0

    private let slides: [EditorialOnboardingSlide] = [
        EditorialOnboardingSlide(
            id: 0,
            imageName: "onboarding_step_1",
            eyebrow: "YOUR DIGITAL FITTING ROOM",
            titleLine1: "Upload your",
            titleLine2Italic: "photo.",
            subtitle: "Öz şəklinizi yükləyin və ya canlı kamera ilə saniyələr ərzində çəkin."
        ),
        EditorialOnboardingSlide(
            id: 1,
            imageName: "onboarding_step_2",
            eyebrow: "CAPTURE ANY GARMENT",
            titleLine1: "Choose any",
            titleLine2Italic: "outfit.",
            subtitle: "Mağazadan, qalereyadan və ya brend kolleksiyalarından istənilən geyimi seçin."
        ),
        EditorialOnboardingSlide(
            id: 2,
            imageName: "onboarding_step_3",
            eyebrow: "AI ATELIER SYNTHESIS",
            titleLine1: "Looks better",
            titleLine2Italic: "on you.",
            subtitle: "Süni intellekt geyimi üzünüzü və duruşunuzu dəyişmədən üzərinizdə canlandırır."
        )
    ]

    public init(l10n: LocalizationManager? = nil, onComplete: @escaping () -> Void) {
        self.onComplete = onComplete
    }

    public var body: some View {
        ZStack {
            Color(red: 0x34 / 255, green: 0x03 / 255, blue: 0x10 / 255)
                .ignoresSafeArea()

            // Full-bleed swipeable slides
            TabView(selection: $currentPage) {
                ForEach(slides) { slide in
                    ZStack {
                        Image(slide.imageName)
                            .resizable()
                            .scaledToFill()
                            .ignoresSafeArea()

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
                        .ignoresSafeArea()
                    }
                    .tag(slide.id)
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .ignoresSafeArea()

            // Overlay UI: Top Logo + Skip Pill, Bottom Typography + Indicators + Liquid Glass CTA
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
                LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 6) {
                    Text("Keç")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                }
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 20)
        .padding(.top, 12)
    }

    private var bottomContent: some View {
        let activeSlide = slides[max(0, min(slides.count - 1, currentPage))]
        let isLastPage = currentPage == slides.count - 1

        return VStack(alignment: .leading, spacing: 14) {
            Text(activeSlide.eyebrow)
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(Color.white.opacity(0.86))
                .tracking(1.8)

            VStack(alignment: .leading, spacing: -5) {
                Text(activeSlide.titleLine1)
                    .font(.system(size: 36, weight: .bold))
                    .foregroundStyle(.white)
                    .tracking(-1.0)
                Text(activeSlide.titleLine2Italic)
                    .font(.system(size: 38, weight: .light, design: .serif))
                    .italic()
                    .foregroundStyle(.white)
            }

            Text(activeSlide.subtitle)
                .font(.system(size: 14.5))
                .foregroundStyle(Color.white.opacity(0.84))
                .lineSpacing(3)

            HStack {
                // Animated Liquid Glass Progress Pills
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

                // Burgundy Liquid Glass Next / Start Button
                Button {
                    if isLastPage {
                        onComplete()
                    } else {
                        withAnimation(.spring(response: 0.34, dampingFraction: 0.78)) {
                            currentPage += 1
                        }
                    }
                } label: {
                    LiquidGlassSurface(cornerRadius: 28, darkTinted: isLastPage, shadowRadius: 10) {
                        HStack(spacing: 8) {
                            Text(isLastPage ? "Başla" : "Növbəti")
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
        .padding(.bottom, 26)
    }
}
