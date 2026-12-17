import SwiftUI
import PhotosUI

/// Full Admin Panel — Visible ONLY when `viewModel.isAdmin == true`:
/// 4 sleek Burgundy Liquid Glass tabs:
/// 1. Users & Plans (`alltryon_profiles` + `alltryon_payments`)
/// 2. Support Tickets (`alltryon_support_tickets` + live `alltryon_support_messages` reply + open/resolved toggle)
/// 3. Notifications (compose & send broadcast or targeted `alltryon_notifications`)
/// 4. Branding & Config (PhotosPicker upload for Logo, Android Icon, iOS Icon + AZN pricing -> `alltryon_app_config`)
public struct AdminPanelView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n
    public let onClose: () -> Void

    private enum AdminTab: Int, CaseIterable, Identifiable {
        case users = 0
        case tickets = 1
        case notifications = 2
        case branding = 3
        var id: Int { rawValue }
    }

    @State private var selectedTab: AdminTab = .users

    // Users editing state
    @State private var editingProfile: UserProfileRecord? = nil
    @State private var editPlan: SubscriptionPlanTier = .free
    @State private var editCredits: Int = 5

    // Tickets reply state
    @State private var openedTicket: SupportTicket? = nil
    @State private var ticketMessages: [SupportMessage] = []
    @State private var adminReplyText: String = ""

    // Notifications compose state
    @State private var notifTitle: String = ""
    @State private var notifBody: String = ""
    @State private var notifTargetUserId: String = ""
    @State private var notifTargetTab: String = "home"

    // Branding & Config state
    @State private var weeklyPriceText: String = "1.00"
    @State private var monthlyPriceText: String = "1.00"
    @State private var yearlyPriceText: String = "1.00"
    @State private var freeCreditsText: String = "5"
    @State private var logoUrl: String? = nil
    @State private var androidIconUrl: String? = nil
    @State private var iosIconUrl: String? = nil
    @State private var logoPickerItem: PhotosPickerItem? = nil
    @State private var androidIconPickerItem: PhotosPickerItem? = nil
    @State private var iosIconPickerItem: PhotosPickerItem? = nil
    @State private var uploadingAsset: Bool = false

    public init(viewModel: TryOnViewModel, onClose: @escaping () -> Void) {
        self.viewModel = viewModel
        self.onClose = onClose
    }

    public var body: some View {
        ZStack {
            LiquidGlassAmbientBackdrop()

            VStack(spacing: 12) {
                topBar
                tabSelector

                if let msg = viewModel.adminFeedbackMessage {
                    HStack(spacing: 8) {
                        Image(systemName: "checkmark.circle.fill")
                            .foregroundStyle(Color.green)
                        Text(msg)
                            .font(.system(size: 12.5, weight: .medium))
                            .foregroundStyle(.white)
                        Spacer()
                        Button {
                            viewModel.adminFeedbackMessage = nil
                        } label: {
                            Image(systemName: "xmark")
                                .font(.system(size: 11, weight: .bold))
                                .foregroundStyle(.white.opacity(0.8))
                        }
                        .buttonStyle(.plain)
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 10)
                    .background(Color(red: 0x0F / 255, green: 0x3A / 255, blue: 0x26 / 255).opacity(0.9))
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    .padding(.horizontal, 16)
                }

                if viewModel.adminLoading {
                    Spacer()
                    ProgressView().tint(.white)
                    Spacer()
                } else {
                    Group {
                        switch selectedTab {
                        case .users:
                            usersAndPaymentsTab
                        case .tickets:
                            supportTicketsTab
                        case .notifications:
                            notificationsTab
                        case .branding:
                            brandingAndConfigTab
                        }
                    }
                }
            }
            .padding(.top, 8)
        }
        .task {
            await viewModel.loadAdminDashboard()
            syncConfigFieldsFromViewModel()
        }
        .sheet(item: $editingProfile) { profile in
            editUserSheet(profile: profile)
                .presentationDetents([.medium])
        }
    }

    // MARK: - Top Bar & Tabs

    private var topBar: some View {
        HStack {
            HStack(spacing: 10) {
                LiquidGlassSurface(cornerRadius: 14, darkTinted: true, shadowRadius: 0) {
                    Image(systemName: "shield.lefthalf.filled")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                        .frame(width: 38, height: 38)
                }
                VStack(alignment: .leading, spacing: 1) {
                    Text(l10n.t(.adminPanelTitle))
                        .font(.system(size: 20, weight: .bold))
                        .foregroundStyle(.white)
                    Text(l10n.t(.adminPanelSubtitle))
                        .font(.system(size: 12))
                        .foregroundStyle(Color.white.opacity(0.80))
                }
            }
            Spacer()
            Button {
                Task {
                    await viewModel.loadAdminDashboard()
                    syncConfigFieldsFromViewModel()
                }
            } label: {
                LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 0) {
                    Image(systemName: "arrow.clockwise")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.white)
                        .frame(width: 36, height: 36)
                }
            }
            .buttonStyle(.plain)

            Button(action: onClose) {
                LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 0) {
                    Image(systemName: "xmark")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.white)
                        .frame(width: 36, height: 36)
                }
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 16)
    }

    private var tabSelector: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(AdminTab.allCases) { tab in
                    let isSelected = selectedTab == tab
                    Button {
                        withAnimation(.spring(response: 0.25, dampingFraction: 0.78)) {
                            selectedTab = tab
                            openedTicket = nil
                        }
                    } label: {
                        LiquidGlassSurface(cornerRadius: 18, darkTinted: isSelected, shadowRadius: 0) {
                            HStack(spacing: 6) {
                                Image(systemName: iconForTab(tab))
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundStyle(isSelected ? Color(red: 1.0, green: 0.84, blue: 0.89) : .white)
                                Text(titleForTab(tab))
                                    .font(.system(size: 12.5, weight: isSelected ? .bold : .medium))
                                    .foregroundStyle(.white)
                            }
                            .padding(.horizontal, 14)
                            .padding(.vertical, 9)
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
        }
    }

    private func iconForTab(_ tab: AdminTab) -> String {
        switch tab {
        case .users: return "person.2"
        case .tickets: return "bubble.left.and.bubble.right"
        case .notifications: return "bell.badge"
        case .branding: return "paintbrush"
        }
    }

    private func titleForTab(_ tab: AdminTab) -> String {
        switch tab {
        case .users: return l10n.t(.adminTabUsers)
        case .tickets: return l10n.t(.adminTabTickets)
        case .notifications: return l10n.t(.adminTabNotifications)
        case .branding: return l10n.t(.adminTabBranding)
        }
    }

    // MARK: - Tab 1: Users & Plans + Payments

    private var usersAndPaymentsTab: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 14) {
                Text("\(l10n.t(.adminUsersHeader)) (\(viewModel.adminProfiles.count))")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)

                ForEach(viewModel.adminProfiles) { profile in
                    AtelierLiquidGlassCard(cornerRadius: 18) {
                        HStack(spacing: 12) {
                            VStack(alignment: .leading, spacing: 3) {
                                HStack(spacing: 6) {
                                    Text(profile.fullName.isEmpty ? "Member" : profile.fullName)
                                        .font(.system(size: 14.5, weight: .bold))
                                        .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                        .lineLimit(1)
                                    if profile.isAdmin {
                                        Text("ADMIN")
                                            .font(.system(size: 9, weight: .bold))
                                            .foregroundStyle(.white)
                                            .padding(.horizontal, 6)
                                            .padding(.vertical, 2)
                                            .background(LiquidGlassPalette.burgundyPrimary)
                                            .clipShape(Capsule())
                                    }
                                }
                                Text(profile.email)
                                    .font(.system(size: 12))
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                    .lineLimit(1)
                                HStack(spacing: 8) {
                                    Text("\(l10n.t(.adminPlanLabel)): \(profile.subscriptionPlan.uppercased())")
                                        .font(.system(size: 11, weight: .semibold))
                                        .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                                    Text("•")
                                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                    Text("\(l10n.t(.adminCreditsLabel)): \(profile.freeTryonRemaining)")
                                        .font(.system(size: 11, weight: .medium))
                                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                }
                            }
                            Spacer()
                            Button {
                                editPlan = SubscriptionPlanTier(rawValue: profile.subscriptionPlan) ?? .free
                                editCredits = profile.freeTryonRemaining
                                editingProfile = profile
                            } label: {
                                LiquidGlassSurface(cornerRadius: 14, darkTinted: true, shadowRadius: 0) {
                                    Text(l10n.t(.adminEditButton))
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundStyle(.white)
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 7)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                        .padding(14)
                    }
                }

                Text("\(l10n.t(.adminPaymentsHeader)) (\(viewModel.adminPayments.count))")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)
                    .padding(.top, 8)

                if viewModel.adminPayments.isEmpty {
                    AtelierLiquidGlassCard(cornerRadius: 16) {
                        Text(l10n.t(.adminNoPayments))
                            .font(.system(size: 13))
                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                            .frame(maxWidth: .infinity)
                            .padding(20)
                    }
                } else {
                    ForEach(viewModel.adminPayments) { pay in
                        AtelierLiquidGlassCard(cornerRadius: 16) {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("\(pay.planTier.uppercased()) • \(String(format: "%.2f", pay.amountAzn)) \(pay.currency)")
                                        .font(.system(size: 13.5, weight: .bold))
                                        .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                    Text(pay.orderId)
                                        .font(.system(size: 11))
                                        .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                        .lineLimit(1)
                                }
                                Spacer()
                                Text(pay.status.uppercased())
                                    .font(.system(size: 10, weight: .bold))
                                    .foregroundStyle(pay.status == "paid" ? Color.green : LiquidGlassPalette.burgundyPrimary)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 4)
                                    .background((pay.status == "paid" ? Color.green : LiquidGlassPalette.burgundyPrimary).opacity(0.14))
                                    .clipShape(Capsule())
                            }
                            .padding(12)
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 28)
        }
    }

    private func editUserSheet(profile: UserProfileRecord) -> some View {
        ZStack {
            Color(red: 0x3A / 255, green: 0x07 / 255, blue: 0x15 / 255).ignoresSafeArea()
            VStack(alignment: .leading, spacing: 16) {
                Text(profile.fullName.isEmpty ? profile.email : profile.fullName)
                    .font(.system(size: 19, weight: .bold))
                    .foregroundStyle(.white)
                Text(profile.email)
                    .font(.system(size: 12.5))
                    .foregroundStyle(LiquidGlassPalette.roseMutedText)

                Text(l10n.t(.adminPlanLabel))
                    .font(.system(size: 12.5, weight: .semibold))
                    .foregroundStyle(.white)

                HStack(spacing: 8) {
                    ForEach(SubscriptionPlanTier.allCases) { plan in
                        let selected = editPlan == plan
                        Button {
                            editPlan = plan
                        } label: {
                            LiquidGlassSurface(cornerRadius: 12, darkTinted: selected, shadowRadius: 0) {
                                Text(plan.rawValue.uppercased())
                                    .font(.system(size: 11, weight: selected ? .bold : .medium))
                                    .foregroundStyle(.white)
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 9)
                            }
                        }
                        .buttonStyle(.plain)
                    }
                }

                Stepper(value: $editCredits, in: 0...999) {
                    Text("\(l10n.t(.adminCreditsLabel)): \(editCredits)")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundStyle(.white)
                }
                .tint(LiquidGlassPalette.burgundyRimBright)

                AtelierPrimaryButton(l10n.t(.adminSaveButton)) {
                    let targetId = profile.id
                    let targetPlan = editPlan
                    let targetCredits = editCredits
                    editingProfile = nil
                    Task {
                        await viewModel.adminUpdateUserPlan(
                            targetUserId: targetId,
                            plan: targetPlan,
                            freeCredits: targetCredits
                        )
                    }
                }
                .padding(.top, 6)

                Spacer()
            }
            .padding(20)
        }
    }

    // MARK: - Tab 2: Support Tickets (Live Reply + Open/Resolved)

    private var supportTicketsTab: some View {
        Group {
            if let ticket = openedTicket {
                adminTicketConversationView(ticket: ticket)
            } else {
                ScrollView(showsIndicators: false) {
                    VStack(spacing: 10) {
                        if viewModel.adminTickets.isEmpty {
                            AtelierLiquidGlassCard(cornerRadius: 20) {
                                Text(l10n.t(.supportEmptyTitle))
                                    .font(.system(size: 14))
                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                    .frame(maxWidth: .infinity)
                                    .padding(28)
                            }
                        } else {
                            ForEach(viewModel.adminTickets) { ticket in
                                Button {
                                    openedTicket = ticket
                                    Task {
                                        ticketMessages = await SupabaseService.shared.fetchSupportMessages(
                                            ticketId: ticket.id,
                                            accessToken: viewModel.accessToken
                                        )
                                    }
                                } label: {
                                    AtelierLiquidGlassCard(cornerRadius: 18) {
                                        HStack(spacing: 12) {
                                            VStack(alignment: .leading, spacing: 3) {
                                                Text(ticket.subject)
                                                    .font(.system(size: 14.5, weight: .bold))
                                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                                    .lineLimit(1)
                                                Text("\(ticket.userName) • \(ticket.userEmail)")
                                                    .font(.system(size: 11.5))
                                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                                    .lineLimit(1)
                                            }
                                            Spacer()
                                            Text(ticket.isResolved ? l10n.t(.supportStatusResolved) : l10n.t(.supportStatusOpen))
                                                .font(.system(size: 10, weight: .bold))
                                                .foregroundStyle(ticket.isResolved ? Color.green : LiquidGlassPalette.burgundyPrimary)
                                                .padding(.horizontal, 8)
                                                .padding(.vertical, 4)
                                                .background((ticket.isResolved ? Color.green : LiquidGlassPalette.burgundyPrimary).opacity(0.14))
                                                .clipShape(Capsule())
                                        }
                                        .padding(14)
                                    }
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 28)
                }
            }
        }
    }

    private func adminTicketConversationView(ticket: SupportTicket) -> some View {
        VStack(spacing: 10) {
            LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 0) {
                HStack(spacing: 10) {
                    Button {
                        openedTicket = nil
                        ticketMessages = []
                    } label: {
                        Image(systemName: "chevron.left")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(width: 32, height: 32)
                    }
                    .buttonStyle(.plain)

                    VStack(alignment: .leading, spacing: 1) {
                        Text(ticket.subject)
                            .font(.system(size: 14.5, weight: .bold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                        Text(ticket.userEmail)
                            .font(.system(size: 11))
                            .foregroundStyle(LiquidGlassPalette.roseMutedText)
                    }
                    Spacer()

                    Button {
                        Task {
                            await viewModel.adminToggleTicketStatus(ticket)
                            if let updated = viewModel.adminTickets.first(where: { $0.id == ticket.id }) {
                                openedTicket = updated
                            }
                        }
                    } label: {
                        LiquidGlassSurface(cornerRadius: 14, darkTinted: true, shadowRadius: 0) {
                            Text(ticket.isResolved ? l10n.t(.adminReopenTicket) : l10n.t(.adminResolveTicket))
                                .font(.system(size: 11, weight: .semibold))
                                .foregroundStyle(.white)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 6)
                        }
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 8)
            }
            .padding(.horizontal, 16)

            ScrollView(showsIndicators: false) {
                VStack(spacing: 8) {
                    ForEach(ticketMessages) { msg in
                        let isAdminMsg = msg.isFromAdmin
                        HStack {
                            if isAdminMsg { Spacer(minLength: 44) }
                            VStack(alignment: isAdminMsg ? .trailing : .leading, spacing: 2) {
                                Text(isAdminMsg ? l10n.t(.supportSenderAdmin) : ticket.userName)
                                    .font(.system(size: 10, weight: .semibold))
                                    .foregroundStyle(.white.opacity(0.75))
                                    .padding(.horizontal, 6)
                                LiquidGlassSurface(cornerRadius: 16, darkTinted: isAdminMsg, shadowRadius: 0) {
                                    Text(msg.body)
                                        .font(.system(size: 13.5))
                                        .foregroundStyle(.white)
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 9)
                                }
                            }
                            if !isAdminMsg { Spacer(minLength: 44) }
                        }
                    }
                }
                .padding(.horizontal, 16)
            }
            .task(id: ticket.id) {
                while !Task.isCancelled {
                    ticketMessages = await SupabaseService.shared.fetchSupportMessages(
                        ticketId: ticket.id,
                        accessToken: viewModel.accessToken
                    )
                    try? await Task.sleep(nanoseconds: 6_000_000_000)
                }
            }

            LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 0) {
                HStack(spacing: 8) {
                    TextField(
                        "",
                        text: $adminReplyText,
                        prompt: Text(l10n.t(.adminReplyPlaceholder)).foregroundStyle(LiquidGlassPalette.roseMutedText)
                    )
                    .font(.system(size: 14))
                    .foregroundStyle(.white)
                    .padding(.leading, 14)
                    .frame(height: 44)

                    Button {
                        let text = adminReplyText
                        adminReplyText = ""
                        Task {
                            if let sent = await viewModel.adminReplyToTicket(ticketId: ticket.id, body: text) {
                                ticketMessages.append(sent)
                            }
                        }
                    } label: {
                        LiquidGlassSurface(cornerRadius: 20, darkTinted: true, shadowRadius: 0) {
                            Image(systemName: "paperplane.fill")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundStyle(.white)
                                .frame(width: 40, height: 40)
                        }
                    }
                    .buttonStyle(.plain)
                    .disabled(adminReplyText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }
                .padding(5)
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 12)
        }
    }

    // MARK: - Tab 3: Send Notifications

    private var notificationsTab: some View {
        ScrollView(showsIndicators: false) {
            LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 0) {
                VStack(alignment: .leading, spacing: 14) {
                    Text(l10n.t(.adminSendNotifHeader))
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(.white)

                    adminInputField(label: l10n.t(.adminNotifTitleLabel), placeholder: l10n.t(.adminNotifTitleLabel), text: $notifTitle)
                    adminInputField(label: l10n.t(.adminNotifBodyLabel), placeholder: l10n.t(.adminNotifBodyLabel), text: $notifBody, multiline: true)
                    adminInputField(label: l10n.t(.adminNotifTargetUserLabel), placeholder: l10n.t(.adminNotifBroadcastHint), text: $notifTargetUserId)

                    Text(l10n.t(.adminNotifTargetTabLabel))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(Color.white.opacity(0.84))

                    HStack(spacing: 6) {
                        ForEach(["home", "explore", "studio", "chat", "profile"], id: \.self) { tabKey in
                            let selected = notifTargetTab == tabKey
                            Button {
                                notifTargetTab = tabKey
                            } label: {
                                LiquidGlassSurface(cornerRadius: 12, darkTinted: selected, shadowRadius: 0) {
                                    Text(tabKey.capitalized)
                                        .font(.system(size: 11, weight: selected ? .bold : .medium))
                                        .foregroundStyle(.white)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 8)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }

                    let canSend = !notifTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
                        && !notifBody.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty

                    AtelierPrimaryButton(l10n.t(.adminSendNotifButton), systemIcon: "paperplane", isEnabled: canSend) {
                        let t = notifTitle
                        let b = notifBody
                        let u = notifTargetUserId.trimmingCharacters(in: .whitespacesAndNewlines)
                        let tab = notifTargetTab
                        notifTitle = ""
                        notifBody = ""
                        notifTargetUserId = ""
                        Task {
                            await viewModel.adminSendNotification(
                                userId: u.isEmpty ? nil : u,
                                title: t,
                                body: b,
                                type: "SYSTEM",
                                targetTab: tab
                            )
                        }
                    }
                    .padding(.top, 4)
                }
                .padding(16)
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 28)
        }
    }

    // MARK: - Tab 4: Branding & Pricing Config

    private var brandingAndConfigTab: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 14) {
                LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 0) {
                    VStack(alignment: .leading, spacing: 12) {
                        Text(l10n.t(.adminBrandingAssetsHeader))
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(.white)

                        brandingUploadRow(title: l10n.t(.adminAppLogoLabel), url: logoUrl, selection: $logoPickerItem) { data in
                            Task {
                                uploadingAsset = true
                                if let uploaded = await viewModel.adminUploadBrandingAsset(folder: "logo", imageData: data) {
                                    logoUrl = uploaded
                                }
                                uploadingAsset = false
                            }
                        }

                        brandingUploadRow(title: l10n.t(.adminAndroidIconLabel), url: androidIconUrl, selection: $androidIconPickerItem) { data in
                            Task {
                                uploadingAsset = true
                                if let uploaded = await viewModel.adminUploadBrandingAsset(folder: "android_icon", imageData: data) {
                                    androidIconUrl = uploaded
                                }
                                uploadingAsset = false
                            }
                        }

                        brandingUploadRow(title: l10n.t(.adminIosIconLabel), url: iosIconUrl, selection: $iosIconPickerItem) { data in
                            Task {
                                uploadingAsset = true
                                if let uploaded = await viewModel.adminUploadBrandingAsset(folder: "ios_icon", imageData: data) {
                                    iosIconUrl = uploaded
                                }
                                uploadingAsset = false
                            }
                        }

                        if uploadingAsset {
                            HStack(spacing: 8) {
                                ProgressView().tint(.white)
                                Text(l10n.t(.authPleaseWait))
                                    .font(.system(size: 12))
                                    .foregroundStyle(.white)
                            }
                        }
                    }
                    .padding(16)
                }

                LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 0) {
                    VStack(alignment: .leading, spacing: 12) {
                        Text(l10n.t(.adminPricingHeader))
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(.white)

                        adminInputField(label: "\(l10n.t(.planWeeklyTitle)) (AZN)", placeholder: "1.00", text: $weeklyPriceText)
                        adminInputField(label: "\(l10n.t(.planMonthlyTitle)) (AZN)", placeholder: "1.00", text: $monthlyPriceText)
                        adminInputField(label: "\(l10n.t(.planYearlyTitle)) (AZN)", placeholder: "1.00", text: $yearlyPriceText)
                        adminInputField(label: l10n.t(.adminDefaultFreeCreditsLabel), placeholder: "5", text: $freeCreditsText)

                        AtelierPrimaryButton(l10n.t(.adminSaveConfigButton), systemIcon: "checkmark") {
                            let updated = AppConfigRecord(
                                logoUrl: logoUrl,
                                androidIconUrl: androidIconUrl,
                                iosIconUrl: iosIconUrl,
                                weeklyPriceAzn: Double(weeklyPriceText.replacingOccurrences(of: ",", with: ".")) ?? 1.0,
                                monthlyPriceAzn: Double(monthlyPriceText.replacingOccurrences(of: ",", with: ".")) ?? 1.0,
                                yearlyPriceAzn: Double(yearlyPriceText.replacingOccurrences(of: ",", with: ".")) ?? 1.0,
                                freeCreditsDefault: Int(freeCreditsText) ?? 5
                            )
                            Task {
                                await viewModel.adminSaveAppConfig(updated)
                            }
                        }
                        .padding(.top, 4)
                    }
                    .padding(16)
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 28)
        }
    }

    @ViewBuilder
    private func brandingUploadRow(
        title: String,
        url: String?,
        selection: Binding<PhotosPickerItem?>,
        onDataPicked: @escaping (Data) -> Void
    ) -> some View {
        HStack(spacing: 12) {
            if let urlStr = url, let parsed = URL(string: urlStr) {
                AsyncImage(url: parsed) { img in
                    img.resizable().scaledToFit()
                } placeholder: {
                    Color.white.opacity(0.12)
                }
                .frame(width: 44, height: 44)
                .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            } else {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(Color.white.opacity(0.12))
                    .frame(width: 44, height: 44)
                    .overlay(Image(systemName: "photo").foregroundStyle(.white.opacity(0.7)))
            }

            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 13.5, weight: .semibold))
                    .foregroundStyle(.white)
                Text(url == nil ? l10n.t(.adminAssetDefault) : l10n.t(.adminAssetUploaded))
                    .font(.system(size: 11))
                    .foregroundStyle(LiquidGlassPalette.roseMutedText)
            }
            Spacer()
            PhotosPicker(selection: selection, matching: .images) {
                LiquidGlassSurface(cornerRadius: 14, darkTinted: true, shadowRadius: 0) {
                    Text(l10n.t(.adminUploadButton))
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 7)
                }
            }
            .onChange(of: selection.wrappedValue) { _, newItem in
                guard let newItem else { return }
                Task {
                    if let data = try? await newItem.loadTransferable(type: Data.self) {
                        onDataPicked(data)
                    }
                    selection.wrappedValue = nil
                }
            }
        }
    }

    @ViewBuilder
    private func adminInputField(label: String, placeholder: String, text: Binding<String>, multiline: Bool = false) -> some View {
        VStack(alignment: .leading, spacing: 5) {
            Text(label)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(Color.white.opacity(0.84))
            Group {
                if multiline {
                    TextField("", text: text, prompt: Text(placeholder).foregroundStyle(Color.white.opacity(0.45)), axis: .vertical)
                        .lineLimit(3...5)
                } else {
                    TextField("", text: text, prompt: Text(placeholder).foregroundStyle(Color.white.opacity(0.45)))
                }
            }
            .font(.system(size: 14))
            .foregroundStyle(.white)
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(Color(red: 0x26 / 255, green: 0x04 / 255, blue: 0x0E / 255).opacity(0.55))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.45), lineWidth: 1)
            )
        }
    }

    private func syncConfigFieldsFromViewModel() {
        let c = viewModel.appConfig
        logoUrl = c.logoUrl
        androidIconUrl = c.androidIconUrl
        iosIconUrl = c.iosIconUrl
        weeklyPriceText = String(format: "%.2f", c.weeklyPriceAzn)
        monthlyPriceText = String(format: "%.2f", c.monthlyPriceAzn)
        yearlyPriceText = String(format: "%.2f", c.yearlyPriceAzn)
        freeCreditsText = "\(c.freeCreditsDefault)"
    }
}
