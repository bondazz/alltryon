import SwiftUI
#if canImport(SafariServices)
import SafariServices
#endif

private struct IdentifiablePaymentURL: Identifiable {
    let id = UUID()
    let url: URL
}

#if canImport(SafariServices) && canImport(UIKit)
private struct InAppPaymentSafariSheet: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> SFSafariViewController {
        let config = SFSafariViewController.Configuration()
        config.entersReaderIfAvailable = false
        let vc = SFSafariViewController(url: url, configuration: config)
        vc.dismissButtonStyle = .close
        vc.preferredBarTintColor = UIColor(red: 0.28, green: 0.04, blue: 0.10, alpha: 1.0)
        vc.preferredControlTintColor = .white
        return vc
    }

    func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {}
}
#endif

public enum SubscriptionPlanTier: String, CaseIterable, Codable, Identifiable, Sendable {
    case free
    case weekly
    case monthly
    case yearly

    public var id: String { rawValue }

    @MainActor
    public func localizedTitle(_ l10n: LocalizationManager) -> String {
        switch self {
        case .free: return l10n.t(.planFreeTitle)
        case .weekly: return l10n.t(.planWeeklyTitle)
        case .monthly: return l10n.t(.planMonthlyTitle)
        case .yearly: return l10n.t(.planYearlyTitle)
        }
    }

    @MainActor
    public func localizedPeriod(_ l10n: LocalizationManager) -> String {
        switch self {
        case .free: return l10n.t(.planPeriodFree)
        case .weekly: return l10n.t(.planPeriodWeekly)
        case .monthly: return l10n.t(.planPeriodMonthly)
        case .yearly: return l10n.t(.planPeriodYearly)
        }
    }

    @MainActor
    public func localizedBadge(_ l10n: LocalizationManager) -> String? {
        switch self {
        case .monthly: return l10n.t(.planBadgePopular)
        case .yearly: return l10n.t(.planBadgeBestValue)
        default: return nil
        }
    }

    @MainActor
    public func localizedSubtitle(_ l10n: LocalizationManager) -> String {
        switch self {
        case .free: return l10n.t(.planFreeSubtitle)
        case .weekly: return l10n.t(.planWeeklySubtitle)
        case .monthly: return l10n.t(.planMonthlySubtitle)
        case .yearly: return l10n.t(.planYearlySubtitle)
        }
    }
}

