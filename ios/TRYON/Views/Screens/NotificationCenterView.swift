import SwiftUI

/// Screen: Notification Center — Backed by live `alltryon_notifications` table:
/// - Rendered inside main shell so LiquidWaterBottomBar stays visible at all times
/// - Burgundy Liquid Glass header, mark-all-read button, notification cards, and unread dot
public struct NotificationCenterView: View {
    @Bindable public var viewModel: TryOnViewModel
    @Environment(LocalizationManager.self) private var l10n

    public init(viewModel: TryOnViewModel) {
        self.viewModel = viewModel
    }

    public var body: some View {
        VStack(spacing: 14) {
            HStack {
                HStack(spacing: 12) {
                    Button {
                        viewModel.showNotificationScreen = false
                    } label: {
                        LiquidGlassSurface(cornerRadius: 20, darkTinted: false, shadowRadius: 0) {
                            Image(systemName: "chevron.left")
                                .font(.system(size: 16, weight: .semibold))
                                .foregroundStyle(.white)
                                .frame(width: 40, height: 40)
                        }
                    }
                    .buttonStyle(.plain)

                    VStack(alignment: .leading, spacing: 1) {
                        Text(l10n.t(.notificationsTitle))
                            .font(.system(size: 22, weight: .bold))
                            .foregroundStyle(.white)
                        Text(l10n.t(.notificationsSubtitle))
                            .font(.system(size: 13))
                            .foregroundStyle(Color.white.opacity(0.82))
                    }
                }

                Spacer()

                if viewModel.unreadNotificationsCount > 0 {
                    Button {
                        viewModel.markAllNotificationsRead()
                    } label: {
                        LiquidGlassSurface(cornerRadius: 16, darkTinted: false, shadowRadius: 0) {
                            HStack(spacing: 4) {
                                Image(systemName: "checkmark.circle")
                                    .font(.system(size: 13, weight: .semibold))
                                    .foregroundStyle(.white)
                                Text(l10n.t(.notificationsMarkRead))
                                    .font(.system(size: 12, weight: .semibold))
                                    .foregroundStyle(.white)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 7)
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
            .padding(.top, 8)

            if viewModel.notifications.isEmpty {
                Spacer()
                VStack(spacing: 10) {
                    LiquidGlassSurface(cornerRadius: 32, darkTinted: false, shadowRadius: 0) {
                        Image(systemName: "bell.slash")
                            .font(.system(size: 28))
                            .foregroundStyle(.white)
                            .frame(width: 64, height: 64)
                    }
                    Text(l10n.t(.notificationsEmpty))
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(.white)
                }
                Spacer()
            } else {
                ScrollView(showsIndicators: false) {
                    VStack(spacing: 10) {
                        ForEach(viewModel.notifications) { notif in
                            Button {
                                viewModel.handleNotificationTap(notif)
                            } label: {
                                AtelierLiquidGlassCard(cornerRadius: 18) {
                                    HStack(alignment: .top, spacing: 12) {
                                        LiquidGlassSurface(cornerRadius: 20, darkTinted: !notif.isRead, shadowRadius: 0) {
                                            Image(systemName: iconName(for: notif.type))
                                                .font(.system(size: 16, weight: .semibold))
                                                .foregroundStyle(!notif.isRead ? Color(red: 1.0, green: 0.84, blue: 0.89) : .white)
                                                .frame(width: 40, height: 40)
                                        }

                                        VStack(alignment: .leading, spacing: 3) {
                                            HStack {
                                                Text(notif.title)
                                                    .font(.system(size: 14, weight: notif.isRead ? .medium : .semibold))
                                                    .foregroundStyle(LiquidGlassPalette.obsidianInk)
                                                Spacer()
                                                if !notif.isRead {
                                                    Circle()
                                                        .fill(LiquidGlassPalette.burgundyPrimary)
                                                        .frame(width: 8, height: 8)
                                                }
                                            }
                                            Text(notif.body)
                                                .font(.system(size: 13))
                                                .foregroundStyle(LiquidGlassPalette.mutedSlateInk)
                                                .multilineTextAlignment(.leading)
                                            if !notif.timeAgo.isEmpty {
                                                Text(notif.timeAgo)
                                                    .font(.system(size: 11))
                                                    .foregroundStyle(LiquidGlassPalette.mutedSlateInk.opacity(0.75))
                                                    .padding(.top, 2)
                                            }
                                        }
                                    }
                                    .padding(14)
                                }
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 108)
                }
                .refreshable {
                    await viewModel.loadNotifications()
                }
            }
        }
        .task {
            await viewModel.loadNotifications()
        }
    }

    private func iconName(for type: NotificationType) -> String {
        switch type {
        case .collection: return "hanger"
        case .tryOnReady: return "sparkles"
        case .stylist: return "bubble.left.and.bubble.right"
        case .system: return "info.circle"
        }
    }
}
