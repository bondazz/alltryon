import SwiftUI

/// Screen 03: Editorial Home Screen — 100% Parity with Android iPhone 18 Pro Burgundy Liquid Glass:
/// - Div-free white official logo top-left
/// - Liquid Glass Notification Bell + Avatar capsule top-right (long-press avatar opens slow-mo 12-avatar dropdown!)
/// - Continuous blurred-edge 120fps marquee behind hero
/// - Left pure-white editorial typography ("YOUR DIGITAL FITTING ROOM", "Looks better / on you.")
/// - Right-aligned Before/After influencer with interactive horizontal drag slider starting at far-right (0.90)
/// - Sculpted ticket-notch LiquidGlassTryOnBar overlapping slightly over the influencer's shoe
/// - Centered "Partners" section with 3x2 official partner brand logos in Liquid Glass cards
public struct StudioHomeView: View {
    @Bindable public var viewModel: TryOnViewModel

    @State private var splitRatio: CGFloat = 0.90
    @State private var showAvatarDropdown: Bool = false
    @State private var marqueeOffset: CGFloat = 0

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        ZStack(alignment: .topTrailing) {
            ScrollView(showsIndicators: false) {
                VStack(spacing: 0) {
                    // 1. Top Header: Div-free White Logo + Liquid Glass Bell & Avatar Capsule
                    HStack {
                        Image("alltryon_logo_white")
                            .resizable()
                            .scaledToFit()
                            .frame(height: 36)

                        Spacer()

                        LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 8) {
                            HStack(spacing: 8) {
                                Button {
                                    viewModel.showNotificationScreen = true
                                } label: {
                                    ZStack(alignment: .topTrailing) {
                                        Image(systemName: "bell")
                                            .font(.system(size: 16, weight: .medium))
                                            .foregroundStyle(.white)
                                            .frame(width: 32, height: 32)
                                        if viewModel.unreadNotificationsCount > 0 {
                                            Circle()
                                                .fill(Color(red: 1.0, green: 0.72, blue: 0.80))
                                                .frame(width: 7, height: 7)
                                                .offset(x: -4, y: 4)
                                        }
                                    }
                                }
                                .buttonStyle(.plain)

                                Image(AvatarPresets.imageName(for: viewModel.avatarPresetIndex))
                                    .resizable()
                                    .scaledToFill()
                                    .frame(width: 34, height: 34)
                                    .clipShape(Circle())
                                    .overlay(Circle().strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.85), lineWidth: 1.2))
                                    .onTapGesture {
                                        viewModel.activeTab = .profile
                                    }
                                    .onLongPressGesture(minimumDuration: 0.35) {
                                        withAnimation(.easeInOut(duration: 0.45)) {
                                            showAvatarDropdown.toggle()
                                        }
                                    }
                            }
                            .padding(.horizontal, 6)
                            .padding(.vertical, 4)
                        }
                    }
                    .padding(.horizontal, 18)
                    .padding(.top, 8)

