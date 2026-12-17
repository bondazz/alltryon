package com.tryon.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String, val nativeLabel: String, val flagCode: String) {
    AZ("az", "Azərbaycan", "AZ"),
    EN("en", "English", "EN"),
    TR("tr", "Türkçe", "TR"),
    RU("ru", "Русский", "RU");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AZ
    }
}

@Serializable
enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

@Serializable
enum class GarmentCategory(val id: String) {
    ALL("all"),
    TOPS("tops"),
    SHIRTS("shirts"),
    JACKETS("jackets"),
    DRESSES("dresses"),
    PANTS("pants"),
    SKIRTS("skirts"),
    OUTFITS("outfits")
}

@Serializable
enum class PhotoFramingMode {
    UPPER_BODY,
    FULL_BODY
}

@Serializable
enum class PhotoQualityStatus {
    OPTIMAL,
    LOW_LIGHT_WARNING,
    POSTURE_ADJUST_NEEDED
}

@Serializable
data class UserPhoto(
    val id: String,
    val title: String,
    val localPathOrUri: String,
    val framingMode: PhotoFramingMode,
    val qualityStatus: PhotoQualityStatus,
    val createdAtEpochMs: Long,
    val isSamplePortrait: Boolean = false,
    val aspectRatio: Float = 0.75f,
    val primaryToneHex: Long = 0xFFD9D2C9,
    val secondaryToneHex: Long = 0xFF8C8278
)

@Serializable
data class GarmentItem(
    val id: String,
    val titleAz: String,
    val titleEn: String,
    val titleTr: String,
    val titleRu: String,
    val brand: String,
    val category: GarmentCategory,
    val fabricCompositionAz: String,
    val fabricCompositionEn: String,
    val fabricCompositionTr: String,
    val fabricCompositionRu: String,
    val silhouetteNoteAz: String,
    val silhouetteNoteEn: String,
    val silhouetteNoteTr: String,
    val silhouetteNoteRu: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val accentColorHex: Long,
    val isFavorite: Boolean = false,
    val isCustomUpload: Boolean = false,
    val customImageUri: String? = null,
    val createdAtEpochMs: Long = System.currentTimeMillis()
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.AZ -> titleAz
        AppLanguage.EN -> titleEn
        AppLanguage.TR -> titleTr
        AppLanguage.RU -> titleRu
    }

    fun localizedFabric(language: AppLanguage): String = when (language) {
        AppLanguage.AZ -> fabricCompositionAz
        AppLanguage.EN -> fabricCompositionEn
        AppLanguage.TR -> fabricCompositionTr
        AppLanguage.RU -> fabricCompositionRu
    }

    fun localizedSilhouette(language: AppLanguage): String = when (language) {
        AppLanguage.AZ -> silhouetteNoteAz
        AppLanguage.EN -> silhouetteNoteEn
        AppLanguage.TR -> silhouetteNoteTr
        AppLanguage.RU -> silhouetteNoteRu
    }
}

@Serializable
enum class TryOnPipelineStage(val stepIndex: Int, val progressFraction: Float) {
    POSE_DETECTION(1, 0.18f),
    BODY_SEGMENTATION(2, 0.38f),
    GARMENT_ALIGNMENT(3, 0.62f),
    HIGH_FIDELITY_SYNTHESIS(4, 0.86f),
    QUALITY_VALIDATION(5, 1.0f)
}

@Serializable
sealed interface GenerationJobState {
    @Serializable
    data object Idle : GenerationJobState

    @Serializable
    data class Running(
        val jobId: String,
        val photo: UserPhoto,
        val garment: GarmentItem,
        val stage: TryOnPipelineStage,
        val progress: Float,
        val elapsedMillis: Long
    ) : GenerationJobState

    @Serializable
    data class Completed(
        val result: TryOnResultItem
    ) : GenerationJobState

    @Serializable
    data class Failed(
        val errorMessageKey: String,
        val canRetry: Boolean = true
    ) : GenerationJobState
}

@Serializable
data class TryOnResultItem(
    val id: String,
    val userPhoto: UserPhoto,
    val garment: GarmentItem,
    val createdAtEpochMs: Long,
    val isFavorite: Boolean = false,
    val isSavedToWardrobe: Boolean = false,
    val confidenceScore: Float = 0.98f,
    val providerName: String = "gpt-image-2.5-flare",
    val processingDurationMs: Long = 3850L,
    val resultImageUrl: String? = null
)

@Serializable
enum class AuthMode {
    GUEST,
    EMAIL,
    GOOGLE
}

@Serializable
data class UserAccount(
    val id: String,
    val displayName: String,
    val email: String?,
    val authMode: AuthMode,
    val autoDeletePhotosAfter24h: Boolean = false,
    val aiProcessingConsentGranted: Boolean = true,
    val avatarPresetIndex: Int = 1,
    val isAdmin: Boolean = false,
    val subscriptionExpiresAt: String? = null
)

@Serializable
data class AppConfig(
    val logoUrl: String? = null,
    val androidIconUrl: String? = null,
    val iosIconUrl: String? = null,
    val weeklyPriceAzn: Double = 1.0,
    val monthlyPriceAzn: Double = 1.0,
    val yearlyPriceAzn: Double = 1.0,
    val freeCreditsDefault: Int = 5
)

@Serializable
data class AdminUserProfile(
    val id: String,
    val email: String?,
    val fullName: String,
    val subscriptionPlan: String = "free",
    val freeTryonRemaining: Int = 5,
    val subscriptionExpiresAt: String? = null,
    val isAdmin: Boolean = false,
    val createdAt: String? = null
)

@Serializable
data class AdminPaymentRecord(
    val id: String,
    val userId: String,
    val orderId: String,
    val transactionId: String? = null,
    val planTier: String,
    val amountAzn: Double,
    val currency: String = "AZN",
    val status: String,
    val createdAt: String? = null,
    val verifiedAt: String? = null
)

@Serializable
data class AiProviderStatus(
    val providerName: String,
    val isOnline: Boolean,
    val averageLatencySeconds: Float,
    val encryptionStandard: String
)
