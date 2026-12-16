import SwiftUI

/// Screen: Sign In / Sign Up / Forgot Password — Burgundy Liquid Glass Edition (NO Guest Login)
public struct AuthView: View {
    @Bindable public var viewModel: TryOnViewModel

    private enum AuthTab: String, CaseIterable {
        case signIn = "Daxil ol"
        case signUp = "Qeydiyyat"
        case forgot = "Şifrəni bərpa et"
    }

    @State private var activeTab: AuthTab = .signIn
    @State private var fullName: String = ""
    @State private var email: String = ""
    @State private var password: String = ""
    @State private var showPassword: Bool = false

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        ZStack {
            LiquidGlassAmbientBackdrop()

            ScrollView(showsIndicators: false) {
                VStack(spacing: 22) {
                    Spacer().frame(height: 24)

                    // Official Div-Free White Logo
                    Image("alltryon_logo_white")
                        .resizable()
                        .scaledToFit()
                        .frame(height: 44)

                    Text("Your digital fitting room")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundStyle(Color.white.opacity(0.84))
                        .tracking(0.8)

                    // Segmented Liquid Glass Auth Mode Tabs
                    LiquidGlassSurface(cornerRadius: 24, darkTinted: false, shadowRadius: 8) {
                        HStack(spacing: 4) {
                            ForEach([AuthTab.signIn, AuthTab.signUp], id: \.self) { tab in
                                let selected = activeTab == tab
                                Button {
                                    withAnimation(.spring(response: 0.28, dampingFraction: 0.78)) {
                                        activeTab = tab
                                        viewModel.authErrorMessage = nil
                                        viewModel.authInfoMessage = nil
                                    }
                                } label: {
                                    Text(tab.rawValue)
                                        .font(.system(size: 13.5, weight: selected ? .bold : .medium))
                                        .foregroundStyle(selected ? .white : LiquidGlassPalette.roseMutedText)
                                        .frame(maxWidth: .infinity)
                                        .padding(.vertical, 10)
                                        .background {
                                            if selected {
                                                Capsule()
                                                    .fill(Color.white.opacity(0.22))
                                                    .overlay(Capsule().strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.85), lineWidth: 0.8))
                                            }
                                        }
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(4)
                    }

                    // Main Frosted Liquid Glass Auth Card
                    AtelierLiquidGlassCard(cornerRadius: 26) {
                        VStack(spacing: 16) {
                            Text(activeTab.rawValue)
                                .font(.system(size: 20, weight: .bold))
                                .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                .frame(maxWidth: .infinity, alignment: .leading)

                            if activeTab == .signUp {
                                liquidGlassInput(title: "Ad və Soyad", text: $fullName, systemIcon: "person", isSecure: false)
                            }

                            liquidGlassInput(title: "E-poçt ünvanı", text: $email, systemIcon: "envelope", isSecure: false)

                            if activeTab != .forgot {
                                liquidGlassInput(title: "Şifrə", text: $password, systemIcon: "lock", isSecure: !showPassword)
                            }

                            if let err = viewModel.authErrorMessage {
                                Text(err)
                                    .font(.system(size: 12.5, weight: .medium))
                                    .foregroundStyle(Color.red)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                            }

                            if let info = viewModel.authInfoMessage {
                                Text(info)
                                    .font(.system(size: 12.5, weight: .medium))
                                    .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                            }

                            AtelierPrimaryButton(
                                viewModel.authLoading ? "Gözləyin..." : primaryButtonTitle,
                                isEnabled: !viewModel.authLoading
                            ) {
                                switch activeTab {
                                case .signIn:
                                    viewModel.signIn(email: email, password: password)
                                case .signUp:
                                    viewModel.signUp(fullName: fullName, email: email, password: password)
                                case .forgot:
                                    viewModel.resetPassword(email: email)
                                }
                            }

                            if activeTab == .signIn {
                                Button {
                                    withAnimation { activeTab = .forgot }
                                } label: {
                                    Text("Şifrəni unutmusunuz?")
                                        .font(.system(size: 13, weight: .semibold))
                                        .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                                }
                                .buttonStyle(.plain)
                            } else if activeTab == .forgot {
                                Button {
                                    withAnimation { activeTab = .signIn }
                                } label: {
                                    Text("Giriş səhifəsinə qayıt")
                                        .font(.system(size: 13, weight: .semibold))
                                        .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(20)
                    }

                    Spacer().frame(height: 24)
                }
                .padding(.horizontal, 20)
            }
        }
    }

    private var primaryButtonTitle: String {
        switch activeTab {
        case .signIn: return "Daxil ol"
        case .signUp: return "Hesab yarat"
        case .forgot: return "Bərpa linki göndər"
        }
    }

    @ViewBuilder
    private func liquidGlassInput(title: String, text: Binding<String>, systemIcon: String, isSecure: Bool) -> some View {
        HStack(spacing: 10) {
            Image(systemName: systemIcon)
                .font(.system(size: 15, weight: .medium))
                .foregroundStyle(LiquidGlassPalette.burgundyPrimary)
                .frame(width: 22)

            if isSecure {
                SecureField(title, text: text)
                    .font(.system(size: 14.5))
                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
            } else {
                TextField(title, text: text)
                    .font(.system(size: 14.5))
                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
            }
        }
        .padding(.horizontal, 14)
        .frame(height: 50)
        .background(Color.white.opacity(0.68))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.65), lineWidth: 1)
        )
    }
}
