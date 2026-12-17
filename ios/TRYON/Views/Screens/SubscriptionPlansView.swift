import SwiftUI

public enum SubscriptionPlanTier: String, CaseIterable, Codable, Identifiable, Sendable {
    case free
    case weekly
    case monthly
    case yearly

    public var id: String { rawValue }

    public var title: String {
        switch self {
        case .free: return "Pulsuz Plan"
        case .weekly: return "Həftəlik Pro"
        case .monthly: return "Aylıq Pro"
        case .yearly: return "İllik Atelier"
        }
    }

    public var price: String {
        switch self {
        case .free: return "$0"
        case .weekly: return "$4.99"
        case .monthly: return "$12.99"
        case .yearly: return "$79.99"
        }
    }

    public var period: String {
        switch self {
        case .free: return "5 Try-On"
        case .weekly: return "/ həftə"
        case .monthly: return "/ ay"
        case .yearly: return "/ il"
        }
    }

    public var badge: String? {
        switch self {
        case .monthly: return "ƏN POPULYAR"
        case .yearly: return "48% QƏNAƏT"
        default: return nil
        }
    }

    public var subtitle: String {
        switch self {
        case .free: return "İlk qeydiyyatda 5 pulsuz AI Virtual Sınaq"
        case .weekly: return "Limitsiz AI Try-On • Ultra-HD Render"
        case .monthly: return "Limitsiz AI Try-On • Prioritet Sürət • 3 Geyim"
        case .yearly: return "Bütün Premium Özəlliklər • VIP AI Stilist"
        }
    }
}

/// Burgundy Liquid Glass Subscription Paywall (Weekly / Monthly / Yearly) — 1:1 Parity with Android
public struct SubscriptionPlansView: View {
    @Bindable public var viewModel: TryOnViewModel
    public let onClose: () -> Void

    @State private var selectedPlan: SubscriptionPlanTier

    public init(viewModel: TryOnViewModel, onClose: @escaping () -> Void) {
        self.viewModel = viewModel
        self.onClose = onClose
        let initial: SubscriptionPlanTier = viewModel.subscriptionPlan == .free ? .monthly : viewModel.subscriptionPlan
        self._selectedPlan = State(initialValue: initial)
    }

    public var body: some View {
        ZStack {
            LiquidGlassAmbientBackdrop()

            ScrollView(showsIndicators: false) {
                VStack(alignment: .leading, spacing: 16) {
                    topBar
                    headlineSection
                    currentStatusPill
                    planCardsSection
                    benefitsCard
                    AtelierPrimaryButton(
                        "\(selectedPlan.title) Aktivləşdir (\(selectedPlan.price)) ✦",
                        systemIcon: "sparkles"
                    ) {
                        viewModel.activateSubscriptionPlan(selectedPlan)
                        onClose()
                    }
                    .padding(.top, 4)
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
            }
        }
    }

    private var topBar: some View {
        HStack {
            LiquidGlassSurface(cornerRadius: 16, darkTinted: true, shadowRadius: 4) {
                HStack(spacing: 6) {
                    Image(systemName: "crown")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                    Text("ALLTRYON PRO")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(.white)
                        .tracking(1.2)
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 6)
            }

            Spacer()

            Button(action: onClose) {
                LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 6) {
                    Image(systemName: "xmark")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundStyle(.white)
                        .frame(width: 40, height: 40)
                }
            }
            .buttonStyle(.plain)
        }
    }

    private var headlineSection: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(viewModel.subscriptionPlan == .free && viewModel.freeTryOnRemaining <= 0
                 ? "5 PULSUZ SINAQ HAQQINIZ BİTDİ"
                 : "LİMİTSİZ VİRTUAL ATELYE")
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                .tracking(1.6)

            Text("Unlock unlimited")
                .font(.system(size: 32, weight: .heavy))
                .foregroundStyle(.white)
                .tracking(-0.8)

            Text("atelier style.")
                .font(.system(size: 36, weight: .light, design: .serif))
                .italic()
                .foregroundStyle(.white)
        }
    }

    private var currentStatusPill: some View {
        LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 4) {
            HStack {
                Text("Cari: \(viewModel.subscriptionPlan.title)")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(.white)
                Spacer()
                Text(viewModel.subscriptionPlan == .free
                     ? "\(viewModel.freeTryOnRemaining) / 5 Try-On qalıb"
                     : "Limitsiz ✦")
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 11)
        }
    }

    private var planCardsSection: some View {
        let paidPlans: [SubscriptionPlanTier] = [.weekly, .monthly, .yearly]
        return VStack(spacing: 12) {
            ForEach(paidPlans) { plan in
                let isSelected = selectedPlan == plan
                Button {
                    withAnimation(.spring(response: 0.25, dampingFraction: 0.78)) {
                        selectedPlan = plan
                    }
                } label: {
                    LiquidGlassSurface(cornerRadius: 22, darkTinted: isSelected, shadowRadius: isSelected ? 10 : 6) {
                        HStack {
                            VStack(alignment: .leading, spacing: 4) {
                                HStack(spacing: 8) {
                                    Text(plan.title)
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundStyle(.white)
                                    if let badge = plan.badge {
                                        Text(badge)
                                            .font(.system(size: 9.5, weight: .bold))
                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                            .padding(.horizontal, 8)
                                            .padding(.vertical, 2)
                                            .background(Color(red: 1.0, green: 0.84, blue: 0.89).opacity(0.20))
                                            .clipShape(Capsule())
                                            .overlay(Capsule().strokeBorder(Color(red: 1.0, green: 0.84, blue: 0.89).opacity(0.75), lineWidth: 0.8))
                                    }
                                }
                                Text(plan.subtitle)
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.roseMutedText)
                            }
                            Spacer()
                            VStack(alignment: .trailing, spacing: 1) {
                                Text(plan.price)
                                    .font(.system(size: 20, weight: .heavy))
                                    .foregroundStyle(.white)
                                Text(plan.period)
                                    .font(.system(size: 11))
                                    .foregroundStyle(LiquidGlassPalette.roseMutedText)
                            }
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 16)
                    }
                    .overlay {
                        if isSelected {
                            RoundedRectangle(cornerRadius: 22, style: .continuous)
                                .strokeBorder(Color(red: 1.0, green: 0.84, blue: 0.89), lineWidth: 1.8)
                        }
                    }
                }
                .buttonStyle(.plain)
            }
        }
    }

    private var benefitsCard: some View {
        let features = [
            "Limitsiz AI Virtual Try-On (GPT-image-2.5)",
            "Eyni anda 3 geyim kombinasiyası",
            "Ultra-HD keyfiyyət & bulud qarderob (R2)",
            "İstənilən vaxt ləğv etmə imkanı"
        ]
        return LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 4) {
            VStack(alignment: .leading, spacing: 8) {
                ForEach(features, id: \.self) { feat in
                    HStack(spacing: 10) {
                        Image(systemName: "checkmark")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                        Text(feat)
                            .font(.system(size: 13))
                            .foregroundStyle(Color.white.copy(alpha: 0.92))
                    }
                }
            }
            .padding(16)
        }
    }
}

private extension Color {
    func copy(alpha: Double) -> Color { self.opacity(alpha) }
}
