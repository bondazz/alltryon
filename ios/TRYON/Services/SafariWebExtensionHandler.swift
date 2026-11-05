import Foundation
import SafariServices

/// Safari Web Extension Handler for alltryon Lens.
/// Injects garment extraction scripts into supported fashion e-commerce websites (Zara, Trendyol, ASOS, Mango),
/// extracts high-resolution product imagery and lookbook meta tags, and sends the garment directly
/// to alltryon Virtual Try-On without manual image saving.
public class SafariWebExtensionHandler: NSObject, NSExtensionRequestHandling {

    public func beginRequest(with context: NSExtensionContext) {
        let item = context.inputItems.first as? NSExtensionItem
        let message = item?.userInfo?[SFExtensionMessageKey] as? [String: Any]

        guard let payload = message,
              let action = payload["action"] as? String else {
            respond(to: context, with: ["status": "error", "message": "Unknown action"])
            return
        }

        switch action {
        case "captureGarment":
            let imageURLString = payload["imageURL"] as? String
            let pageURLString = payload["pageURL"] as? String
            let garmentTitle = (payload["title"] as? String) ?? "Shopping Garment"

            handleWebGarmentCapture(imageURL: imageURLString, pageURL: pageURLString, title: garmentTitle) { success in
                self.respond(to: context, with: ["status": success ? "ok" : "failed"])
            }

        default:
            respond(to: context, with: ["status": "unsupported"])
        }
    }

    private func handleWebGarmentCapture(imageURL: String?, pageURL: String?, title: String, completion: @escaping (Boolean) -> Void) {
        guard let urlStr = imageURL, let url = URL(string: urlStr) else {
            completion(false)
            return
        }

        URLSession.shared.dataTask(with: url) { data, _, error in
            guard let data = data, error == nil,
                  let containerURL = AppGroupConfig.sharedContainerURL else {
                completion(false)
                return
            }

            let garmentId = UUID().uuidString
            let fileName = "\(garmentId).jpg"
            let fileURL = containerURL.appendingPathComponent(fileName)

            try? data.write(to: fileURL)

            let sharedPayload = SharedGarmentPayload(
                id: garmentId,
                sourceApp: "SafariExtension",
                sourceURL: pageURL,
                relativeImagePath: fileName
            )

            if let encoded = try? JSONEncoder().encode(sharedPayload) {
                AppGroupConfig.sharedUserDefaults?.set(encoded, forKey: AppGroupConfig.sharedGarmentKey)
                AppGroupConfig.sharedUserDefaults?.synchronize()
            }

            completion(true)
        }.resume()
    }

    private func respond(to context: NSExtensionContext, with responseData: [String: Any]) {
        let response = NSExtensionItem()
        response.userInfo = [SFExtensionMessageKey: responseData]
        context.completeRequest(returningItems: [response], completionHandler: nil)
    }
}
