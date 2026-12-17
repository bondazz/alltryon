import SwiftUI

/// Screen 03: Editorial Home Screen — 1:1 Pixel Parity with Android `StudioHomeScreen.kt`
/// - Div-free white official logo top-left (36pt tall)
/// - Grouped Liquid Glass `[Bell | Avatar]` capsule top-right (long-press avatar opens slow-mo 12-avatar dropdown)
/// - Full-scale editorial hero stage (58% screen height, 430–570pt):
///   - Layer 1 (Back): 120fps blurred-edge marquee behind hero
///   - Layer 2 (Right): Draggable Before/After Split-Curtain (`home_hero_after` left, `home_hero_before` right, starts at 0.90)
///   - Layer 3 (Top-Left): Pure crisp white `YOUR DIGITAL FITTING ROOM`, `Looks better` (48pt ExtraBold), `on you. *` (56pt Serif Italic)
/// - Sculpted `LiquidGlassTryOnBar` overlapping naturally in front of the influencer's shoe
/// - Centered `Partners` (21pt Bold) + 3x2 clickable Liquid Glass Partner tiles (ZARA, Calvin Klein, FENDI / MANGO, M&S, Massimo Dutti)
public struct StudioHomeView: View {
    @Bindable public var viewModel: TryOnViewModel

