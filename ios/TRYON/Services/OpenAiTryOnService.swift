import Foundation
#if canImport(UIKit)
import UIKit
#endif

public enum OpenAiConfig {
    public static var apiKey: String {
        if let env = ProcessInfo.processInfo.environment["OPENAI_API_KEY"], !env.isEmpty {
            return env
        }
        if let plistKey = Bundle.main.object(forInfoDictionaryKey: "OPENAI_API_KEY") as? String, !plistKey.isEmpty {
            return plistKey
        }
        return ""
    }
    // GPT-image-2.5 (sunburst primary + flare fallback): 1024x1536 medium = 343 output tokens (~$0.01029/gen)
    public static let primaryModel = "gpt-image-2.5-sunburst"
    public static let fallbackModel = "gpt-image-2.5-flare"
    public static let quality = "medium"
    public static let size = "1024x1536"
    public static let endpoint = "https://api.openai.com/v1/images/edits"
}

public final class OpenAiTryOnService: Sendable {
    public static let shared = OpenAiTryOnService()

    public init() {}

    /// Builds an ultra-precise virtual try-on prompt matching Android's master-anchor framing rules.
    public static func buildTryOnPrompt(
        isUpperBody: Bool,
        isMultiGarment: Bool,
        isSafeFallback: Bool = false
    ) -> String {
        let framingInstruction: String
        if isUpperBody {
            framingInstruction = "CRITICAL FRAMING RULE: Image 1 is strictly UPPER-BODY (waist-up/torso). The output MUST strictly preserve this exact upper-body crop and zoom. NEVER zoom out, never expand canvas, and never invent legs or lower-body parts. If the garment in Image 2 is full-length (e.g. dress, long coat, jumpsuit), only render the upper section of that garment that naturally falls within Image 1's visible upper-body framing."
        } else {
            framingInstruction = "CRITICAL FRAMING RULE: Image 1 is a FULL-BODY portrait. Maintain this full-length vertical scope, natural posture, and complete outfit drape."
        }

        let garmentTransferInstruction: String
        if isMultiGarment {
            garmentTransferInstruction = "VIRTUAL TRY-ON ENSEMBLE: Only replace existing clothing on the person in Image 1 with the coordinated ensemble from Image 2 and subsequent reference images. Faithfully transfer exact designs, colors, textile weaves, patterns, and silhouettes, naturally fitted to the person's body contours."
        } else {
            garmentTransferInstruction = "VIRTUAL TRY-ON TRANSFER: Only replace existing clothing on the person in Image 1 with the exact garment from Image 2. Faithfully transfer the exact garment design, colors, pattern, textile weave, collar, sleeves, and texture, naturally draped to the person's body contours."
        }

        if isSafeFallback {
            return "Commercial e-commerce fashion catalog product photography: Professional studio fashion lookbook. MASTER ANCHOR is Image 1. \(framingInstruction) Strictly preserve the original face, identity, hair, skin tone, and body posture from Image 1 with zero alteration. Only drape the selected clothing from Image 2 onto the person from Image 1. Tasteful, modest, high-fashion styling with clean studio lighting. Strictly non-suggestive, artistic, fully covered commercial fashion showcase."
        } else {
            return "High-end commercial fashion catalog editorial photography. MASTER REFERENCE ANCHOR: Image 1 is the primary anchor. The final image MUST strictly mirror the exact composition, camera angle, zoom level, crop boundary, aspect ratio, background environment, and visible body coverage of Image 1. \(framingInstruction) EXACT IDENTITY & POSTURE PRESERVATION: The person from Image 1 must remain 100% identical. Strictly preserve the original face, facial features, expressions, eye gaze, skin tone, hair style, hair color, body build, posture, and arm positions with zero modification. \(garmentTransferInstruction) GARMENT-ONLY EXTRACTION: Completely ignore any mannequin, hanger, flat surface, or external person present in garment reference images. Only extract the apparel piece itself. NATURAL DRAPING & LIGHTING: The garment must conform seamlessly to the model's body angle, pose, and natural fabric physics. Match the realistic lighting direction, ambient color tone, and shadows of Image 1. Professional commercial lookbook, crisp sharp textile details, tasteful and modest styling."
        }
    }

