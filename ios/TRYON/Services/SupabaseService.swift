import Foundation

public enum SupabaseConfig {
    public static let url = "https://vroszfbdcrnxwlehvtbf.supabase.co"
    public static let anonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZyb3N6ZmJkY3JueHdsZWh2dGJmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYzNTM0MzIsImV4cCI6MjExMTkyOTQzMn0.AcemJkfFCww9HJmLA7Ctln2PZAQylkDzV9GKwND4IL0"
    public static let googleOAuthURL = "https://vroszfbdcrnxwlehvtbf.supabase.co/auth/v1/authorize?provider=google&redirect_to=alltryon%3A%2F%2Fauth-callback"
}

public struct SupabaseAuthSession: Sendable {
    public let accessToken: String
    public let refreshToken: String?
    public let userId: String
    public let email: String
    public let fullName: String

    public init(
        accessToken: String,
        refreshToken: String? = nil,
        userId: String,
        email: String,
        fullName: String
    ) {
        self.accessToken = accessToken
        self.refreshToken = refreshToken
        self.userId = userId
        self.email = email
        self.fullName = fullName
    }
}

public final class SupabaseService: Sendable {
    public static let shared = SupabaseService()

    public init() {}

    private func makeRequest(path: String, method: String = "GET", accessToken: String? = nil) throws -> URLRequest {
        guard let url = URL(string: "\(SupabaseConfig.url)\(path)") else {
            throw URLError(.badURL)
        }
        var req = URLRequest(url: url)
        req.httpMethod = method
        req.timeoutInterval = 25
        req.setValue(SupabaseConfig.anonKey, forHTTPHeaderField: "apikey")
        let bearer = (accessToken?.isEmpty == false) ? accessToken! : SupabaseConfig.anonKey
        req.setValue("Bearer \(bearer)", forHTTPHeaderField: "Authorization")
        req.setValue("application/json", forHTTPHeaderField: "Accept")
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        return req
    }

    // MARK: - Auth (Sign In, Sign Up, OAuth User Fetch, Password Recovery)

