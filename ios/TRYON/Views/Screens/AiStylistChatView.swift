import SwiftUI

/// Screen: AI Stylist Chat — 100% Parity with Android:
/// - Burgundy Liquid Glass sessions list, suggested question pills, message bubbles, garment cards, and input bar
/// - Keyboard open hides bottom navbar; swipe down dismisses keyboard so bottom navbar reappears smoothly
public struct AiStylistChatView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Binding public var isKeyboardFocused: Bool

    @State private var inputText: String = ""
    @FocusState private var fieldFocused: Bool

    public init(viewModel: TryOnViewModel, isKeyboardFocused: Binding<Bool>) {
        self.viewModel = viewModel
        self._isKeyboardFocused = isKeyboardFocused
    }

    public var body: some View {
        Group {
            if let session = viewModel.activeChatSession {
                activeConversationView(session: session)
            } else {
                sessionsListView
            }
        }
        .onChange(of: fieldFocused) { _, focused in
            withAnimation(.easeInOut(duration: 0.2)) {
                isKeyboardFocused = focused
            }
        }
    }

    private var sessionsListView: some View {
        ScrollView(showsIndicators: false) {
            VStack(alignment: .leading, spacing: 16) {
                // Header
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("AI Stylist Chat")
                            .font(.system(size: 22, weight: .bold))
                            .foregroundStyle(.white)
                        Text("Ask anything about styling, cuts & trends")
                            .font(.system(size: 13))
                            .foregroundStyle(Color.white.opacity(0.82))
                    }
                    Spacer()
                    Button {
                        viewModel.startNewChatSession()
                    } label: {
                        LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 6) {
                            HStack(spacing: 5) {
                                Image(systemName: "plus")
                                    .font(.system(size: 14, weight: .semibold))
                                    .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                Text("New Chat")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(.white)
                            }
                            .padding(.horizontal, 14)
                            .padding(.vertical, 9)
                        }
                    }
                    .buttonStyle(.plain)
                }

                // Suggested Questions
                Text("Suggested Questions")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(Color.white.opacity(0.85))

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach([
                            "Axşam ziyafəti üçün zərif qara don",
                            "Ağ şalvara hansı pencək uyğundur?",
                            "Payız üçün minimalist kapsul qarderob"
                        ], id: \.self) { prompt in
                            Button {
                                viewModel.startNewChatSession()
                                viewModel.sendChatMessage(prompt)
                            } label: {
                                LiquidGlassSurface(cornerRadius: 18, darkTinted: false, shadowRadius: 4) {
                                    Text(prompt)
                                        .font(.system(size: 12.5, weight: .medium))
                                        .foregroundStyle(.white)
                                        .padding(.horizontal, 14)
                                        .padding(.vertical, 9)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }

                Text("Recent Conversations")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(.white)

                VStack(spacing: 10) {
                    ForEach(viewModel.chatSessions) { session in
                        Button {
                            viewModel.activeChatSessionId = session.id
                        } label: {
                            AtelierLiquidGlassCard(cornerRadius: 20) {
                                HStack(spacing: 12) {
                                    LiquidGlassSurface(cornerRadius: 21, darkTinted: true, shadowRadius: 4) {
                                        Image(systemName: "sparkles")
                                            .font(.system(size: 17, weight: .semibold))
                                            .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                            .frame(width: 42, height: 42)
                                    }
                                    VStack(alignment: .leading, spacing: 3) {
                                        Text(session.title)
                                            .font(.system(size: 15, weight: .semibold))
                                            .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                            .lineLimit(1)
                                        Text(session.lastMessagePreview)
                                            .font(.system(size: 13))
                                            .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                            .lineLimit(1)
                                    }
                                    Spacer()
                                }
                                .padding(14)
                            }
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 12)
            .padding(.bottom, 108)
        }
    }

    private func activeConversationView(session: ChatSession) -> some View {
        VStack(spacing: 0) {
            // Chat Header (Burgundy Liquid Glass)
            LiquidGlassSurface(cornerRadius: 22, darkTinted: false, shadowRadius: 6) {
                HStack(spacing: 10) {
                    Button {
                        fieldFocused = false
                        viewModel.activeChatSessionId = nil
                    } label: {
                        Image(systemName: "chevron.left")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundStyle(.white)
                            .frame(width: 34, height: 34)
                    }
                    .buttonStyle(.plain)

                    VStack(alignment: .leading, spacing: 1) {
                        Text(session.title)
                            .font(.system(size: 15, weight: .semibold))
                            .foregroundStyle(.white)
                            .lineLimit(1)
                        Text("alltryon AI Stylist • Online")
                            .font(.system(size: 11.5))
                            .foregroundStyle(LiquidGlassPalette.roseMutedText)
                    }
                    Spacer()
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 8)
            }
            .padding(.horizontal, 12)
            .padding(.top, 6)

            // Messages List (swipe down dismisses keyboard!)
            ScrollView(showsIndicators: false) {
                VStack(spacing: 12) {
                    ForEach(session.messages) { msg in
                        let isUser = msg.sender == .user
                        VStack(alignment: isUser ? .trailing : .leading, spacing: 8) {
                            HStack {
                                if isUser { Spacer(minLength: 48) }
                                LiquidGlassSurface(cornerRadius: 20, darkTinted: isUser, shadowRadius: 4) {
                                    Text(msg.text)
                                        .font(.system(size: 14))
                                        .foregroundStyle(.white)
                                        .padding(.horizontal, 14)
                                        .padding(.vertical, 10)
                                }
                                if !isUser { Spacer(minLength: 48) }
                            }

                            if !msg.suggestedGarmentIds.isEmpty {
                                let matched = viewModel.garments.filter { msg.suggestedGarmentIds.contains($0.id) }
                                if !matched.isEmpty {
                                    ScrollView(.horizontal, showsIndicators: false) {
                                        HStack(spacing: 10) {
                                            ForEach(matched) { g in
                                                Button {
                                                    fieldFocused = false
                                                    viewModel.selectGarmentForStudio(g)
                                                } label: {
                                                    AtelierLiquidGlassCard(cornerRadius: 16) {
                                                        VStack(alignment: .leading, spacing: 0) {
                                                            GarmentImageView(garment: g)
                                                                .frame(width: 130, height: 96)
                                                                .clipped()
                                                            VStack(alignment: .leading, spacing: 2) {
                                                                Text(g.brandName)
                                                                    .font(.system(size: 11.5, weight: .semibold))
                                                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                                                    .lineLimit(1)
                                                                Text("Tap to Try-On →")
                                                                    .font(.system(size: 10.5, weight: .bold))
                                                                    .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                                                            }
                                                            .padding(8)
                                                        }
                                                        .frame(width: 130)
                                                    }
                                                }
                                                .buttonStyle(.plain)
                                            }
                                        }
                                    }
                                }
                            }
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

            // Bottom Liquid Glass Input Bar
            LiquidGlassSurface(cornerRadius: 28, darkTinted: false, shadowRadius: 10) {
                HStack(spacing: 8) {
                    TextField(
                        "",
                        text: $inputText,
                        prompt: Text("Ask AI stylist for outfits, cuts, styles...")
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
                        viewModel.sendChatMessage(msg)
                    } label: {
                        LiquidGlassSurface(cornerRadius: 21, darkTinted: !inputText.trimmingCharacters(in: .whitespaces).isEmpty, shadowRadius: 4) {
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
}