                    // 2. Hero Showcase: Blurred Marquee Behind + Left White Typography + Right Before/After Slider
                    ZStack(alignment: .bottom) {
                        // Continuous 120fps blurred-edge marquee behind hero
                        HeroMarqueeRibbon()
                            .offset(y: -155)
                            .allowsHitTesting(false)

                        GeometryReader { geo in
                            let w = geo.size.width
                            let h = geo.size.height

                            ZStack(alignment: .topLeading) {
                                // Right-aligned Influencer Before/After with horizontal drag slider
                                ZStack {
                                    // After (Try-On) Layer
                                    Image("slide_after")
                                        .resizable()
                                        .scaledToFit()
                                        .frame(width: w * 0.78, height: h, alignment: .bottomTrailing)

                                    // Before (Original) Layer clipped by splitRatio
                                    Image("slide_before")
                                        .resizable()
                                        .scaledToFit()
                                        .frame(width: w * 0.78, height: h, alignment: .bottomTrailing)
                                        .mask(alignment: .leading) {
                                            Rectangle()
                                                .frame(width: (w * 0.78) * splitRatio)
                                        }

                                    // Subtle Vertical Handle Line & Pill
                                    let lineX = (w * 0.78) * splitRatio
                                    ZStack {
                                        Rectangle()
                                            .fill(Color.white.opacity(0.75))
                                            .frame(width: 1.5, height: h * 0.65)
                                        Circle()
                                            .fill(LiquidGlassPalette.burgundyPrimary.opacity(0.88))
                                            .frame(width: 28, height: 28)
                                            .overlay(
                                                Circle().strokeBorder(LiquidGlassPalette.burgundyRimBright, lineWidth: 1.2)
                                            )
                                            .overlay(
                                                Image(systemName: "chevron.left.chevron.right")
                                                    .font(.system(size: 10, weight: .bold))
                                                    .foregroundStyle(.white)
                                            )
                                    }
                                    .position(x: lineX, y: h * 0.56)
                                }
                                .frame(width: w * 0.78, height: h, alignment: .bottomTrailing)
                                .frame(maxWidth: .infinity, alignment: .trailing)
                                .contentShape(Rectangle())
                                .gesture(
                                    DragGesture(minimumDistance: 2)
                                        .onChanged { value in
                                            let relX = value.location.x - (w * 0.22)
                                            let ratio = relX / (w * 0.78)
                                            splitRatio = min(max(ratio, 0.08), 0.94)
                                        }
                                )

                                // Left Editorial White Typography (shifted down neatly from logo)
                                VStack(alignment: .leading, spacing: 6) {
                                    Text("YOUR DIGITAL FITTING ROOM")
                                        .font(.system(size: 10.5, weight: .semibold))
                                        .foregroundStyle(Color.white.opacity(0.88))
                                        .tracking(1.6)

                                    VStack(alignment: .leading, spacing: -4) {
                                        Text("Looks better")
                                            .font(.system(size: 31, weight: .bold))
                                            .foregroundStyle(.white)
                                            .tracking(-0.8)
                                        Text("on you.")
                                            .font(.system(size: 33, weight: .light, design: .serif))
                                            .italic()
                                            .foregroundStyle(.white)
                                    }
                                }
                                .padding(.leading, 20)
                                .padding(.top, 52)
                                .allowsHitTesting(false)
                            }
                        }
                        .frame(height: 390)

                        // Sculpted LiquidGlassTryOnBar overlapping slightly in front of shoe!
                        LiquidGlassTryOnBar {
                            viewModel.activeTab = .studio
                        }
                        .padding(.horizontal, 18)
                        .offset(y: 12)
                    }
                    .padding(.bottom, 26)

                    // 3. Centered Partners Section (3x2 Official Logos inside Liquid Glass Tiles)
                    VStack(spacing: 14) {
                        Text("Partners")
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                            .tracking(0.3)
                            .frame(maxWidth: .infinity, alignment: .center)

                        let columns = [
                            GridItem(.flexible(), spacing: 10),
                            GridItem(.flexible(), spacing: 10),
                            GridItem(.flexible(), spacing: 10)
                        ]

                        LazyVGrid(columns: columns, spacing: 10) {
                            ForEach(PartnerBrand.officialPartners) { partner in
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
                        }
                        .padding(.horizontal, 18)
                    }
                    .padding(.bottom, 108)
                }
            }

            // Slow-Motion Liquid Glass 12-Avatar Picker Dropdown (on long-press of header avatar)
            if showAvatarDropdown {
                Color.black.opacity(0.01)
                    .ignoresSafeArea()
                    .onTapGesture {
                        withAnimation(.easeInOut(duration: 0.35)) {
                            showAvatarDropdown = false
                        }
                    }

                LiquidGlassSurface(cornerRadius: 24, darkTinted: true, shadowRadius: 18) {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Profil şəkli seçin")
                            .font(.system(size: 12.5, weight: .semibold))
                            .foregroundStyle(Color.white.opacity(0.92))

                        let avatarCols = Array(repeating: GridItem(.fixed(48), spacing: 10), count: 4)
                        LazyVGrid(columns: avatarCols, spacing: 10) {
                            ForEach(1...12, id: \.self) { idx in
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
                .padding(.top, 58)
                .padding(.trailing, 18)
                .transition(.scale(scale: 0.85, anchor: .topTrailing).combined(with: .opacity))
            }
        }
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
                    .foregroundStyle(Color.white.opacity(0.55))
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
