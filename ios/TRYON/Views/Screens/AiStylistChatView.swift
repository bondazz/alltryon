import SwiftUI

/// Screen: Live Support Ticket Chat — Backed by `alltryon_support_tickets` & `alltryon_support_messages`:
/// - Users can view their tickets, create a new ticket (subject + message), open a ticket conversation,
///   send messages (`sender_role: "user"`), and see Admin replies live (auto-refresh every 6s via `.task`)
/// - Burgundy Liquid Glass styling + keyboard-hides-bottom-nav behavior
public struct AiStylistChatView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Binding public var isKeyboardFocused: Bool
    @Environment(LocalizationManager.self) private var l10n

    @State private var inputText: String = ""
    @State private var showNewTicketSheet: Bool = false
    @State private var newTicketSubject: String = ""
    @State private var newTicketBody: String = ""
    @FocusState private var fieldFocused: Bool

    public init(viewModel: TryOnViewModel, isKeyboardFocused: Binding<Bool>) {
        self.viewModel = viewModel
        self._isKeyboardFocused = isKeyboardFocused
    }

    public var body: some View {
        Group {
            if let ticket = viewModel.activeSupportTicket {
                activeTicketView(ticket: ticket)
            } else {
                ticketsListView
            }
        }
        .onChange(of: fieldFocused) { _, focused in
            withAnimation(.easeInOut(duration: 0.2)) {
                isKeyboardFocused = focused
            }
        }
        .sheet(isPresented: $showNewTicketSheet) {
            newTicketSheet
                .presentationDetents([.medium])
        }
        .task {
            await viewModel.loadSupportTickets()
        }
    }

    private var ticketsListView: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                // Header
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(l10n.t(.supportTitle))
                            .font(.system(size: 22, weight: .bold))
                            .foregroundStyle(.white)
                        Text(l10n.t(.supportSubtitle))
                            .font(.system(size: 13))
                            .foregroundStyle(Color.white.opacity(0.82))
                    }
                    Spacer()
                    Button {
                        showNewTicketSheet = true
                    } label: {
                        LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 0) {
                            HStack(spacing: 5) {
                                Image(systemName: "plus")
                                    .font(.system(size: 14, weight: .semibold))
                                    .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                Text(l10n.t(.supportNewTicket))
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(.white)
                            }
                            .padding(.horizontal, 14)
                            .padding(.vertical, 9)
                        }
                    }
                    .buttonStyle(.plain)
                }

                if let err = viewModel.supportErrorMessage {
                    AtelierLiquidGlassCard(cornerRadius: 16) {
                        HStack(spacing: 8) {
                            Image(systemName: "exclamationmark.triangle")
                                .foregroundStyle(.red)
                            Text(err)
                                .font(.system(size: 12.5))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            Spacer()
                        }
                        .padding(12)
                    }
                }

                Text(l10n.t(.supportMyTickets))
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(.white)

                if viewModel.supportLoading && viewModel.supportTickets.isEmpty {
                    HStack {
                        Spacer()
                        ProgressView()
                            .tint(.white)
                            .padding(.vertical, 32)
                        Spacer()
                    }
                } else if viewModel.supportTickets.isEmpty {
                    AtelierLiquidGlassCard(cornerRadius: 22) {
                        VStack(spacing: 10) {
                            Image(systemName: "bubble.left.and.bubble.right")
                                .font(.system(size: 28))
                                .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                            Text(l10n.t(.supportEmptyTitle))
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                            Text(l10n.t(.supportEmptyBody))
                                .font(.system(size: 13))
                                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                .multilineTextAlignment(.center)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 30)
                        .padding(.horizontal, 18)
                    }
                } else {
                    VStack(spacing: 10) {
                        ForEach(viewModel.supportTickets) { ticket in
                            Button {
                                viewModel.openSupportTicket(ticket)
                            } label: {
                                AtelierLiquidGlassCard(cornerRadius: 20) {
                                    HStack(spacing: 12) {
                                        LiquidGlassSurface(cornerRadius: 21, darkTinted: !ticket.isResolved, shadowRadius: 0) {
                                            Image(systemName: ticket.isResolved ? "checkmark.circle" : "bubble.left.and.bubble.right")
                                                .font(.system(size: 16, weight: .semibold))
                                                .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                                .frame(width: 42, height: 42)
                                        }
                                        VStack(alignment: .leading, spacing: 4) {
                                            Text(ticket.subject)
                                                .font(.system(size: 15, weight: .semibold))
                                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                                .lineLimit(1)
                                            HStack(spacing: 8) {
                                                Text(ticket.isResolved ? l10n.t(.supportStatusResolved) : l10n.t(.supportStatusOpen))
                                                    .font(.system(size: 10.5, weight: .bold))
                                                    .foregroundStyle(ticket.isResolved ? Color.green : LiquidGlassPalette.burgundyPrimary)
                                                    .padding(.horizontal, 8)
                                                    .padding(.vertical, 2)
                                                    .background(
                                                        (ticket.isResolved ? Color.green : LiquidGlassPalette.burgundyPrimary)
                                                            .opacity(0.14)
                                                    )
                                                    .clipShape(Capsule())
                                                Spacer()
                                            }
                                        }
                                        Image(systemName: "chevron.right")
                                            .font(.system(size: 13, weight: .semibold))
                                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                    }
                                    .padding(14)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 108)
        }
        .refreshable {
            await viewModel.loadSupportTickets()
        }
    }

    private func activeTicketView(ticket: SupportTicket) -> some View {
        VStack(spacing: 0) {
            // Header
            LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 0) {
                HStack(spacing: 10) {
                    Button {
                        fieldFocused = false
                        viewModel.activeSupportTicket = nil
                    } label: {
                        Image(systemName: "chevron.left")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(width: 34, height: 34)
                    }
                    .buttonStyle(.plain)

                    VStack(alignment: .leading, spacing: 1) {
                        Text(ticket.subject)
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                        Text(ticket.isResolved ? l10n.t(.supportStatusResolved) : l10n.t(.supportLiveSubtitle))
                            .font(.system(size: 11.5))
                            .foregroundStyle(LiquidGlassPalette.roseMutedText)
                    }
                    Spacer()

                    Button {
                        Task { await viewModel.refreshActiveTicketMessages() }
                    } label: {
                        Image(systemName: "arrow.clockwise")
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(width: 32, height: 32)
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 8)
            }
            .padding(.horizontal, 12)
            .padding(.top, 6)

            // Messages List (auto-refreshes every 6 seconds while open)
            ScrollView(showsIndicators: false) {
                VStack(spacing: 10) {
                    ForEach(viewModel.supportMessages) { msg in
                        let isUser = !msg.isFromAdmin
                        HStack {
                            if isUser { Spacer(minLength: 48) }
                            VStack(alignment: isUser ? .trailing : .leading, spacing: 3) {
                                Text(isUser ? l10n.t(.supportSenderYou) : l10n.t(.supportSenderAdmin))
                                    .font(.system(size: 10, weight: .semibold))
                                    .foregroundStyle(Color.white.opacity(0.75))
                                    .padding(.horizontal, 6)

                                LiquidGlassSurface(cornerRadius: 18, darkTinted: isUser, shadowRadius: 0) {
                                    Text(msg.body)
                                        .font(.system(size: 14))
                                        .foregroundStyle(.white)
                                        .padding(.horizontal, 14)
                                        .padding(.vertical, 10)
                                }
                            }
                            if !isUser { Spacer(minLength: 48) }
                        }
                    }
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 12)
            }
            .scrollDismissesKeyboard(.interactively)
            .simultaneousGesture(
                DragGesture(minimumDistance: 18)
                    .onChanged { value in
                        if value.translation.height > 20 {
                            fieldFocused = false
                        }
                    }
            )
            .task(id: ticket.id) {
                while !Task.isCancelled {
                    await viewModel.refreshActiveTicketMessages()
                    try? await Task.sleep(nanoseconds: 6_000_000_000)
                }
            }

            // Bottom Liquid Glass Input Bar
            LiquidGlassSurface(cornerRadius: 28, darkTinted: false, shadowRadius: 0) {
                HStack(spacing: 8) {
                    TextField(
                        "",
                        text: $inputText,
                        prompt: Text(l10n.t(.supportInputPlaceholder))
                            .foregroundStyle(LiquidGlassPalette.roseMutedText)
                    )
                    .font(.system(size: 14))
                    .foregroundStyle(.white)
                    .focused($fieldFocused)
                    .padding(.leading, 14)
                    .frame(height: 44)

                    Button {
                        let msg = inputText
                        inputText = ""
                        viewModel.sendSupportMessage(body: msg)
                    } label: {
                        LiquidGlassSurface(
                            cornerRadius: 21,
                            darkTinted: !inputText.trimmingCharacters(in: .whitespaces).isEmpty,
                            shadowRadius: 0
                        ) {
                            Image(systemName: "paperplane.fill")
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundStyle(.white)
                                .frame(width: 42, height: 42)
                        }
                    }
                    .buttonStyle(.plain)
                    .disabled(inputText.trimmingCharacters(in: .whitespaces).isEmpty)
                }
                .padding(5)
            }
            .padding(.horizontal, 12)
            .padding(.bottom, fieldFocused ? 8 : 84)
            .gesture(
                DragGesture(minimumDistance: 12)
                    .onChanged { value in
                        if value.translation.height > 14 {
                            fieldFocused = false
                        }
                    }
            )
        }
    }

    private var newTicketSheet: some View {
        ZStack {
            Color(red: 0x3A / 255, green: 0x07 / 255, blue: 0x15 / 255).ignoresSafeArea()
            VStack(alignment: .leading, spacing: 14) {
                HStack {
                    Text(l10n.t(.supportCreateTicketTitle))
                        .font(.system(size: 20, weight: .bold))
                        .foregroundStyle(.white)
                    Spacer()
                    Button {
                        showNewTicketSheet = false
                    } label: {
                        Image(systemName: "xmark")
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(width: 34, height: 34)
                    }
                    .buttonStyle(.plain)
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text(l10n.t(.supportSubjectLabel))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(Color.white.opacity(0.82))
                    TextField(
                        "",
                        text: $newTicketSubject,
                        prompt: Text(l10n.t(.supportSubjectPlaceholder)).foregroundStyle(Color.white.opacity(0.45))
                    )
                    .font(.system(size: 14.5))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 14)
                    .frame(height: 46)
                    .background(Color(red: 0x26 / 255, green: 0x04 / 255, blue: 0x0E / 255).opacity(0.6))
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.45), lineWidth: 1)
                    )
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text(l10n.t(.supportMessageLabel))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(Color.white.opacity(0.82))
                    TextField(
                        "",
                        text: $newTicketBody,
                        prompt: Text(l10n.t(.supportMessagePlaceholder)).foregroundStyle(Color.white.opacity(0.45)),
                        axis: .vertical
                    )
                    .lineLimit(3...6)
                    .font(.system(size: 14.5))
                    .foregroundStyle(.white)
                    .padding(14)
                    .background(Color(red: 0x26 / 255, green: 0x04 / 255, blue: 0x0E / 255).opacity(0.6))
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.45), lineWidth: 1)
                    )
                }

                let canSubmit = !newTicketSubject.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
                    && !newTicketBody.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty

                AtelierPrimaryButton(l10n.t(.supportSendButton), isEnabled: canSubmit) {
                    let subj = newTicketSubject
                    let msg = newTicketBody
                    newTicketSubject = ""
                    newTicketBody = ""
                    showNewTicketSheet = false
                    viewModel.createSupportTicket(subject: subj, initialMessage: msg)
                }
                .padding(.top, 6)

                Spacer()
            }
            .padding(20)
        }
    }
}