    public func signIn(email: String, password: String) async throws -> SupabaseAuthSession {
        var req = try makeRequest(path: "/auth/v1/token?grant_type=password", method: "POST")
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "email": email.trimmingCharacters(in: .whitespacesAndNewlines),
            "password": password
        ])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let json = try JSONSerialization.jsonObject(with: data) as? [String: Any],
              let token = json["access_token"] as? String,
              let user = json["user"] as? [String: Any],
              let userId = user["id"] as? String else {
            let errMsg = extractErrorMessage(from: data) ?? "Authentication failed"
            throw NSError(domain: "AuthService", code: 401, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        let refreshToken = json["refresh_token"] as? String
        let meta = user["user_metadata"] as? [String: Any]
        let resolvedEmail = (user["email"] as? String) ?? email.trimmingCharacters(in: .whitespacesAndNewlines)
        let name = (meta?["full_name"] as? String)
            ?? (meta?["name"] as? String)
            ?? resolvedEmail.components(separatedBy: "@").first
            ?? "Member"
        return SupabaseAuthSession(
            accessToken: token,
            refreshToken: refreshToken,
            userId: userId,
            email: resolvedEmail,
            fullName: name
        )
    }

    public func signUp(fullName: String, email: String, password: String) async throws -> SupabaseAuthSession {
        var req = try makeRequest(path: "/auth/v1/signup", method: "POST")
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "email": email.trimmingCharacters(in: .whitespacesAndNewlines),
            "password": password,
            "data": ["full_name": fullName.trimmingCharacters(in: .whitespacesAndNewlines)]
        ])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let json = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            let errMsg = extractErrorMessage(from: data) ?? "Registration failed"
            throw NSError(domain: "AuthService", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        let token = (json["access_token"] as? String) ?? ""
        let refreshToken = json["refresh_token"] as? String
        let user = (json["user"] as? [String: Any]) ?? json
        guard let userId = user["id"] as? String, !userId.isEmpty else {
            let errMsg = extractErrorMessage(from: data) ?? "Registration failed"
            throw NSError(domain: "AuthService", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        // If Supabase returned no access_token (e.g. confirm-email disabled vs enabled), attempt immediate signIn
        if token.isEmpty {
            if let signedIn = try? await signIn(email: email, password: password) {
                return signedIn
            }
            throw NSError(
                domain: "AuthService",
                code: 202,
                userInfo: [NSLocalizedDescriptionKey: "Please confirm your email address, then sign in."]
            )
        }

        return SupabaseAuthSession(
            accessToken: token,
            refreshToken: refreshToken,
            userId: userId,
            email: email.trimmingCharacters(in: .whitespacesAndNewlines),
            fullName: fullName.trimmingCharacters(in: .whitespacesAndNewlines)
        )
    }

    public func fetchUserFromAccessToken(accessToken: String, refreshToken: String? = nil) async throws -> SupabaseAuthSession {
        let req = try makeRequest(path: "/auth/v1/user", method: "GET", accessToken: accessToken)
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let user = try JSONSerialization.jsonObject(with: data) as? [String: Any],
              let userId = user["id"] as? String else {
            let errMsg = extractErrorMessage(from: data) ?? "Session verification failed"
            throw NSError(domain: "AuthService", code: 401, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        let email = (user["email"] as? String) ?? ""
        let meta = user["user_metadata"] as? [String: Any]
        let name = (meta?["full_name"] as? String)
            ?? (meta?["name"] as? String)
            ?? email.components(separatedBy: "@").first
            ?? "Member"
        return SupabaseAuthSession(
            accessToken: accessToken,
            refreshToken: refreshToken,
            userId: userId,
            email: email,
            fullName: name
        )
    }

    public func resetPassword(email: String) async throws {
        var req = try makeRequest(path: "/auth/v1/recover", method: "POST")
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "email": email.trimmingCharacters(in: .whitespacesAndNewlines)
        ])
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = extractErrorMessage(from: data) ?? "Password recovery failed"
            throw NSError(domain: "AuthService", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
    }

    // MARK: - User Profile (Read + Safe Non-Billing Sync)

    public func fetchProfile(userId: String, accessToken: String?) async -> UserProfileRecord? {
        do {
            let encoded = userId.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? userId
            let req = try makeRequest(path: "/rest/v1/alltryon_profiles?id=eq.\(encoded)&select=*", method: "GET", accessToken: accessToken)
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]],
                  let row = arr.first else {
                return nil
            }
            return parseProfile(row)
        } catch {
            return nil
        }
    }

    /// Upserts ONLY safe user preference fields. NEVER sends subscription_plan, free_tryon_remaining, or is_admin!
    public func upsertProfilePreferences(
        userId: String,
        email: String,
        fullName: String,
        avatarIndex: Int,
        autoDelete24h: Bool,
        accessToken: String?
    ) async {
        do {
            var req = try makeRequest(path: "/rest/v1/alltryon_profiles", method: "POST", accessToken: accessToken)
            req.setValue("resolution=merge-duplicates", forHTTPHeaderField: "Prefer")
            req.httpBody = try JSONSerialization.data(withJSONObject: [
                "id": userId,
                "email": email,
                "full_name": fullName,
                "avatar_index": avatarIndex,
                "auto_delete_24h": autoDelete24h
            ])
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    // MARK: - Server-Side Tamper-Proof Credit RPC

    public func consumeTryOnCredit(accessToken: String?) async throws -> CreditConsumeResult {
        var req = try makeRequest(path: "/rest/v1/rpc/alltryon_consume_tryon_credit", method: "POST", accessToken: accessToken)
        req.httpBody = Data("{}".utf8)

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let json = try JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            let errMsg = extractErrorMessage(from: data) ?? "Credit check failed"
            throw NSError(domain: "CreditRPC", code: 403, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        let allowed = (json["allowed"] as? Bool) ?? false
        let unlimited = (json["unlimited"] as? Bool) ?? false
        let remaining = (json["remaining"] as? Int) ?? 0
        let plan = (json["plan"] as? String) ?? "free"
        let reason = json["reason"] as? String
        return CreditConsumeResult(
            allowed: allowed,
            unlimited: unlimited,
            remaining: remaining,
            plan: plan,
            reason: reason
        )
    }

    // MARK: - Epoint.az Edge Function (Create & Verify)

    public func createEpointPayment(
        planTier: String,
        language: String,
        accessToken: String?
    ) async throws -> EpointCreateResponse {
        let epLang: String
        switch language.lowercased() {
        case "az", "en", "ru": epLang = language.lowercased()
        default: epLang = "az"
        }

        var req = try makeRequest(path: "/functions/v1/epoint-payment", method: "POST", accessToken: accessToken)
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "action": "create",
            "plan_tier": planTier,
            "language": epLang
        ])

        let (data, response) = try await URLSession.shared.data(for: req)
        let json = (try? JSONSerialization.jsonObject(with: data) as? [String: Any]) ?? [:]
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              (json["ok"] as? Bool) == true else {
            let errMsg = (json["error"] as? String) ?? extractErrorMessage(from: data) ?? "Payment initialization failed"
            return EpointCreateResponse(ok: false, error: errMsg)
        }

        return EpointCreateResponse(
            ok: true,
            orderId: json["order_id"] as? String,
            transaction: json["transaction"] as? String,
            redirectUrl: json["redirect_url"] as? String,
            amountAzn: parseDouble(json["amount_azn"]),
            currency: json["currency"] as? String
        )
    }

    public func verifyEpointPayment(
        orderId: String,
        accessToken: String?
    ) async throws -> EpointVerifyResponse {
        var req = try makeRequest(path: "/functions/v1/epoint-payment", method: "POST", accessToken: accessToken)
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "action": "verify",
            "order_id": orderId
        ])

        let (data, response) = try await URLSession.shared.data(for: req)
        let json = (try? JSONSerialization.jsonObject(with: data) as? [String: Any]) ?? [:]
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = (json["error"] as? String) ?? extractErrorMessage(from: data) ?? "Payment verification failed"
            return EpointVerifyResponse(ok: false, paid: false, error: errMsg)
        }

        return EpointVerifyResponse(
            ok: (json["ok"] as? Bool) ?? true,
            paid: (json["paid"] as? Bool) ?? false,
            planTier: json["plan_tier"] as? String,
            expiresAt: json["expires_at"] as? String,
            error: json["error"] as? String
        )
    }

    // MARK: - App Config (Dynamic Branding & Pricing)

    public func fetchAppConfig(accessToken: String? = nil) async -> AppConfigRecord {
        do {
            let req = try makeRequest(path: "/rest/v1/alltryon_app_config?id=eq.1&select=*", method: "GET", accessToken: accessToken)
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]],
                  let row = arr.first else {
                return .default
            }
            return AppConfigRecord(
                logoUrl: nonEmptyString(row["logo_url"]),
                androidIconUrl: nonEmptyString(row["android_icon_url"]),
                iosIconUrl: nonEmptyString(row["ios_icon_url"]),
                weeklyPriceAzn: parseDouble(row["weekly_price_azn"]) ?? 1.0,
                monthlyPriceAzn: parseDouble(row["monthly_price_azn"]) ?? 1.0,
                yearlyPriceAzn: parseDouble(row["yearly_price_azn"]) ?? 1.0,
                freeCreditsDefault: (row["free_credits_default"] as? Int) ?? 5
            )
        } catch {
            return .default
        }
    }

    public func adminUpdateAppConfig(_ config: AppConfigRecord, accessToken: String?) async throws {
        var req = try makeRequest(path: "/rest/v1/alltryon_app_config?id=eq.1", method: "PATCH", accessToken: accessToken)
        var body: [String: Any] = [
            "weekly_price_azn": config.weeklyPriceAzn,
            "monthly_price_azn": config.monthlyPriceAzn,
            "yearly_price_azn": config.yearlyPriceAzn,
            "free_credits_default": config.freeCreditsDefault
        ]
        if let logo = config.logoUrl { body["logo_url"] = logo }
        if let androidIcon = config.androidIconUrl { body["android_icon_url"] = androidIcon }
        if let iosIcon = config.iosIconUrl { body["ios_icon_url"] = iosIcon }

        req.httpBody = try JSONSerialization.data(withJSONObject: body)
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = extractErrorMessage(from: data) ?? "Failed to update config"
            throw NSError(domain: "AdminConfig", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
    }

    // MARK: - Notifications

    public func fetchNotifications(userId: String, accessToken: String?) async -> [AppNotification] {
        do {
            let encoded = userId.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? userId
            let path = "/rest/v1/alltryon_notifications?or=(user_id.is.null,user_id.eq.\(encoded))&order=created_at.desc&limit=50"
            let req = try makeRequest(path: path, method: "GET", accessToken: accessToken)
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return []
            }
            return arr.compactMap { row -> AppNotification? in
                guard let id = row["id"] as? String,
                      let title = row["title"] as? String,
                      let body = row["body"] as? String else { return nil }
                let typeRaw = (row["type"] as? String)?.uppercased() ?? "SYSTEM"
                let type = NotificationType(rawValue: typeRaw) ?? .system
                let targetTab = (row["target_tab"] as? String) ?? "home"
                let isRead = (row["is_read"] as? Bool) ?? false
                let createdAt = (row["created_at"] as? String) ?? ""
                return AppNotification(
                    id: id,
                    title: title,
                    body: body,
                    timeAgo: formatShortTimestamp(createdAt),
                    type: type,
                    targetTab: targetTab,
                    isRead: isRead
                )
            }
        } catch {
            return []
        }
    }

    public func markNotificationRead(id: String, accessToken: String?) async {
        do {
            let encoded = id.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? id
            var req = try makeRequest(path: "/rest/v1/alltryon_notifications?id=eq.\(encoded)", method: "PATCH", accessToken: accessToken)
            req.httpBody = try JSONSerialization.data(withJSONObject: ["is_read": true])
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    public func adminSendNotification(
        userId: String?,
        title: String,
        body: String,
        type: String = "SYSTEM",
        targetTab: String = "home",
        accessToken: String?
    ) async throws {
        var req = try makeRequest(path: "/rest/v1/alltryon_notifications", method: "POST", accessToken: accessToken)
        var payload: [String: Any] = [
            "title": title,
            "body": body,
            "type": type,
            "target_tab": targetTab,
            "is_read": false
        ]
        if let uid = userId, !uid.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            payload["user_id"] = uid.trimmingCharacters(in: .whitespacesAndNewlines)
        }
        req.httpBody = try JSONSerialization.data(withJSONObject: payload)
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = extractErrorMessage(from: data) ?? "Failed to send notification"
            throw NSError(domain: "AdminNotif", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
    }

    // MARK: - Live Support Tickets & Messages

    public func fetchSupportTickets(userId: String, isAdmin: Bool, accessToken: String?) async -> [SupportTicket] {
        do {
            let filter: String
            if isAdmin {
                filter = "order=updated_at.desc&limit=100"
            } else {
                let encoded = userId.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? userId
                filter = "user_id=eq.\(encoded)&order=updated_at.desc&limit=50"
            }
            let req = try makeRequest(path: "/rest/v1/alltryon_support_tickets?\(filter)", method: "GET", accessToken: accessToken)
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return []
            }
            return arr.compactMap(parseSupportTicket)
        } catch {
            return []
        }
    }

    public func createSupportTicket(
        userId: String,
        userEmail: String,
        userName: String,
        subject: String,
        initialMessage: String,
        accessToken: String?
    ) async throws -> SupportTicket {
        var req = try makeRequest(path: "/rest/v1/alltryon_support_tickets", method: "POST", accessToken: accessToken)
        req.setValue("return=representation", forHTTPHeaderField: "Prefer")
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "user_id": userId,
            "user_email": userEmail,
            "user_name": userName,
            "subject": subject,
            "status": "open"
        ])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]],
              let first = arr.first,
              let ticket = parseSupportTicket(first) else {
            let errMsg = extractErrorMessage(from: data) ?? "Could not create support ticket"
            throw NSError(domain: "SupportTicket", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        if !initialMessage.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            _ = try? await sendSupportMessage(
                ticketId: ticket.id,
                senderId: userId,
                senderRole: "user",
                body: initialMessage,
                accessToken: accessToken
            )
        }
        return ticket
    }

    public func fetchSupportMessages(ticketId: String, accessToken: String?) async -> [SupportMessage] {
        do {
            let encoded = ticketId.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ticketId
            let req = try makeRequest(
                path: "/rest/v1/alltryon_support_messages?ticket_id=eq.\(encoded)&order=created_at.asc&limit=200",
                method: "GET",
                accessToken: accessToken
            )
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return []
            }
            return arr.compactMap(parseSupportMessage)
        } catch {
            return []
        }
    }

    public func sendSupportMessage(
        ticketId: String,
        senderId: String,
        senderRole: String,
        body: String,
        accessToken: String?
    ) async throws -> SupportMessage {
        var req = try makeRequest(path: "/rest/v1/alltryon_support_messages", method: "POST", accessToken: accessToken)
        req.setValue("return=representation", forHTTPHeaderField: "Prefer")
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "ticket_id": ticketId,
            "sender_id": senderId,
            "sender_role": senderRole,
            "body": body
        ])

        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
              let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]],
              let first = arr.first,
              let message = parseSupportMessage(first) else {
            let errMsg = extractErrorMessage(from: data) ?? "Could not send message"
            throw NSError(domain: "SupportMessage", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
        return message
    }

    public func adminUpdateTicketStatus(ticketId: String, status: String, accessToken: String?) async throws {
        let encoded = ticketId.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ticketId
        var req = try makeRequest(path: "/rest/v1/alltryon_support_tickets?id=eq.\(encoded)", method: "PATCH", accessToken: accessToken)
        req.httpBody = try JSONSerialization.data(withJSONObject: ["status": status])
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = extractErrorMessage(from: data) ?? "Could not update ticket status"
            throw NSError(domain: "SupportTicket", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
    }

    // MARK: - Admin Users & Payments

    public func adminFetchAllProfiles(accessToken: String?) async -> [UserProfileRecord] {
        do {
            let req = try makeRequest(path: "/rest/v1/alltryon_profiles?order=created_at.desc&limit=200", method: "GET", accessToken: accessToken)
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return []
            }
            return arr.compactMap(parseProfile)
        } catch {
            return []
        }
    }

    public func adminFetchAllPayments(accessToken: String?) async -> [PaymentRecord] {
        do {
            let req = try makeRequest(path: "/rest/v1/alltryon_payments?order=created_at.desc&limit=100", method: "GET", accessToken: accessToken)
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode),
                  let arr = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] else {
                return []
            }
            return arr.compactMap { row -> PaymentRecord? in
                guard let id = row["id"] as? String,
                      let userId = row["user_id"] as? String,
                      let orderId = row["order_id"] as? String else { return nil }
                return PaymentRecord(
                    id: id,
                    userId: userId,
                    orderId: orderId,
                    transactionId: row["transaction_id"] as? String,
                    planTier: (row["plan_tier"] as? String) ?? "monthly",
                    amountAzn: parseDouble(row["amount_azn"]) ?? 1.0,
                    currency: (row["currency"] as? String) ?? "AZN",
                    status: (row["status"] as? String) ?? "pending",
                    createdAt: (row["created_at"] as? String) ?? "",
                    verifiedAt: row["verified_at"] as? String
                )
            }
        } catch {
            return []
        }
    }

    public func adminUpdateUserProfile(
        userId: String,
        subscriptionPlan: String,
        freeTryonRemaining: Int,
        accessToken: String?
    ) async throws {
        let encoded = userId.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? userId
        var req = try makeRequest(path: "/rest/v1/alltryon_profiles?id=eq.\(encoded)", method: "PATCH", accessToken: accessToken)
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "subscription_plan": subscriptionPlan,
            "free_tryon_remaining": max(0, freeTryonRemaining)
        ])
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = extractErrorMessage(from: data) ?? "Could not update user plan"
            throw NSError(domain: "AdminUsers", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
    }

    // MARK: - Portraits CRUD

    public func insertPortrait(
        id: String,
        userId: String,
        title: String,
        imageUrl: String,
        accessToken: String? = nil
    ) async {
        do {
            var req = try makeRequest(path: "/rest/v1/alltryon_portraits", method: "POST", accessToken: accessToken)
            req.setValue("resolution=merge-duplicates", forHTTPHeaderField: "Prefer")
            req.httpBody = try JSONSerialization.data(withJSONObject: [
                "id": id,
                "user_id": userId,
                "title": title,
                "image_url": imageUrl
            ])
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    public func deletePortrait(id: String, accessToken: String? = nil) async {
        do {
            let encoded = id.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? id
            let req = try makeRequest(path: "/rest/v1/alltryon_portraits?id=eq.\(encoded)", method: "DELETE", accessToken: accessToken)
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    // MARK: - Garments CRUD

    public func insertGarment(
        id: String,
        userId: String,
        title: String,
        imageUrl: String,
        isFavorite: Bool = false,
        accessToken: String? = nil
    ) async {
        do {
            var req = try makeRequest(path: "/rest/v1/alltryon_garments", method: "POST", accessToken: accessToken)
            req.setValue("resolution=merge-duplicates", forHTTPHeaderField: "Prefer")
            req.httpBody = try JSONSerialization.data(withJSONObject: [
                "id": id,
                "user_id": userId,
                "title": title,
                "image_url": imageUrl,
                "is_favorite": isFavorite
            ])
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    public func deleteGarment(id: String, accessToken: String? = nil) async {
        do {
            let encoded = id.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? id
            let req = try makeRequest(path: "/rest/v1/alltryon_garments?id=eq.\(encoded)", method: "DELETE", accessToken: accessToken)
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    // MARK: - Try-On Results CRUD

    public func insertTryOnResult(
        id: String,
        userId: String,
        portraitId: String,
        garmentId: String,
        resultImageUrl: String,
        accessToken: String? = nil
    ) async {
        do {
            var req = try makeRequest(path: "/rest/v1/alltryon_results", method: "POST", accessToken: accessToken)
            req.setValue("resolution=merge-duplicates", forHTTPHeaderField: "Prefer")
            req.httpBody = try JSONSerialization.data(withJSONObject: [
                "id": id,
                "user_id": userId,
                "portrait_id": portraitId,
                "garment_id": garmentId,
                "result_image_url": resultImageUrl
            ])
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
    }

    // MARK: - JSON Parsing Helpers

    private func parseProfile(_ row: [String: Any]) -> UserProfileRecord? {
        guard let id = row["id"] as? String else { return nil }
        return UserProfileRecord(
            id: id,
            email: (row["email"] as? String) ?? "",
            fullName: (row["full_name"] as? String) ?? "Member",
            avatarIndex: (row["avatar_index"] as? Int) ?? 1,
            autoDelete24h: (row["auto_delete_24h"] as? Bool) ?? false,
            freeTryonRemaining: (row["free_tryon_remaining"] as? Int) ?? 5,
            subscriptionPlan: (row["subscription_plan"] as? String) ?? "free",
            subscriptionExpiresAt: nonEmptyString(row["subscription_expires_at"]),
            isAdmin: (row["is_admin"] as? Bool) ?? false,
            createdAt: (row["created_at"] as? String) ?? ""
        )
    }

    private func parseSupportTicket(_ row: [String: Any]) -> SupportTicket? {
        guard let id = row["id"] as? String,
              let userId = row["user_id"] as? String,
              let subject = row["subject"] as? String else { return nil }
        return SupportTicket(
            id: id,
            userId: userId,
            userEmail: (row["user_email"] as? String) ?? "",
            userName: (row["user_name"] as? String) ?? "Member",
            subject: subject,
            status: (row["status"] as? String) ?? "open",
            createdAt: (row["created_at"] as? String) ?? "",
            updatedAt: (row["updated_at"] as? String) ?? ""
        )
    }

    private func parseSupportMessage(_ row: [String: Any]) -> SupportMessage? {
        guard let id = row["id"] as? String,
              let ticketId = row["ticket_id"] as? String,
              let body = row["body"] as? String else { return nil }
        return SupportMessage(
            id: id,
            ticketId: ticketId,
            senderId: (row["sender_id"] as? String) ?? "",
            senderRole: (row["sender_role"] as? String) ?? "user",
            body: body,
            createdAt: (row["created_at"] as? String) ?? ""
        )
    }

    private func parseDouble(_ value: Any?) -> Double? {
        if let d = value as? Double { return d }
        if let i = value as? Int { return Double(i) }
        if let s = value as? String { return Double(s) }
        return nil
    }

    private func nonEmptyString(_ value: Any?) -> String? {
        guard let s = value as? String else { return nil }
        let trimmed = s.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? nil : trimmed
    }

    private func formatShortTimestamp(_ iso: String) -> String {
        guard !iso.isEmpty else { return "" }
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        let date = formatter.date(from: iso) ?? ISO8601DateFormatter().date(from: iso)
        guard let date else { return String(iso.prefix(16)).replacingOccurrences(of: "T", with: " ") }
        let out = DateFormatter()
        out.dateFormat = "dd.MM HH:mm"
        return out.string(from: date)
    }

    private func extractErrorMessage(from data: Data) -> String? {
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else { return nil }
        return (json["error_description"] as? String)
            ?? (json["msg"] as? String)
            ?? (json["message"] as? String)
            ?? (json["error"] as? String)
    }
}
