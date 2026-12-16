import SwiftUI

/// Native 120fps SwiftUI "Waterline" Liquid Glass Bottom Navbar (Synced with Android):
/// - Elastic Burgundy liquid droplet pill that glides between all 5 tabs
/// - Supports Press-Hold -> Magnify & Lift -> Slide across tabs -> Release to switch!
public struct LiquidWaterBottomBar: View {
    @Binding public var activeTab: AppTab
    public var onSelectTab: (AppTab) -> Void

    @Namespace private var dropletNamespace
    @State private var isScrubbing: Bool = false
    @State private var hoveredTab: AppTab? = nil
    @State private var barWidth: CGFloat = 1

    public init(activeTab: Binding<AppTab>, onSelectTab: @escaping (AppTab) -> Void) {
        self._activeTab = activeTab
        self.onSelectTab = onSelectTab
    }

    private var displayedTab: AppTab {
        hoveredTab ?? activeTab
    }

    public var body: some View {
        let tabs = AppTab.allCases

        LiquidGlassSurface(cornerRadius: 34, darkTinted: false, shadowRadius: isScrubbing ? 20 : 12) {
            HStack(spacing: 2) {
                ForEach(tabs) { tab in
                    let isSelected = displayedTab == tab
                    Button {
                        withAnimation(.spring(response: 0.34, dampingFraction: 0.72)) {
                            onSelectTab(tab)
                        }
                    } label: {
                        VStack(spacing: 3) {
                            Image(systemName: tab.systemIcon)
                                .font(.system(size: isSelected ? 18 : 16, weight: isSelected ? .semibold : .regular))
                                .foregroundStyle(isSelected ? Color.white : LiquidGlassPalette.roseMutedText)
                                .scaleEffect(isSelected ? 1.08 : 1.0)
                            Text(tab.displayTitle)
                                .font(.system(size: 10, weight: isSelected ? .bold : .medium))
                                .foregroundStyle(isSelected ? Color.white : LiquidGlassPalette.roseMutedText)
                                .lineLimit(1)
                        }
                        .frame(maxWidth: .infinity)
                        .frame(height: 52)
                        .background {
                            if isSelected {
                                Capsule()
                                    .fill(
                                        LinearGradient(
                                            colors: [
                                                Color(red: 0x7A / 255, green: 0x1B / 255, blue: 0x35 / 255).opacity(0.90),
                                                Color(red: 0x45 / 255, green: 0x08 / 255, blue: 0x18 / 255).opacity(0.92)
                                            ],
                                            startPoint: .top,
                                            endPoint: .bottom
                                        )
                                    )
                                    .overlay {
                                        Capsule()
                                            .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.85), lineWidth: 1)
                                    }
                                    .shadow(color: LiquidGlassPalette.burgundyDeep.opacity(0.42), radius: 8, y: 3)
                                    .matchedGeometryEffect(id: "waterline_droplet", in: dropletNamespace)
                            }
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(5)
        }
        .background(
            GeometryReader { geo in
                Color.clear
                    .onAppear { barWidth = max(geo.size.width, 1) }
                    .onChange(of: geo.size.width) { _, newW in barWidth = max(newW, 1) }
            }
        )
        .scaleEffect(isScrubbing ? 1.045 : 1.0)
        .offset(y: isScrubbing ? -4 : 0)
        .animation(.spring(response: 0.25, dampingFraction: 0.7), value: isScrubbing)
        .simultaneousGesture(
            LongPressGesture(minimumDuration: 0.22)
                .sequenced(before: DragGesture(minimumDistance: 0, coordinateSpace: .local))
                .onChanged { value in
                    switch value {
                    case .first(true):
                        isScrubbing = true
                        hoveredTab = activeTab
                    case .second(true, let drag):
                        isScrubbing = true
                        if let drag {
                            let idx = Int((drag.location.x / barWidth) * CGFloat(tabs.count))
                            let clamped = max(0, min(tabs.count - 1, idx))
                            let target = tabs[clamped]
                            if hoveredTab != target {
                                withAnimation(.spring(response: 0.24, dampingFraction: 0.72)) {
                                    hoveredTab = target
                                }
                            }
                        }
                    default:
                        break
                    }
                }
                .onEnded { _ in
                    if let target = hoveredTab {
                        withAnimation(.spring(response: 0.30, dampingFraction: 0.72)) {
                            onSelectTab(target)
                        }
                    }
                    hoveredTab = nil
                    isScrubbing = false
                }
        )
        .padding(.horizontal, 14)
        .padding(.bottom, 6)
    }
}
