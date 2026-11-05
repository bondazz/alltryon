import Foundation
import Security

/// Native Keychain wrapper using Apple's `Security` framework (`SecItemAdd`, `SecItemCopyMatching`, `SecItemDelete`)
/// for storing authentication tokens and user session secrets encrypted at rest.
public final class KeychainService: Sendable {
    public static let shared = KeychainService()

    private let serviceIdentifier = "com.tryon.atelier.ios.keychain"

    public init() {}

    @discardableResult
    public func saveToken(_ token: String, for account: String = "auth_jwt") -> Bool {
        guard let data = token.data(using: .utf8) else { return false }
        deleteToken(for: account)

        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: serviceIdentifier,
            kSecAttrAccount as String: account,
            kSecValueData as String: data,
            kSecAttrAccessible as String: kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
        ]

        let status = SecItemAdd(query as CFDictionary, nil)
        return status == errSecSuccess
    }

    public func readToken(for account: String = "auth_jwt") -> String? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: serviceIdentifier,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne
        ]

        var item: CFTypeRef?
        let status = SecItemCopyMatching(query as CFDictionary, &item)
        guard status == errSecSuccess,
              let data = item as? Data,
              let token = String(data: data, encoding: .utf8) else {
            return nil
        }
        return token
    }

    @discardableResult
    public func deleteToken(for account: String = "auth_jwt") -> Bool {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: serviceIdentifier,
            kSecAttrAccount as String: account
        ]
        let status = SecItemDelete(query as CFDictionary)
        return status == errSecSuccess || status == errSecItemNotFound
    }
}