    public func generateTryOn(
        personImageData: Data,
        garmentImagesData: [Data],
        isUpperBody: Bool = false
    ) async throws -> Data {
        let prompt = Self.buildTryOnPrompt(
            isUpperBody: isUpperBody,
            isMultiGarment: garmentImagesData.count > 1,
            isSafeFallback: false
        )

        do {
            return try await callOpenAiEdits(
                model: OpenAiConfig.primaryModel,
                personData: personImageData,
                garmentsData: garmentImagesData,
                prompt: prompt
            )
        } catch {
            // Fallback to gpt-image-2.5-flare + safe catalog prompt
            let safePrompt = Self.buildTryOnPrompt(
                isUpperBody: isUpperBody,
                isMultiGarment: garmentImagesData.count > 1,
                isSafeFallback: true
            )
            return try await callOpenAiEdits(
                model: OpenAiConfig.fallbackModel,
                personData: personImageData,
                garmentsData: garmentImagesData,
                prompt: safePrompt
            )
        }
    }

    private func callOpenAiEdits(
        model: String,
        personData: Data,
        garmentsData: [Data],
        prompt: String
    ) async throws -> Data {
        guard let url = URL(string: OpenAiConfig.endpoint) else {
            throw URLError(.badURL)
        }

        let boundary = "Boundary-\(UUID().uuidString)"
        var body = Data()

        func appendField(_ name: String, value: String) {
            body.append(Data("--\(boundary)\r\n".utf8))
            body.append(Data("Content-Disposition: form-data; name=\"\(name)\"\r\n\r\n".utf8))
            body.append(Data("\(value)\r\n".utf8))
        }

        func appendImage(_ fieldName: String, filename: String, data: Data) {
            body.append(Data("--\(boundary)\r\n".utf8))
            body.append(Data("Content-Disposition: form-data; name=\"\(fieldName)\"; filename=\"\(filename)\"\r\n".utf8))
            body.append(Data("Content-Type: image/jpeg\r\n\r\n".utf8))
            body.append(data)
            body.append(Data("\r\n".utf8))
        }

        appendField("model", value: model)
        appendField("prompt", value: prompt)
        appendField("size", value: OpenAiConfig.size)
        appendField("quality", value: OpenAiConfig.quality)
        appendImage("image[]", filename: "model_portrait.jpg", data: personData)
        for (idx, gData) in garmentsData.prefix(3).enumerated() {
            appendImage("image[]", filename: "garment_\(idx + 1).jpg", data: gData)
        }
        body.append(Data("--\(boundary)--\r\n".utf8))

        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.timeoutInterval = 90
        request.setValue("Bearer \(OpenAiConfig.apiKey)", forHTTPHeaderField: "Authorization")
        request.setValue("multipart/form-data; boundary=\(boundary)", forHTTPHeaderField: "Content-Type")
        request.httpBody = body

        let (respData, response) = try await URLSession.shared.data(for: request)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            let code = (response as? HTTPURLResponse)?.statusCode ?? -1
            let text = String(data: respData, encoding: .utf8) ?? ""
            throw NSError(domain: "OpenAiTryOn", code: code, userInfo: [NSLocalizedDescriptionKey: "OpenAI error (\(code)): \(text)"])
        }

        guard let json = try JSONSerialization.jsonObject(with: respData) as? [String: Any],
              let dataArr = json["data"] as? [[String: Any]],
              let first = dataArr.first else {
            throw NSError(domain: "OpenAiTryOn", code: -2, userInfo: [NSLocalizedDescriptionKey: "Empty image response"])
        }

        if let b64 = first["b64_json"] as? String, let decoded = Data(base64Encoded: b64) {
            return decoded
        }
        if let urlStr = first["url"] as? String, let imgUrl = URL(string: urlStr) {
            let (imgBytes, _) = try await URLSession.shared.data(from: imgUrl)
            return imgBytes
        }

        throw NSError(domain: "OpenAiTryOn", code: -3, userInfo: [NSLocalizedDescriptionKey: "Unsupported OpenAI response format"])
    }
}
