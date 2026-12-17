import Foundation

public enum SupabaseConfig {
    public static let url = "https://vroszfbdcrnxwlehvtbf.supabase.co"
    public static let anonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZyb3N6ZmJkY3JueHdsZWh2dGJmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYzNTM0MzIsImV4cCI6MjExMTkyOTQzMn0.AcemJkfFCww9HJmLA7Ctln2PZAQylkDzV9GKwND4IL0"
}

public struct SupabaseAuthSession: Sendable {
    public let accessToken: String
    public let userId: String
    public let email: String
    public let fullName: String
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
        req.setValue("Bearer \(accessToken ?? SupabaseConfig.anonKey)", forHTTPHeaderField: "Authorization")
        req.setValue("application/json", forHTTPHeaderField: "Accept")
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        return req
    }

    // MARK: - Auth (Sign In, Sign Up, Password Recovery — Zero Guest Login)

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
            let errMsg = extractErrorMessage(from: data) ?? "Daxil olma uğursuz oldu"
            throw NSError(domain: "SupabaseAuth", code: 401, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        let meta = user["user_metadata"] as? [String: Any]
        let name = (meta?["full_name"] as? String) ?? email.components(separatedBy: "@").first ?? "Atelier Member"
        return SupabaseAuthSession(accessToken: token, userId: userId, email: email, fullName: name)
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
            let errMsg = extractErrorMessage(from: data) ?? "Qeydiyyat uğursuz oldu"
            throw NSError(domain: "SupabaseAuth", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }

        let token = (json["access_token"] as? String) ?? ""
        let user = (json["user"] as? [String: Any]) ?? json
        let userId = (user["id"] as? String) ?? UUID().uuidString
        return SupabaseAuthSession(accessToken: token, userId: userId, email: email, fullName: fullName)
    }

    public func resetPassword(email: String) async throws {
        var req = try makeRequest(path: "/auth/v1/recover", method: "POST")
        req.httpBody = try JSONSerialization.data(withJSONObject: [
            "email": email.trimmingCharacters(in: .whitespacesAndNewlines)
        ])
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let errMsg = extractErrorMessage(from: data) ?? "Şifrə bərpa linki göndərilə bilmədi"
            throw NSError(domain: "SupabaseAuth", code: 400, userInfo: [NSLocalizedDescriptionKey: errMsg])
        }
    }

    // MARK: - User Profile Sync

    public func syncUserProfile(
        userId: String,
        fullName: String,
        languageCode: String,
        themePreference: String,
        avatarPresetIndex: Int,
        autoDelete24h: Bool,
        freeTryOnRemaining: Int = 5,
        subscriptionPlan: String = "free",
        accessToken: String? = nil
    ) async {
        do {
            var req = try makeRequest(path: "/rest/v1/alltryon_profiles", method: "POST", accessToken: accessToken)
            req.setValue("resolution=merge-duplicates", forHTTPHeaderField: "Prefer")
            req.httpBody = try JSONSerialization.data(withJSONObject: [
                "id": userId,
                "full_name": fullName,
                "preferred_language": languageCode,
                "theme_preference": themePreference,
                "avatar_preset_index": avatarPresetIndex,
                "auto_delete_24h": autoDelete24h,
                "free_tryon_remaining": freeTryOnRemaining,
                "subscription_plan": subscriptionPlan
            ])
            _ = try? await URLSession.shared.data(for: req)
        } catch {}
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
            let req = try makeRequest(path: "/rest/v1/alltryon_portraits?id=eq.\(id)", method: "DELETE", accessToken: accessToken)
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
            let req = try makeRequest(path: "/rest/v1/alltryon_garments?id=eq.\(id)", method: "DELETE", accessToken: accessToken)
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

    private func extractErrorMessage(from data: Data) -> String? {
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else { return nil }
        return (json["error_description"] as? String)
            ?? (json["msg"] as? String)
            ?? (json["message"] as? String)
    }
}