/// Shadow-Free Refined Burgundy Liquid Glass Subscription Paywall — Real Epoint.az Checkout & Verification
public struct SubscriptionPlansView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n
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

                    if let err = viewModel.paymentErrorMessage {
                        statusBanner(message: err, isError: true)
                    }
                    if let ok = viewModel.paymentStatusMessage {
                        statusBanner(message: ok, isError: false)
                    }

                    planCardsSection
                    benefitsCard

                    // Primary Epoint Checkout CTA (opens Apple Pay / Google Pay / Bank Cards checkout)
                    AtelierPrimaryButton(
                        viewModel.paymentLoading
                            ? l10n.t(.authPleaseWait)
                            : "\(selectedPlan.localizedTitle(l10n)) • \(viewModel.formattedPriceAzn(for: selectedPlan))",
                        systemIcon: "creditcard",
                        isEnabled: !viewModel.paymentLoading
                    ) {
                        viewModel.startEpointCheckout(
                            plan: selectedPlan,
                            languageCode: l10n.currentLanguage.rawValue
                        )
                    }
                    .padding(.top, 4)

                    // Verify Payment button shown whenever an Epoint order is pending
                    if viewModel.pendingPaymentOrderId != nil {
                        Button {
                            viewModel.verifyEpointPayment()
                        } label: {
                            LiquidGlassSurface(cornerRadius: 24, darkTinted: true, shadowRadius: 0) {
                                HStack(spacing: 8) {
                                    Image(systemName: "checkmark.shield")
                                        .font(.system(size: 15, weight: .semibold))
                                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                    Text(l10n.t(.plansVerifyPayment))
                                        .font(.system(size: 14.5, weight: .semibold))
                                        .foregroundStyle(.white)
                                }
                                .frame(maxWidth: .infinity)
                                .frame(height: 50)
                            }
                        }
                        .buttonStyle(.plain)
                        .disabled(viewModel.paymentLoading)
                    }

                    Text(l10n.t(.plansPaymentMethodHint))
                        .font(.system(size: 11.5))
                        .foregroundStyle(Color.white.opacity(0.75))
                        .frame(maxWidth: .infinity, alignment: .center)
                        .padding(.bottom, 8)
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
            }
        }
        .task {
            await viewModel.loadAppConfig()
        }
        .sheet(
            item: Binding(
                get: { viewModel.activePaymentSheetURL.map { IdentifiablePaymentURL(url: $0) } },
                set: { newVal in
                    if newVal == nil {
                        viewModel.activePaymentSheetURL = nil
                    }
                }
            ),
            onDismiss: {
                viewModel.verifyEpointPayment()
            }
        ) { item in
            #if canImport(SafariServices) && canImport(UIKit)
            InAppPaymentSafariSheet(url: item.url)
                .ignoresSafeArea()
            #endif
        }
    }

    private var topBar: some View {
        HStack {
            // Shadow-free refined crown badge with 1pt hairline border
            LiquidGlassSurface(cornerRadius: 16, darkTinted: true, shadowRadius: 0) {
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
                LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 0) {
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
            Text(
                viewModel.subscriptionPlan == .free && viewModel.freeTryOnRemaining <= 0
                    ? l10n.t(.plansCreditsExhaustedEyebrow)
                    : l10n.t(.plansUnlimitedEyebrow)
            )
            .font(.system(size: 11, weight: .semibold))
            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
            .tracking(1.6)

            Text(l10n.t(.plansHeadlineLine1))
                .font(.system(size: 32, weight: .heavy))
                .foregroundStyle(.white)
                .tracking(-0.8)

            Text(l10n.t(.plansHeadlineLine2))
                .font(.system(size: 36, weight: .light, design: .serif))
                .italic()
                .foregroundStyle(.white)
        }
    }

    private var currentStatusPill: some View {
        LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 0) {
            HStack {
                Text("\(l10n.t(.plansCurrentLabel)): \(viewModel.subscriptionPlan.localizedTitle(l10n))")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(.white)
                Spacer()
                Text(
                    viewModel.subscriptionPlan == .free
                        ? "\(viewModel.freeTryOnRemaining) / \(viewModel.appConfig.freeCreditsDefault)"
                        : l10n.t(.plansUnlimitedBadge)
                )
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
                    // Shadow-free refined plan card with crisp 1pt translucent hairline border
                    LiquidGlassSurface(cornerRadius: 22, darkTinted: isSelected, shadowRadius: 0) {
                        HStack {
                            VStack(alignment: .leading, spacing: 4) {
                                HStack(spacing: 8) {
                                    Text(plan.localizedTitle(l10n))
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundStyle(.white)
                                    if let badge = plan.localizedBadge(l10n) {
                                        Text(badge)
                                            .font(.system(size: 9.5, weight: .bold))
                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                            .padding(.horizontal, 8)
                                            .padding(.vertical, 2)
                                            .background(Color(red: 1.0, green: 0.84, blue: 0.89).opacity(0.20))
                                            .clipShape(Capsule())
                                            .overlay(Capsule().strokeBorder(Color(red: 1.0, green: 0.84, blue: 0.89).opacity(0.75), lineWidth: 1))
                                    }
                                }
                                Text(plan.localizedSubtitle(l10n))
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.roseMutedText)
                            }
                            Spacer()
                            VStack(alignment: .trailing, spacing: 1) {
                                Text(viewModel.formattedPriceAzn(for: plan))
                                    .font(.system(size: 18, weight: .heavy))
                                    .foregroundStyle(.white)
                                Text(plan.localizedPeriod(l10n))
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
                                .strokeBorder(Color(red: 1.0, green: 0.84, blue: 0.89), lineWidth: 1.5)
                        }
                    }
                }
                .buttonStyle(.plain)
            }
        }
    }

    private var benefitsCard: some View {
        let features = [
            l10n.t(.plansBenefit1),
            l10n.t(.plansBenefit2),
            l10n.t(.plansBenefit3),
            l10n.t(.plansBenefit4)
        ]
        return LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 0) {
            VStack(alignment: .leading, spacing: 8) {
                ForEach(features, id: \.self) { feat in
                    HStack(spacing: 10) {
                        Image(systemName: "checkmark")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                        Text(feat)
                            .font(.system(size: 13))
                            .foregroundStyle(Color.white.opacity(0.92))
                    }
                }
            }
            .padding(16)
        }
    }

    private func statusBanner(message: String, isError: Bool) -> some View {
        HStack(spacing: 10) {
            Image(systemName: isError ? "exclamationmark.circle" : "checkmark.circle")
                .foregroundStyle(isError ? Color(red: 1.0, green: 0.45, blue: 0.45) : Color.green)
            Text(message)
                .font(.system(size: 12.5))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(12)
        .background(
            (isError
                ? Color(red: 0x3B / 255, green: 0x12 / 255, blue: 0x15 / 255)
                : Color(red: 0x0F / 255, green: 0x3A / 255, blue: 0x26 / 255))
            .opacity(0.92)
        )
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .strokeBorder(Color.white.opacity(0.25), lineWidth: 1)
        )
    }
}
