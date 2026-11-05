import XCTest
@testable import TRYON

final class TRYONTests: XCTestCase {

    // MARK: - 1. Responsive Layout Metrics Verification Across All iPhone Screen Sizes

    func testAdaptiveLayoutAcrossAllPhoneScreenSizes() {
        // 4.7" iPhone SE (375 × 667)
        let compact = AdaptiveLayoutMetrics(screenWidth: 375, screenHeight: 667, safeAreaTop: 20, safeAreaBottom: 0)
        XCTAssertEqual(compact.tier, .compact)
        XCTAssertEqual(compact.horizontalPadding, 16)
        XCTAssertGreaterThanOrEqual(compact.primaryButtonHeight, 48)
        XCTAssertLessThan(compact.studioCanvasHeight, compact.screenHeight - 180)
        XCTAssertGreaterThanOrEqual(compact.adaptiveGridMinItemWidth, 136)

        // 6.1" iPhone 16 Pro (393 × 852)
        let standard = AdaptiveLayoutMetrics(screenWidth: 393, screenHeight: 852, safeAreaTop: 59, safeAreaBottom: 34)
        XCTAssertEqual(standard.tier, .standard)
        XCTAssertEqual(standard.horizontalPadding, 20)
        XCTAssertGreaterThan(standard.studioCanvasHeight, compact.studioCanvasHeight)

        // 6.9" iPhone 16 Pro Max (440 × 956)
        let large = AdaptiveLayoutMetrics(screenWidth: 440, screenHeight: 956, safeAreaTop: 62, safeAreaBottom: 34)
        XCTAssertEqual(large.tier, .large)
        XCTAssertEqual(large.horizontalPadding, 24)
        XCTAssertGreaterThan(large.studioCanvasHeight, standard.studioCanvasHeight)
        XCTAssertEqual(large.twoColumnGridItems.count, 2)
    }

    // MARK: - 2. 4-Language Localization Completeness (AZ, EN, TR, RU)

    func testAllLocalizationKeysExistInFourLanguages() {
        for language in AppLanguage.allCases {
            for key in L10nKey.allCases {
                let value = LocalizationManager.string(for: key, language: language)
                XCTAssertFalse(
                    value.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty,
                    "Missing translation for \(key.rawValue) in \(language.rawValue)"
                )
            }
        }
    }

    // MARK: - 3. ViewModel State Transitions & Privacy Data Erasure

    @MainActor
    func testViewModelFilteringAndWardrobeActions() {
        let vm = TryOnViewModel(skipSplashForTesting: true)
        XCTAssertFalse(vm.garments.isEmpty)
        XCTAssertFalse(vm.portraits.isEmpty)

        // Category filter
        vm.selectedCategory = .jackets
        XCTAssertTrue(vm.filteredGarments.allSatisfy { $0.category == .jackets })

        // Reset filter & upload custom garment
        vm.selectedCategory = .all
        let initialCount = vm.garments.count
        vm.uploadCustomGarment(title: "Bespoke Silk Trench", category: .jackets)
        XCTAssertEqual(vm.garments.count, initialCount + 1)
        XCTAssertEqual(vm.selectedGarment.localizedTitle(for: .en), "Bespoke Silk Trench")

        // Account & Privacy Data Deletion
        vm.signIn(provider: "Apple", displayName: "Samir", email: "samir@example.com")
        XCTAssertTrue(vm.isSignedIn)

        vm.deleteAccountAndAllData()
        XCTAssertFalse(vm.isSignedIn)
        XCTAssertTrue(vm.savedLooks.isEmpty)
    }

    // MARK: - 4. API Client Serialization Contract

    func testAPIClientSnakeCaseSerialization() async throws {
        let client = TryOnAPIClient.shared
        let request = TryOnJobCreateRequestDTO(
            userPhotoId: "photo_123",
            garmentId: "garment_456",
            category: "jackets",
            preserveBackground: true
        )
        let encoded = try await client.encodeJobRequest(request)
        let jsonString = String(data: encoded, encoding: .utf8) ?? ""
        XCTAssertTrue(jsonString.contains("\"user_photo_id\":\"photo_123\""))
        XCTAssertTrue(jsonString.contains("\"garment_id\":\"garment_456\""))
    }
}
