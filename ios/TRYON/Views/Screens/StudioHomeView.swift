import SwiftUI

/// Screen 03: Editorial Home Screen — 1:1 Pixel Parity with Android `StudioHomeScreen.kt`:
/// - Dynamic brand logo top-left (`AppBrandLogoView`, falls back to `alltryon_logo_white`)
/// - Grouped Liquid Glass `[Bell | Avatar]` capsule top-right
/// - Full-scale editorial hero stage with draggable Before/After Split-Curtain
/// - Sculpted `LiquidGlassTryOnBar` overlapping naturally in front of hero
/// - Centered localized `Partners` + 3x2 clickable Liquid Glass Partner tiles
public struct StudioHomeView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n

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
            AppBrandLogoView(logoUrl: viewModel.appConfig.logoUrl, height: 36)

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
                            withAnimation(.easeInOut(duration: 0.42)) {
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
                HeroMarqueeRibbon(phrase: l10n.t(.homeMarqueePhrase))
                    .padding(.top, isCompact ? 172 : 190)
                    .allowsHitTesting(false)

                GeometryReader { geo in
                    let w = geo.size.width
                    let h = geo.size.height
                    let splitX = w * splitRatio

                    ZStack(alignment: .bottomTrailing) {
                        Image("home_hero_after")
                            .resizable()
                            .scaledToFit()
                            .frame(width: w, height: h, alignment: .bottomTrailing)
                            .mask(alignment: .leading) {
                                Rectangle().frame(width: max(0, splitX))
                            }

                        Image("home_hero_before")
                            .resizable()
                            .scaledToFit()
                            .frame(width: w, height: h, alignment: .bottomTrailing)
                            .mask(alignment: .trailing) {
                                Rectangle().frame(width: max(0, w - splitX))
                            }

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

                VStack(alignment: .leading, spacing: 2) {
                    Text(l10n.t(.homeEyebrow))
                        .font(.system(size: 10.5, weight: .semibold))
                        .foregroundStyle(Color.white.opacity(0.92))
                        .tracking(1.6)
                        .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.28), radius: 4, y: 2)

                    Text(l10n.t(.homeHeroLine1))
                        .font(.system(size: isCompact ? 40 : 46, weight: .heavy))
                        .foregroundStyle(.white)
                        .tracking(-1.4)
                        .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.28), radius: 4, y: 2)
                        .padding(.top, 2)

                    HStack(alignment: .center, spacing: 5) {
                        Text(l10n.t(.homeHeroLine2))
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
            Text(l10n.t(.homePartnersTitle))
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
                Text(l10n.t(.profileAvatarPickerTitle))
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

private struct HeroMarqueeRibbon: View {
    let phrase: String
    @State private var xOffset: CGFloat = 0

    var body: some View {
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