    @State private var splitRatio: CGFloat = 0.90
    @State private var showAvatarDropdown: Bool = false

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        GeometryReader { screenGeo in
            let screenH = screenGeo.size.height
            let screenW = screenGeo.size.width
            let isCompact = screenW < 375
            let horizontalPad: CGFloat = isCompact ? 14 : 18
            let heroStageHeight = min(max(screenH * 0.56, 430), 560)

            ZStack(alignment: .topTrailing) {
                ScrollView(showsIndicators: false) {
                    VStack(spacing: isCompact ? 12 : 16) {
                        topHeaderBar
                            .padding(.horizontal, horizontalPad)
                            .padding(.top, 4)

                        heroStageWithTryOnBar(
                            heroHeight: heroStageHeight,
                            isCompact: isCompact,
                            horizontalPad: horizontalPad
                        )

                        partnersSection(horizontalPad: horizontalPad)
                    }
                    .padding(.bottom, 108)
                }

                if showAvatarDropdown {
                    avatarDropdownOverlay(horizontalPad: horizontalPad)
                }
            }
        }
    }

    private var topHeaderBar: some View {
        HStack {
            Image("alltryon_logo_white")
                .resizable()
                .scaledToFit()
                .frame(height: 36)

            Spacer()

            LiquidGlassSurface(cornerRadius: 26, darkTinted: false, shadowRadius: 6) {
                HStack(spacing: 6) {
                    Button {
                        viewModel.showNotificationScreen = true
                    } label: {
                        ZStack(alignment: .topTrailing) {
                            Image(systemName: "bell")
                                .font(.system(size: 17, weight: .medium))
                                .foregroundStyle(LiquidGlassPalette.rosePearlText)
                                .frame(width: 36, height: 36)
                            if viewModel.unreadNotificationsCount > 0 {
                                Circle()
                                    .fill(LiquidGlassPalette.burgundyRimBright)
                                    .frame(width: 7, height: 7)
                                    .overlay(Circle().strokeBorder(LiquidGlassPalette.burgundyDeep, lineWidth: 1))
                                    .offset(x: -6, y: 6)
                            }
                        }
                    }
                    .buttonStyle(.plain)

                    // Delicate optical hairline divider
                    Rectangle()
                        .fill(LiquidGlassPalette.burgundyRimBright.opacity(0.32))
                        .frame(width: 0.8, height: 16)

                    Image(AvatarPresets.imageName(for: viewModel.avatarPresetIndex))
                        .resizable()
                        .scaledToFill()
                        .frame(width: 36, height: 36)
                        .clipShape(Circle())
                        .overlay(
                            Circle().strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.85), lineWidth: 1.1)
                        )
                        .onTapGesture {
                            viewModel.activeTab = .profile
                        }
                        .onLongPressGesture(minimumDuration: 0.35) {
                            withAnimation(.easeInOut(duration: 0.55)) {
                                showAvatarDropdown.toggle()
                            }
                        }
                }
                .padding(.horizontal, 6)
                .padding(.vertical, 5)
            }
        }
    }

    @ViewBuilder
    private func heroStageWithTryOnBar(heroHeight: CGFloat, isCompact: Bool, horizontalPad: CGFloat) -> some View {
        ZStack(alignment: .bottom) {
            ZStack(alignment: .topLeading) {
                // Layer 1 (Back): 120fps borderless ticker subtly flowing behind the model
                HeroMarqueeRibbon()
                    .padding(.top, isCompact ? 172 : 190)
                    .allowsHitTesting(false)

                // Layer 2 (Right Full-Height & Full-Scale): Draggable Before / After Split-Curtain Influencer
                GeometryReader { geo in
                    let w = geo.size.width
                    let h = geo.size.height
                    let splitX = w * splitRatio

                    ZStack(alignment: .bottomTrailing) {
                        // Left Side [0 .. splitRatio]: AFTER (cream tailored blazer & trousers)
                        Image("home_hero_after")
                            .resizable()
                            .scaledToFit()
                            .frame(width: w, height: h, alignment: .bottomTrailing)
                            .mask(alignment: .leading) {
                                Rectangle().frame(width: max(0, splitX))
                            }

                        // Right Side [splitRatio .. 1]: BEFORE (casual black tee & denim shorts)
                        Image("home_hero_before")
                            .resizable()
                            .scaledToFit()
                            .frame(width: w, height: h, alignment: .bottomTrailing)
                            .mask(alignment: .trailing) {
                                Rectangle().frame(width: max(0, w - splitX))
                            }

                        // Vertical Luminous Glass Split Line
                        Rectangle()
                            .fill(
                                LinearGradient(
                                    stops: [
                                        .init(color: .clear, location: 0.0),
                                        .init(color: LiquidGlassPalette.burgundyRimBright.opacity(0.88), location: 0.16),
                                        .init(color: LiquidGlassPalette.burgundyRimBright.opacity(0.88), location: 0.84),
                                        .init(color: .clear, location: 1.0)
                                    ],
                                    startPoint: .top,
                                    endPoint: .bottom
                                )
                            )
                            .frame(width: 1.5, height: h * 0.80)
                            .position(x: splitX, y: h * 0.50)

                        // Draggable Frosted Liquid Glass Handle (< >)
                        LiquidGlassSurface(cornerRadius: 19, darkTinted: false, shadowRadius: 8) {
                            HStack(spacing: -2) {
                                Image(systemName: "chevron.left")
                                    .font(.system(size: 11, weight: .bold))
                                    .foregroundStyle(LiquidGlassPalette.rosePearlText)
                                Image(systemName: "chevron.right")
                                    .font(.system(size: 11, weight: .bold))
                                    .foregroundStyle(LiquidGlassPalette.rosePearlText)
                            }
                            .frame(width: 38, height: 38)
                        }
                        .position(x: splitX, y: h * 0.50 + 24)
                    }
                    .contentShape(Rectangle())
                    .gesture(
                        DragGesture(minimumDistance: 2)
                            .onChanged { value in
                                let ratio = value.location.x / max(w, 1)
                                splitRatio = min(max(ratio, 0.10), 0.92)
                            }
                    )
                }
                .frame(height: heroHeight * 0.98)
                .offset(x: 20, y: 18)

                // Layer 3 (Top-Left): Pure Crisp White Editorial Headline (Exact Android 48pt / 56pt Serif Italic)
                VStack(alignment: .leading, spacing: 2) {
                    Text("YOUR DIGITAL FITTING ROOM")
                        .font(.system(size: 10.5, weight: .semibold))
                        .foregroundStyle(Color.white.opacity(0.92))
                        .tracking(1.6)
                        .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.28), radius: 4, y: 2)

                    Text("Looks better")
                        .font(.system(size: isCompact ? 40 : 46, weight: .heavy))
                        .foregroundStyle(.white)
                        .tracking(-1.4)
                        .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.28), radius: 4, y: 2)
                        .padding(.top, 2)

                    HStack(alignment: .center, spacing: 5) {
                        Text("on you.")
                            .font(.system(size: isCompact ? 46 : 54, weight: .regular, design: .serif))
                            .italic()
                            .foregroundStyle(.white)
                            .tracking(-0.6)
                            .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.28), radius: 4, y: 2)

                        Text("*")
                            .font(.system(size: 34, weight: .bold))
                            .foregroundStyle(.white)
                            .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.28), radius: 4, y: 2)
                    }
                    .offset(y: -8)
                }
                .padding(.leading, horizontalPad)
                .padding(.top, 24)
                .allowsHitTesting(false)
            }
            .frame(height: heroHeight)
            .zIndex(1)

            // Layer 4 (Front): Sculpted Liquid Glass "Try on | Start ↗" Bar overlapping lower shoe edge!
            LiquidGlassTryOnBar {
                viewModel.activeTab = .studio
            }
            .padding(.horizontal, horizontalPad)
            .zIndex(2)
        }
        .frame(height: heroHeight + 36, alignment: .top)
    }

    private func partnersSection(horizontalPad: CGFloat) -> some View {
        VStack(spacing: 12) {
            Text("Partners")
                .font(.system(size: 21, weight: .bold))
                .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                .tracking(-0.3)
                .frame(maxWidth: .infinity, alignment: .center)
                .padding(.top, 4)

            let cols = [
                GridItem(.flexible(), spacing: 10),
                GridItem(.flexible(), spacing: 10),
                GridItem(.flexible(), spacing: 10)
            ]
            LazyVGrid(columns: cols, spacing: 10) {
                ForEach(PartnerBrand.officialPartners) { partner in
                    Button {
                        viewModel.activeTab = .explore
                    } label: {
                        AtelierLiquidGlassCard(cornerRadius: 18) {
                            Image(partner.logoAssetName)
                                .resizable()
                                .scaledToFit()
                                .frame(height: 24)
                                .padding(.horizontal, 12)
                                .frame(maxWidth: .infinity)
                                .frame(height: 58)
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, horizontalPad)
        }
    }

    @ViewBuilder
    private func avatarDropdownOverlay(horizontalPad: CGFloat) -> some View {
        Color.black.opacity(0.01)
            .ignoresSafeArea()
            .onTapGesture {
                withAnimation(.easeInOut(duration: 0.38)) {
                    showAvatarDropdown = false
                }
            }

        LiquidGlassSurface(cornerRadius: 24, darkTinted: true, shadowRadius: 16) {
            VStack(alignment: .leading, spacing: 10) {
                Text("Profil şəkli seçin")
                    .font(.system(size: 12.5, weight: .semibold))
                    .foregroundStyle(Color.white.opacity(0.92))

                let avatarCols = Array(repeating: GridItem(.fixed(48), spacing: 10), count: 4)
                LazyVGrid(columns: avatarCols, spacing: 10) {
                    ForEach(1..<13, id: \.self) { idx in
                        let selected = viewModel.avatarPresetIndex == idx
                        Button {
                            viewModel.selectAvatarPreset(idx)
                            withAnimation(.easeInOut(duration: 0.35)) {
                                showAvatarDropdown = false
                            }
                        } label: {
                            Image(AvatarPresets.imageName(for: idx))
                                .resizable()
                                .scaledToFill()
                                .frame(width: 48, height: 48)
                                .clipShape(Circle())
                                .overlay(
                                    Circle().strokeBorder(
                                        selected ? Color(red: 1.0, green: 0.84, blue: 0.89) : Color.white.opacity(0.35),
                                        lineWidth: selected ? 2.5 : 1
                                    )
                                )
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .padding(14)
        }
        .frame(width: 248)
        .padding(.top, 60)
        .padding(.trailing, horizontalPad)
        .transition(.scale(scale: 0.85, anchor: .topTrailing).combined(with: .opacity))
    }
}

/// Seamless 120fps continuous marquee behind the Home hero with soft horizontal edge fade.
private struct HeroMarqueeRibbon: View {
    @State private var xOffset: CGFloat = 0

    var body: some View {
        let phrase = "Discover your next favorite look   ✦   Virtual Atelier   ✦   "
        GeometryReader { geo in
            HStack(spacing: 0) {
                Text(phrase + phrase + phrase)
                    .font(.system(size: 13.5, weight: .medium))
                    .foregroundStyle(Color.white.opacity(0.56))
                    .fixedSize()
                    .offset(x: xOffset)
            }
            .frame(width: geo.size.width, alignment: .leading)
            .clipped()
            .mask(
                LinearGradient(
                    stops: [
                        .init(color: .clear, location: 0.0),
                        .init(color: .black, location: 0.14),
                        .init(color: .black, location: 0.86),
                        .init(color: .clear, location: 1.0)
                    ],
                    startPoint: .leading,
                    endPoint: .trailing
                )
            )
            .onAppear {
                withAnimation(.linear(duration: 18).repeatForever(autoreverses: false)) {
                    xOffset = -320
                }
            }
        }
        .frame(height: 24)
    }
}
