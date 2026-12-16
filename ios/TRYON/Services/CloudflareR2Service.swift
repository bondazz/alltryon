import Foundation
import CryptoKit

public enum CloudflareR2Config {
    public static let accountId = "2b079fb369cb232d35182f81120b85b1"
    public static let bucketName = "alltryon"
    public static let accessKeyId = "7eb1a4e526d8187483cefd4040e537f3"
    public static let secretAccessKey = "0b9a20328aedb31a10e4e9cea2ac2ec6cb606fabbf35dd14c0876ea1a00d805c"
    public static let s3Host = "\(accountId).r2.cloudflarestorage.com"
    public static let publicBaseUrl = "https://pub-b6436a97558e4936bfa0172221653cf7.r2.dev"
    public static let region = "auto"
    public static let service = "s3"
}

/// Pure Swift + CryptoKit AWS Signature Version 4 (SigV4) client for Cloudflare R2.
public final class CloudflareR2Service: Sendable {
    public static let shared = CloudflareR2Service()

    public init() {}

    /// Generates clean user-named R2 object key: e.g. `portraits/samir_miriyev_1797331669678.jpg`
    public func makeUserScopedKey(folder: String, displayName: String, ext: String = "jpg") -> String {
        let slug = displayName
            .lowercased()
            .folding(options: .diacriticInsensitive, locale: .current)
            .replacingOccurrences(of: "[^a-z0-9]+", with: "_", options: .regularExpression)
            .trimmingCharacters(in: CharacterSet(charactersIn: "_"))
        let safePrefix = slug.isEmpty ? "member" : slug
        let suffix = "\(Int(Date().timeIntervalSince1970 * 1000))\(Int.random(in: 100...999))"
        return "\(folder)/\(safePrefix)_\(suffix).\(ext)"
    }

    public func uploadFile(
        key: String,
        data: Data,
        mimeType: String = "image/jpeg"
    ) async throws -> String {
        let cleanKey = key.trimmingCharacters(in: CharacterSet(charactersIn: "/"))
        let host = CloudflareR2Config.s3Host
        let bucket = CloudflareR2Config.bucketName

        let now = Date()
        let amzFormatter = DateFormatter()
        amzFormatter.locale = Locale(identifier: "en_US_POSIX")
        amzFormatter.timeZone = TimeZone(secondsFromGMT: 0)
        amzFormatter.dateFormat = "yyyyMMdd'T'HHmmss'Z'"
        let amzDate = amzFormatter.string(from: now)

        let dateFormatter = DateFormatter()
        dateFormatter.locale = Locale(identifier: "en_US_POSIX")
        dateFormatter.timeZone = TimeZone(secondsFromGMT: 0)
        dateFormatter.dateFormat = "yyyyMMdd"
        let dateStamp = dateFormatter.string(from: now)

        let payloadHash = sha256Hex(data)
        let canonicalUri = "/\(bucket)/\(cleanKey)"
        let canonicalHeaders = "host:\(host)\nx-amz-content-sha256:\(payloadHash)\nx-amz-date:\(amzDate)\n"
        let signedHeaders = "host;x-amz-content-sha256;x-amz-date"

        let canonicalRequest = [
            "PUT",
            canonicalUri,
            "",
            canonicalHeaders,
            signedHeaders,
            payloadHash
        ].joined(separator: "\n")

        let algorithm = "AWS4-HMAC-SHA256"
        let credentialScope = "\(dateStamp)/\(CloudflareR2Config.region)/\(CloudflareR2Config.service)/aws4_request"
        let stringToSign = [
            algorithm,
            amzDate,
            credentialScope,
            sha256Hex(Data(canonicalRequest.utf8))
        ].joined(separator: "\n")

        let signingKey = deriveSigningKey(
            secretKey: CloudflareR2Config.secretAccessKey,
            dateStamp: dateStamp,
            region: CloudflareR2Config.region,
            service: CloudflareR2Config.service
        )
        let signature = hmacSha256Hex(key: signingKey, message: Data(stringToSign.utf8))

        let authHeader = "\(algorithm) Credential=\(CloudflareR2Config.accessKeyId)/\(credentialScope), SignedHeaders=\(signedHeaders), Signature=\(signature)"

        guard let url = URL(string: "https://\(host)/\(bucket)/\(cleanKey)") else {
            throw URLError(.badURL)
        }

        var request = URLRequest(url: url)
        request.httpMethod = "PUT"
        request.timeoutInterval = 45
        request.setValue(host, forHTTPHeaderField: "Host")
        request.setValue(amzDate, forHTTPHeaderField: "x-amz-date")
        request.setValue(payloadHash, forHTTPHeaderField: "x-amz-content-sha256")
        request.setValue(authHeader, forHTTPHeaderField: "Authorization")
        request.setValue(mimeType, forHTTPHeaderField: "Content-Type")
        request.httpBody = data

        let (respData, response) = try await URLSession.shared.data(for: request)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let code = (response as? HTTPURLResponse)?.statusCode ?? -1
            let body = String(data: respData, encoding: .utf8) ?? ""
            throw NSError(domain: "CloudflareR2", code: code, userInfo: [NSLocalizedDescriptionKey: "R2 upload failed (\(code)): \(body)"])
        }

        return "\(CloudflareR2Config.publicBaseUrl)/\(cleanKey)"
    }

    private func sha256Hex(_ data: Data) -> String {
        SHA256.hash(data: data).map { String(format: "%02x", $0) }.joined()
    }

    private func hmacSha256(key: Data, message: Data) -> Data {
        let symKey = SymmetricKey(data: key)
        let mac = HMAC<SHA256>.authenticationCode(for: message, using: symKey)
        return Data(mac)
    }

    private func hmacSha256Hex(key: Data, message: Data) -> String {
        hmacSha256(key: key, message: message).map { String(format: "%02x", $0) }.joined()
    }

    private func deriveSigningKey(secretKey: String, dateStamp: String, region: String, service: String) -> Data {
        let kDate = hmacSha256(key: Data(("AWS4" + secretKey).utf8), message: Data(dateStamp.utf8))
        let kRegion = hmacSha256(key: kDate, message: Data(region.utf8))
        let kService = hmacSha256(key: kRegion, message: Data(service.utf8))
        return hmacSha256(key: kService, message: Data("aws4_request".utf8))
    }
}
