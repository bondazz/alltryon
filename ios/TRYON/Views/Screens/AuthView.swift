import SwiftUI

/// Screen: Sign In / Sign Up / Forgot Password — 1:1 Parity with Android:
/// - Unified Burgundy -> White Liquid Glass Ambient Backdrop
/// - Dynamic logo (`AppBrandLogoView`) + localized eyebrow
/// - Burgundy Liquid Glass tab capsule
/// - Translucent Burgundy `LiquidGlassSurface` form card
/// - Real Supabase Auth + real Google OAuth deep-link flow (ZERO guest login)
public struct AuthView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n

    private enum AuthTab: CaseIterable {
        case signIn
        case signUp
        case forgot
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
                VStack(spacing: 0) {
                    Spacer().frame(height: 28)

                    AppBrandLogoView(logoUrl: viewModel.appConfig.logoUrl, height: 44)

                    Text(l10n.t(.homeEyebrow))
                        .font(.system(size: 10, weight: .semibold))
                        .foregroundStyle(Color.white.opacity(0.85))
                        .tracking(2.2)
                        .padding(.top, 6)

                    Spacer().frame(height: 24)

                    if activeTab != .forgot {
                        authTabSelector
                            .padding(.bottom, 18)
                    }

                    if let err = viewModel.authErrorMessage {
                        errorBanner(err)
                            .padding(.bottom, 14)
                    }

                    if let info = viewModel.authInfoMessage {
                        successBanner(info)
                            .padding(.bottom, 14)
                    }

                    LiquidGlassSurface(cornerRadius: 28, darkTinted: false, shadowRadius: 14) {
                        VStack(spacing: 14) {
                            Text(subtitleForTab)
                                .font(.system(size: 13))
                                .foregroundStyle(Color.white.opacity(0.76))
                                .padding(.bottom, 2)

                            if activeTab == .signUp {
                                darkGlassInput(
                                    label: l10n.t(.authFullNameLabel),
                                    placeholder: l10n.t(.authFullNamePlaceholder),
                                    text: $fullName,
                                    icon: "person",
                                    isPassword: false
                                )
                            }

                            darkGlassInput(
                                label: l10n.t(.authEmailLabel),
                                placeholder: "name@example.com",
                                text: $email,
                                icon: "envelope",
                                isPassword: false
                            )

                            if activeTab != .forgot {
                                darkGlassInput(
                                    label: l10n.t(.authPasswordLabel),
                                    placeholder: "••••••••",
                                    text: $password,
                                    icon: "lock",
                                    isPassword: true
                                )
                            }

                            if activeTab == .signIn {
                                HStack {
                                    Spacer()
                                    Button {
                                        withAnimation(.easeInOut(duration: 0.2)) {
                                            activeTab = .forgot
                                            viewModel.authErrorMessage = nil
                                            viewModel.authInfoMessage = nil
                                        }
                                    } label: {
                                        Text(l10n.t(.authForgotPassword))
                                            .font(.system(size: 12.5, weight: .medium))
                                            .foregroundStyle(Color(red: 0xC7 / 255, green: 0xBA / 255, blue: 0xA7 / 255))
                                    }
                                    .buttonStyle(.plain)
                                }
                            }

                            AtelierPrimaryButton(
                                viewModel.authLoading ? l10n.t(.authPleaseWait) : primaryButtonTitle,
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
                            .padding(.top, 6)

                            if activeTab != .forgot {
                                HStack(spacing: 12) {
                                    Rectangle().fill(Color.white.opacity(0.22)).frame(height: 0.8)
                                    Text(l10n.t(.authOrDivider))
                                        .font(.system(size: 12))
                                        .foregroundStyle(Color.white.opacity(0.68))
                                    Rectangle().fill(Color.white.opacity(0.22)).frame(height: 0.8)
                                }
                                .padding(.vertical, 4)

                                Button {
                                    viewModel.signInWithGoogle()
                                } label: {
                                    LiquidGlassSurface(cornerRadius: 24, darkTinted: true, shadowRadius: 0) {
                                        HStack(spacing: 10) {
                                            Text("G")
                                                .font(.system(size: 17, weight: .bold))
                                                .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                            Text(l10n.t(.profileSignInGoogle))
                                                .font(.system(size: 14.5, weight: .semibold))
                                                .foregroundStyle(.white)
                                        }
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 50)
                                    }
                                }
                                .buttonStyle(.plain)
                            } else {
                                Button {
                                    withAnimation { activeTab = .signIn }
                                } label: {
                                    Text(l10n.t(.authBackToSignIn))
                                        .font(.system(size: 13.5, weight: .semibold))
                                        .foregroundStyle(Color(red: 1.0, green: 0.84, blue: 0.89))
                                }
                                .buttonStyle(.plain)
                                .padding(.top, 4)
                            }
                        }
                        .padding(.horizontal, 18)
                        .padding(.vertical, 22)
                    }

                    Spacer().frame(height: 36)
                }
                .padding(.horizontal, 22)
            }
        }
    }

    private var authTabSelector: some View {
        LiquidGlassSurface(cornerRadius: 26, darkTinted: false, shadowRadius: 0) {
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
                        Text(tab == .signIn ? l10n.t(.authSignInTab) : l10n.t(.authSignUpTab))
                            .font(.system(size: 14, weight: selected ? .semibold : .medium))
                            .foregroundStyle(selected ? .white : Color.white.opacity(0.78))
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 11)
                            .background {
                                if selected {
                                    Capsule()
                                        .fill(
                                            LinearGradient(
                                                colors: [Color(red: 0x8A / 255, green: 0x24 / 255, blue: 0x40 / 255), Color(red: 0x47 / 255, green: 0x08 / 255, blue: 0x18 / 255)],
                                                startPoint: .top,
                                                endPoint: .bottom
                                            )
                                        )
                                        .overlay(Capsule().strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.80), lineWidth: 1))
                                }
                            }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(4)
        }
    }

    private var subtitleForTab: String {
        switch activeTab {
        case .signIn: return l10n.t(.authSignInSubtitle)
        case .signUp: return l10n.t(.authSignUpSubtitle)
        case .forgot: return l10n.t(.authForgotSubtitle)
        }
    }

    private var primaryButtonTitle: String {
        switch activeTab {
        case .signIn: return l10n.t(.authSignInTab)
        case .signUp: return l10n.t(.authCreateAccount)
        case .forgot: return l10n.t(.authSendResetLink)
        }
    }

    @ViewBuilder
    private func darkGlassInput(label: String, placeholder: String, text: Binding<String>, icon: String, isPassword: Bool) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label)
                .font(.system(size: 12, weight: .medium))
                .foregroundStyle(Color.white.opacity(0.84))

            HStack(spacing: 10) {
                Image(systemName: icon)
                    .font(.system(size: 15, weight: .medium))
                    .foregroundStyle(LiquidGlassPalette.burgundyRimBright)
                    .frame(width: 22)

                if isPassword && !showPassword {
                    SecureField(
                        "",
                        text: text,
                        prompt: Text(placeholder).foregroundStyle(Color.white.opacity(0.45))
                    )
                    .font(.system(size: 14.5))
                    .foregroundStyle(.white)
                } else {
                    TextField(
                        "",
                        text: text,
                        prompt: Text(placeholder).foregroundStyle(Color.white.opacity(0.45))
                    )
                    .font(.system(size: 14.5))
                    .foregroundStyle(.white)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                }

                if isPassword {
                    Button {
                        showPassword.toggle()
                    } label: {
                        Image(systemName: showPassword ? "eye.slash" : "eye")
                            .font(.system(size: 15))
                            .foregroundStyle(Color.white.opacity(0.72))
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 14)
            .frame(height: 50)
            .background(Color(red: 0x26 / 255, green: 0x04 / 255, blue: 0x0E / 255).opacity(0.55))
            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .strokeBorder(LiquidGlassPalette.burgundyRimBright.opacity(0.45), lineWidth: 1)
            )
        }
    }

    private func errorBanner(_ message: String) -> some View {
        HStack(spacing: 10) {
            Image(systemName: "exclamationmark.circle")
                .foregroundStyle(Color(red: 1.0, green: 0.42, blue: 0.42))
            Text(message)
                .font(.system(size: 12.5))
                .foregroundStyle(Color(red: 1.0, green: 0.83, blue: 0.83))
                .frame(maxWidth: .infinity, alignment: .leading)
            Button {
                viewModel.authErrorMessage = nil
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(Color(red: 1.0, green: 0.83, blue: 0.83))
            }
            .buttonStyle(.plain)
        }
        .padding(12)
        .background(Color(red: 0x3B / 255, green: 0x12 / 255, blue: 0x15 / 255).opacity(0.92))
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .strokeBorder(Color(red: 0xF4 / 255, green: 0x3F / 255, blue: 0x5E / 255).opacity(0.60), lineWidth: 1)
        )
    }

    private func successBanner(_ message: String) -> some View {
        HStack(spacing: 10) {
            Image(systemName: "checkmark.circle")
                .foregroundStyle(Color.green)
            Text(message)
                .font(.system(size: 12.5))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .padding(12)
        .background(Color(red: 0x0F / 255, green: 0x3A / 255, blue: 0x26 / 255).opacity(0.90))
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
    }
}
