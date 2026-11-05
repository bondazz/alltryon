import UIKit
import Social
import UniformTypeIdentifiers

/// iOS Share Extension Controller for alltryon Lens.
/// Receives shared clothing images, lookbooks, or product links directly from
/// Instagram, Zara, Trendyol, Safari, and other fashion apps, analyzes them using
/// on-device Vision clothing detection, and sends them to the main alltryon app via App Groups.
@objc(ShareViewController)
public class ShareViewController: UIViewController {

    private let activityIndicator = UIActivityIndicatorView(style: .large)
    private let statusLabel = UILabel()

    public override func viewDidLoad() {
        super.viewDidLoad()
        setupUI()
        processSharedContent()
    }

    private func setupUI() {
        view.backgroundColor = UIColor(white: 0, alpha: 0.75)

        let card = UIView()
        card.backgroundColor = UIColor(red: 0.10, green: 0.11, blue: 0.10, alpha: 1.0)
        card.layer.cornerRadius = 24
        card.layer.borderWidth = 1
        card.layer.borderColor = UIColor(white: 1.0, alpha: 0.15).cgColor
        card.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(card)

        activityIndicator.color = UIColor(red: 0.84, green: 0.95, blue: 0.48, alpha: 1.0) // Lime accent
        activityIndicator.translatesAutoresizingMaskIntoConstraints = false
        activityIndicator.startAnimating()
        card.addSubview(activityIndicator)

        statusLabel.text = "alltryon Lens • Geyim Aşkarlanır..."
        statusLabel.textColor = .white
        statusLabel.font = .systemFont(ofSize: 15, weight: .semibold)
        statusLabel.textAlignment = .center
        statusLabel.translatesAutoresizingMaskIntoConstraints = false
        card.addSubview(statusLabel)

        NSLayoutConstraint.activate([
            card.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            card.centerYAnchor.constraint(equalTo: view.centerYAnchor),
            card.widthAnchor.constraint(equalToConstant: 280),
            card.heightAnchor.constraint(equalToConstant: 160),

            activityIndicator.centerXAnchor.constraint(equalTo: card.centerXAnchor),
            activityIndicator.topAnchor.constraint(equalTo: card.topAnchor, constant: 36),

            statusLabel.leadingAnchor.constraint(equalTo: card.leadingAnchor, constant: 16),
            statusLabel.trailingAnchor.constraint(equalTo: card.trailingAnchor, constant: -16),
            statusLabel.topAnchor.constraint(equalTo: activityIndicator.bottomAnchor, constant: 16)
        ])
    }

    private func processSharedContent() {
        guard let extensionItem = extensionContext?.inputItems.first as? NSExtensionItem,
              let attachments = extensionItem.attachments else {
            completeWithError("Məlumat tapılmadı")
            return
        }

        for provider in attachments {
            // Check for Image
            if provider.hasItemConformingToTypeIdentifier(UTType.image.identifier) {
                provider.loadItem(forTypeIdentifier: UTType.image.identifier, options: nil) { [weak self] item, error in
                    DispatchQueue.main.async {
                        if let url = item as? URL, let image = UIImage(contentsOfFile: url.path) {
                            self?.handleImportedImage(image, sourceURL: nil)
                        } else if let image = item as? UIImage {
                            self?.handleImportedImage(image, sourceURL: nil)
                        } else {
                            self?.completeWithError("Şəkil oxunmadı")
                        }
                    }
                }
                return
            }

            // Check for URL (e.g. Trendyol or Zara link)
            if provider.hasItemConformingToTypeIdentifier(UTType.url.identifier) {
                provider.loadItem(forTypeIdentifier: UTType.url.identifier, options: nil) { [weak self] item, error in
                    DispatchQueue.main.async {
                        if let url = item as? URL {
                            self?.handleImportedURL(url)
                        } else {
                            self?.completeWithError("Link oxunmadı")
                        }
                    }
                }
                return
            }
        }
    }

    private func handleImportedImage(_ image: UIImage, sourceURL: String?) {
        Task {
            let garments = await VisionClothingDetector.shared.detectGarments(in: image)
            let selectedImage = garments.first?.croppedImage ?? image

            saveToAppGroupAndLaunchApp(image: selectedImage, sourceURL: sourceURL)
        }
    }

    private func handleImportedURL(_ url: URL) {
        // Deep link passing the URL directly to the main app for catalog extraction
        saveToAppGroupAndLaunchApp(image: nil, sourceURL: url.absoluteString)
    }

    private func saveToAppGroupAndLaunchApp(image: UIImage?, sourceURL: String?) {
        let garmentId = UUID().uuidString
        var relativePath = ""

        if let image = image,
           let data = image.jpegData(compressionQuality: 0.90),
           let containerURL = AppGroupConfig.sharedContainerURL {
            let fileName = "\(garmentId).jpg"
            let fileURL = containerURL.appendingPathComponent(fileName)
            try? data.write(to: fileURL)
            relativePath = fileName
        }

        let payload = SharedGarmentPayload(
            id: garmentId,
            sourceApp: "ShareExtension",
            sourceURL: sourceURL,
            relativeImagePath: relativePath
        )

        if let encoded = try? JSONEncoder().encode(payload) {
            AppGroupConfig.sharedUserDefaults?.set(encoded, forKey: AppGroupConfig.sharedGarmentKey)
            AppGroupConfig.sharedUserDefaults?.synchronize()
        }

        // Open main app via deep link
        let deepLinkURL = URL(string: "\(AppGroupConfig.urlScheme)://lens-import?id=\(garmentId)")!
        var responder: UIResponder? = self
        while responder != nil {
            if let application = responder as? UIApplication {
                application.open(deepLinkURL, options: [:], completionHandler: nil)
                break
            }
            responder = responder?.next
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            self.extensionContext?.completeRequest(returningItems: [], completionHandler: nil)
        }
    }

    private func completeWithError(_ message: String) {
        statusLabel.text = message
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
            self.extensionContext?.completeRequest(returningItems: [], completionHandler: nil)
        }
    }
}
