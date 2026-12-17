import SwiftUI

/// Native 120fps ProMotion SwiftUI "Waterline" Liquid Glass Bottom Navbar:
/// - Single-tap moves the Burgundy Liquid Glass droplet pill IMMEDIATELY on frame 1 (zero 2-tap bug!)
/// - Press-and-hold (>0.20s) magnifies and lifts the pill so you can smoothly slide across all 5 tabs and release!
public struct LiquidWaterBottomBar: View {
    @Environment(LocalizationManager.self) private var l10n
    @Binding public var activeTab: AppTab
    public var onSelectTab: (AppTab) -> Void

    @State private var isScrubbing: Bool = false
    @State private var scrubTab: AppTab? = nil

    public init(activeTab: Binding<AppTab>, onSelectTab: @escaping (AppTab) -> Void) {
        self._activeTab = activeTab
        self.onSelectTab = onSelectTab
    }

    private var displayedTab: AppTab {
        scrubTab ?? activeTab
    }

    private var displayedIndex: Int {
        AppTab.allCases.firstIndex(of: displayedTab) ?? 0
    }

    public var body: some View {
        let tabs = AppTab.allCases
        let count = CGFloat(tabs.count)

        LiquidGlassSurface(cornerRadius: 34, darkTinted: false, shadowRadius: isScrubbing ? 20 : 12) {
            GeometryReader { geo in
                let totalW = geo.size.width
                let tabW = totalW / max(count, 1)
                let pillOffsetX = tabW * CGFloat(displayedIndex)

                ZStack(alignment: .leading) {
                    // Single continuous 120fps Burgundy Liquid Glass sliding droplet pill
                    Capsule()
                        .fill(
                            LinearGradient(
                                colors: [
                                    Color(red: 0x7A / 255, green: 0x1B / 255, blue: 0x35 / 255).opacity(0.92),
                                    Color(red: 0x45 / 255, green: 0x08 / 255, blue: 0x18 / 255).opacity(0.95)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            )
                        )
                        .overlay {
                            Capsule()
                                .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.88), lineWidth: 1)
                        }
                        .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.42), radius: 8, y: 3)
                        .frame(width: max(tabW - 2, 1), height: 52)
                        .offset(x: pillOffsetX + 1)
                        .animation(.spring(response: 0.28, dampingFraction: 0.76), value: displayedIndex)

                    // Interactive Tab Labels & Icons
                    HStack(spacing: 0) {
                        ForEach(tabs) { tab in
                            let isSelected = displayedTab == tab
                            VStack(spacing: 3) {
                                Image(systemName: tab.systemIcon)
                                    .font(.system(size: isSelected ? 18 : 16, weight: isSelected ? .semibold : .regular))
                                    .foregroundStyle(isSelected ? Color.white : LiquidGlassPalette.roseMutedText)
                                    .scaleEffect(isSelected ? 1.08 : 1.0)
                                    .animation(.spring(response: 0.24, dampingFraction: 0.72), value: isSelected)
                                Text(l10n.t(tab.titleKey))
                                    .font(.system(size: 10, weight: isSelected ? .bold : .medium))
                                    .foregroundStyle(isSelected ? Color.white : LiquidGlassPalette.roseMutedText)
                                    .lineLimit(1)
                            }
                            .frame(width: tabW, height: 52)
                            .contentShape(Rectangle())
                            .onTapGesture {
                                scrubTab = nil
                                isScrubbing = false
                                withAnimation(.spring(response: 0.28, dampingFraction: 0.76)) {
                                    activeTab = tab
                                    onSelectTab(tab)
                                }
                            }
                        }
                    }
                }
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 12, coordinateSpace: .local)
                        .onChanged { value in
                            if !isScrubbing {
                                isScrubbing = true
                            }
                            let idx = Int((value.location.x / max(totalW, 1)) * count)
                            let clamped = max(0, min(tabs.count - 1, idx))
                            let target = tabs[clamped]
                            if scrubTab != target {
                                withAnimation(.spring(response: 0.22, dampingFraction: 0.76)) {
                                    scrubTab = target
                                }
                            }
                        }
                        .onEnded { _ in
                            if let target = scrubTab {
                                withAnimation(.spring(response: 0.28, dampingFraction: 0.76)) {
                                    activeTab = target
                                    onSelectTab(target)
                                }
                            }
                            scrubTab = nil
                            isScrubbing = false
                        }
                )
            }
            .frame(height: 52)
            .padding(5)
        }
        .scaleEffect(isScrubbing ? 1.045 : 1.0)
        .offset(y: isScrubbing ? -4 : 0)
        .animation(.spring(response: 0.24, dampingFraction: 0.72), value: isScrubbing)
        .padding(.horizontal, 14)
        .padding(.bottom, 6)
    }
}
