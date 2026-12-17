package com.tryon.app.data.remote

import android.util.Log
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.AppNotification
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.NotificationType
import com.tryon.app.domain.model.PhotoFramingMode
import com.tryon.app.domain.model.PhotoQualityStatus
import com.tryon.app.domain.model.ThemePreference
import com.tryon.app.domain.model.TryOnResultItem
import com.tryon.app.domain.model.UserPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

@Serializable
data class SupabaseNotificationDto(
    val id: String,
    val title: String,
    val body: String,
    val time_ago: String = "İndicə",
    val type: String = "SYSTEM",
    val target_tab: String = "HOME",
    val is_read: Boolean = false
)

data class SupabaseAuthResult(
    val accessToken: String,
    val userId: String,
    val email: String,
    val fullName: String
)

object SupabaseConfig {
    var SUPABASE_URL: String = System.getenv("SUPABASE_URL") ?: "https://vroszfbdcrnxwlehvtbf.supabase.co"
    var SUPABASE_ANON_KEY: String = System.getenv("SUPABASE_ANON_KEY") ?: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZyb3N6ZmJkY3JueHdsZWh2dGJmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYzNTM0MzIsImV4cCI6MjExMTkyOTQzMn0.AcemJkfFCww9HJmLA7Ctln2PZAQylkDzV9GKwND4IL0"
    var SUPABASE_SERVICE_KEY: String = System.getenv("SUPABASE_SERVICE_ROLE_KEY") ?: ""

    // Storage Buckets
    const val BUCKET_PORTRAITS = "alltryon-portraits"
    const val BUCKET_RESULTS = "alltryon-results"

    // Cloudflare R2 Media Storage Configuration
    var R2_ACCOUNT_ID: String = "2b079fb369cb232d35182f81120b85b1"
    var R2_BUCKET_NAME: String = "alltryon"
    var R2_ACCESS_KEY_ID: String = "7eb1a4e526d8187483cefd4040e537f3"
    var R2_SECRET_ACCESS_KEY: String = "0b9a20328aedb31a10e4e9cea2ac2ec6cb606fabbf35dd14c0876ea1a00d805c"
    var R2_S3_ENDPOINT: String = "https://2b079fb369cb232d35182f81120b85b1.r2.cloudflarestorage.com"
    var R2_PUBLIC_URL: String = "https://pub-b6436a97558e4936bfa0172221653cf7.r2.dev"

    fun isConfigured(): Boolean =
        SUPABASE_URL.startsWith("https://") && SUPABASE_ANON_KEY.isNotBlank()
}

class SupabaseService(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build(),
    val r2Client: CloudflareR2Client = CloudflareR2Client()
) {
    companion object {
        private const val TAG = "SupabaseService"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun buildRequest(path: String, useServiceKey: Boolean = true): Request.Builder {
        val token = if (useServiceKey && SupabaseConfig.SUPABASE_SERVICE_KEY.isNotBlank()) {
            SupabaseConfig.SUPABASE_SERVICE_KEY
        } else {
            SupabaseConfig.SUPABASE_ANON_KEY
        }
        return Request.Builder()
            .url("${SupabaseConfig.SUPABASE_URL.trimEnd('/')}$path")
            .header("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
    }

    // ==========================================
    // 1. User Profile Sync
    // ==========================================
    suspend fun syncUserProfile(
        userId: String,
        fullName: String = "Atelier Member",
        language: AppLanguage,
        theme: ThemePreference
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("id", userId)
                put("full_name", fullName)
                put("preferred_language", language.code)
                put("theme_preference", theme.name.lowercase())
            }.toString()

            val request = buildRequest("/rest/v1/alltryon_profiles", useServiceKey = false)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Sync profile failed (${response.code}): ${response.message}"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error syncUserProfile: ${e.message}", e)
            Result.failure(e)
        }
    }

    // ==========================================
    // 2. Storage Image Upload (Public CDN)
    // ==========================================
    suspend fun uploadStorageImage(
        bucketName: String,
        filePath: String,
        imageBytes: ByteArray,
        mimeType: String = "image/png"
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase credentials not configured."))
        }
        try {
            val cleanPath = filePath.trimStart('/')
            val url = "/storage/v1/object/$bucketName/$cleanPath"
            val body = imageBytes.toRequestBody(mimeType.toMediaType())
            val request = buildRequest(url, useServiceKey = true)
                .header("Content-Type", mimeType)
                .header("x-upsert", "true")
                .post(body)
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val publicUrl = "${SupabaseConfig.SUPABASE_URL}/storage/v1/object/public/$bucketName/$cleanPath"
                    Log.d(TAG, "Uploaded storage image -> $publicUrl")
                    Result.success(publicUrl)
                } else {
                    val err = response.body?.string().orEmpty()
                    Log.e(TAG, "Storage upload failed ${response.code}: $err")
                    Result.failure(Exception("Storage upload failed ${response.code}: $err"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error uploadStorageImage: ${e.message}", e)
            Result.failure(e)
        }
    }

    // ==========================================
    // 3. User Portraits (User-specific Isolation)
    // ==========================================
    suspend fun fetchUserPortraits(userId: String): Result<List<UserPhoto>> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest("/rest/v1/user_portraits?user_id=eq.$userId&order=created_at.desc")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val array = JSONArray(body)
                    val portraits = mutableListOf<UserPhoto>()
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        portraits.add(
                            UserPhoto(
                                id = obj.optString("id"),
                                title = obj.optString("title", "Fərdi Model"),
                                localPathOrUri = obj.optString("image_url"),
                                framingMode = when (obj.optString("framing_mode")) {
                                    "FULL_BODY" -> PhotoFramingMode.FULL_BODY
                                    else -> PhotoFramingMode.UPPER_BODY
                                },
                                qualityStatus = PhotoQualityStatus.OPTIMAL,
                                createdAtEpochMs = System.currentTimeMillis(),
                                isSamplePortrait = false,
                                aspectRatio = obj.optDouble("aspect_ratio", 0.75).toFloat(),
                                primaryToneHex = obj.optLong("primary_tone_hex", 0xFFE2DBD2),
                                secondaryToneHex = 0xFF4B453F
                            )
                        )
                    }
                    Result.success(portraits)
                } else {
                    Result.failure(Exception("fetchUserPortraits error ${response.code}: ${response.message}"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetchUserPortraits: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun saveUserPortrait(
        userId: String,
        portrait: UserPhoto,
        imageBytes: ByteArray?,
        userDisplayName: String? = null
    ): Result<UserPhoto> = withContext(Dispatchers.IO) {
        try {
            // Ensure profile exists to satisfy user_id foreign key constraint
            syncUserProfile(userId, fullName = userDisplayName ?: "Atelier Member", language = AppLanguage.AZ, theme = ThemePreference.SYSTEM)

            // 1. Primary Storage: Upload directly to Cloudflare R2 Object Storage
            // Naming convention: user's name slug + timestamp (e.g. samir_miriyev_1730000000000.jpg)
            var imageUrl = portrait.localPathOrUri
            if (imageBytes != null) {
                val rawName = if (!userDisplayName.isNullOrBlank()) userDisplayName else "member"
                val userSlug = rawName.lowercase().replace(Regex("[^a-z0-9]"), "_").trim('_')
                val cleanSlug = if (userSlug.isBlank()) "user" else userSlug
                val r2Key = "portraits/${cleanSlug}_${System.currentTimeMillis()}.jpg"

                val r2Res = r2Client.uploadFile(
                    key = r2Key,
                    fileBytes = imageBytes,
                    mimeType = "image/jpeg"
                )
                if (r2Res.isSuccess) {
                    imageUrl = r2Res.getOrThrow()
                    Log.d(TAG, "Uploaded portrait to Cloudflare R2: $imageUrl")
                } else {
                    Log.w(TAG, "Cloudflare R2 failed, falling back to Supabase: ${r2Res.exceptionOrNull()?.message}")
                    val uploadRes = uploadStorageImage(
                        bucketName = SupabaseConfig.BUCKET_PORTRAITS,
                        filePath = "$userId/${portrait.id}.jpg",
                        imageBytes = imageBytes,
                        mimeType = "image/jpeg"
                    )
                    if (uploadRes.isSuccess) {
                        imageUrl = uploadRes.getOrThrow()
                    }
                }
            }

            // 2. Insert into user_portraits table
            val jsonBody = JSONObject().apply {
                put("id", portrait.id)
                put("user_id", userId)
                put("title", portrait.title)
                put("image_url", imageUrl)
                put("framing_mode", portrait.framingMode.name)
                put("quality_status", portrait.qualityStatus.name)
                put("aspect_ratio", portrait.aspectRatio.toDouble())
                put("primary_tone_hex", portrait.primaryToneHex)
            }.toString()

            val request = buildRequest("/rest/v1/user_portraits")
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    Result.success(portrait.copy(localPathOrUri = imageUrl))
                } else {
                    val err = response.body?.string().orEmpty()
                    Result.failure(Exception("Insert user_portrait failed ${response.code}: $err"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saveUserPortrait: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteUserPortrait(userId: String, portraitId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Delete from Cloudflare R2 Object Storage
            r2Client.deleteFile("portraits/$userId/$portraitId.jpg")

            // 2. Delete from Supabase Database
            val request = buildRequest("/rest/v1/user_portraits?id=eq.$portraitId&user_id=eq.$userId")
                .delete()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Delete portrait error ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleteUserPortrait: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteGarment(garmentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest("/rest/v1/catalog_garments?id=eq.$garmentId")
                .delete()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("deleteGarment error ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 4. Garments Catalog & Upsert
    // ==========================================
    suspend fun ensureGarmentExists(garment: GarmentItem): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                put("id", garment.id)
                put("brand", garment.brand)
                put("title_az", garment.titleAz)
                put("title_en", garment.titleEn)
                put("category", garment.category.name.lowercase())
                put("primary_color_hex", garment.primaryColorHex)
                put("secondary_color_hex", garment.secondaryColorHex)
                put("accent_color_hex", garment.accentColorHex)
                put("is_favorite", garment.isFavorite)
            }.toString()

            val request = buildRequest("/rest/v1/garments")
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Garment upsert error ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 5. Try-On Results (User-specific Isolation)
    // ==========================================
    suspend fun fetchUserTryOnResults(
        userId: String,
        defaultPortrait: UserPhoto,
        catalogGarments: List<GarmentItem>
    ): Result<List<TryOnResultItem>> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest("/rest/v1/tryon_results?user_id=eq.$userId&order=created_at.desc")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val array = JSONArray(body)
                    val results = mutableListOf<TryOnResultItem>()

                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val garmentId = obj.optString("garment_id")
                        val matchingGarment = catalogGarments.firstOrNull { it.id == garmentId }
                            ?: GarmentItem(
                                id = garmentId,
                                titleAz = "Kolleksiya Geyimi",
                                titleEn = "Atelier Piece",
                                titleTr = "Atölye Parçası",
                                titleRu = "Модель Ателье",
                                brand = "ATELIER",
                                category = GarmentCategory.JACKETS,
                                fabricCompositionAz = "Kaşmir & İpək",
                                fabricCompositionEn = "Cashmere & Silk",
                                fabricCompositionTr = "Kaşmir & İpek",
                                fabricCompositionRu = "Кашемир и шелк",
                                silhouetteNoteAz = "Zərif atelye dərzi kəsimi",
                                silhouetteNoteEn = "Tailored atelier silhouette",
                                silhouetteNoteTr = "Özel atölye kesimi",
                                silhouetteNoteRu = "Изящный крой ателье",
                                primaryColorHex = 0xFFC5B4A2,
                                secondaryColorHex = 0xFF8C7A68,
                                accentColorHex = 0xFF4A3F35
                            )

                        results.add(
                            TryOnResultItem(
                                id = obj.optString("id"),
                                userPhoto = defaultPortrait,
                                garment = matchingGarment,
                                createdAtEpochMs = System.currentTimeMillis(),
                                isFavorite = obj.optBoolean("is_favorite", false),
                                isSavedToWardrobe = obj.optBoolean("is_saved_to_wardrobe", true),
                                confidenceScore = obj.optDouble("confidence_score", 0.99).toFloat(),
                                providerName = OpenAiConfig.MODEL,
                                resultImageUrl = obj.optString("result_image_url")
                            )
                        )
                    }
                    Result.success(results)
                } else {
                    Result.failure(Exception("fetchUserTryOnResults error ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetchUserTryOnResults: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun saveUserTryOnResult(
        userId: String,
        result: TryOnResultItem,
        imageBytes: ByteArray?
    ): Result<TryOnResultItem> = withContext(Dispatchers.IO) {
        try {
            // 1. Ensure user profile and garment exist to satisfy foreign keys
            syncUserProfile(userId, fullName = "Atelier Member", language = AppLanguage.AZ, theme = ThemePreference.SYSTEM)
            ensureGarmentExists(result.garment)

            // 2. Primary Storage: Upload generated image directly to Cloudflare R2 Object Storage
            // Supabase database table only stores the public R2 CDN URL.
            var finalImageUrl = result.resultImageUrl.orEmpty()
            if (imageBytes != null) {
                val r2Res = r2Client.uploadFile(
                    key = "results/$userId/${result.id}.png",
                    fileBytes = imageBytes,
                    mimeType = "image/png"
                )
                if (r2Res.isSuccess) {
                    finalImageUrl = r2Res.getOrThrow()
                    Log.d(TAG, "Uploaded Try-On result to Cloudflare R2: $finalImageUrl")
                } else {
                    Log.w(TAG, "Cloudflare R2 failed, falling back to Supabase: ${r2Res.exceptionOrNull()?.message}")
                    val uploadRes = uploadStorageImage(
                        bucketName = SupabaseConfig.BUCKET_RESULTS,
                        filePath = "$userId/${result.id}.png",
                        imageBytes = imageBytes,
                        mimeType = "image/png"
                    )
                    if (uploadRes.isSuccess) {
                        finalImageUrl = uploadRes.getOrThrow()
                    }
                }
            }

            // 3. Insert into tryon_results table
            val jsonBody = JSONObject().apply {
                put("id", result.id)
                put("user_id", userId)
                put("garment_id", result.garment.id)
                put("result_image_url", finalImageUrl)
                put("confidence_score", result.confidenceScore.toDouble())
                put("is_saved_to_wardrobe", result.isSavedToWardrobe)
                put("is_favorite", result.isFavorite)
            }.toString()

            val request = buildRequest("/rest/v1/tryon_results")
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    Log.d(TAG, "Saved tryon result to Supabase: ${result.id}")
                    Result.success(result.copy(resultImageUrl = finalImageUrl))
                } else {
                    val err = response.body?.string().orEmpty()
                    Log.e(TAG, "Save tryon_result failed ${response.code}: $err")
                    Result.failure(Exception("Save tryon_result failed ${response.code}: $err"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error saveUserTryOnResult: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteUserTryOnResult(userId: String, resultId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Delete image file from Cloudflare R2
            r2Client.deleteFile("users/$userId/tryon/$resultId.png")

            // 2. Delete database record from Supabase
            val request = buildRequest("/rest/v1/tryon_results?id=eq.$resultId&user_id=eq.$userId")
                .delete()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Delete tryon_result error ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleteUserTryOnResult: ${e.message}", e)
            Result.failure(e)
        }
    }

    // ==========================================
    // 6. Notifications
    // ==========================================
    suspend fun fetchRemoteNotifications(): Result<List<AppNotification>> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase credentials not configured yet."))
        }
        try {
            val request = buildRequest("/rest/v1/notifications?order=created_at.desc&limit=20").get().build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string().orEmpty()
                    val dtos = json.decodeFromString<List<SupabaseNotificationDto>>(body)
                    val domainList = dtos.map { dto ->
                        AppNotification(
                            id = dto.id,
                            title = dto.title,
                            body = dto.body,
                            timeAgo = dto.time_ago,
                            type = when (dto.type) {
                                "COLLECTION" -> NotificationType.COLLECTION
                                "TRY_ON_READY" -> NotificationType.TRY_ON_READY
                                "STYLIST" -> NotificationType.STYLIST
                                else -> NotificationType.SYSTEM
                            },
                            isRead = dto.is_read,
                            targetTab = dto.target_tab
                        )
                    }
                    Result.success(domainList)
                } else {
                    Result.failure(Exception("Supabase HTTP error ${response.code}: ${response.message}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 7. Supabase Authentication
    // ==========================================
    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<SupabaseAuthResult> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase credentials not configured."))
        }
        try {
            val body = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }.toString()

            val request = buildRequest("/auth/v1/token?grant_type=password", useServiceKey = false)
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val responseStr = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val json = JSONObject(responseStr)
                    val accessToken = json.optString("access_token", "")
                    val userObj = json.optJSONObject("user") ?: JSONObject()
                    val userId = userObj.optString("id", "")
                    val userEmail = userObj.optString("email", email)
                    val userMeta = userObj.optJSONObject("user_metadata")
                    val fullName = userMeta?.optString("full_name", "")?.takeIf { it.isNotBlank() }
                        ?: userEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

                    Result.success(
                        SupabaseAuthResult(
                            accessToken = accessToken,
                            userId = userId,
                            email = userEmail,
                            fullName = fullName
                        )
                    )
                } else {
                    val errJson = try { JSONObject(responseStr) } catch (_: Exception) { null }
                    val desc = errJson?.optString("error_description", "")?.takeIf { it.isNotBlank() }
                        ?: errJson?.optString("msg", "")?.takeIf { it.isNotBlank() }
                        ?: "Giriş uğursuz oldu (${response.code})"
                    val localizedMsg = when {
                        desc.contains("Invalid login credentials", ignoreCase = true) ->
                            "E-poçt ünvanı və ya şifrə yanlışdır."
                        desc.contains("Email not confirmed", ignoreCase = true) ->
                            "E-poçt ünvanı hələ təsdiqlənməyib. Zəhmət olmasa e-poçtunuzu yoxlayın."
                        else -> desc
                    }
                    Result.failure(Exception(localizedMsg))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error signInWithEmail: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        fullName: String
    ): Result<SupabaseAuthResult> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase credentials not configured."))
        }
        try {
            // First create user via admin API with email_confirm=true to prevent confirmation mail bottlenecks
            val adminBody = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                put("email_confirm", true)
                put("user_metadata", JSONObject().apply {
                    put("full_name", fullName.trim())
                })
            }.toString()

            val adminRequest = buildRequest("/auth/v1/admin/users", useServiceKey = true)
                .post(adminBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(adminRequest).execute().use { response ->
                val responseStr = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val json = JSONObject(responseStr)
                    val userId = json.optString("id", "")
                    val userEmail = json.optString("email", email)

                    // Sync profile table immediately
                    syncUserProfile(
                        userId = userId,
                        fullName = fullName,
                        language = AppLanguage.AZ,
                        theme = ThemePreference.SYSTEM
                    )

                    // Now sign in to get access token
                    return@withContext signInWithEmail(email, password)
                } else {
                    val errJson = try { JSONObject(responseStr) } catch (_: Exception) { null }
                    val errorCode = errJson?.optString("error_code", "")
                    val msg = errJson?.optString("msg", "") ?: ""
                    if (errorCode == "email_exists" || msg.contains("already been registered", ignoreCase = true)) {
                        return@withContext Result.failure(Exception("Bu e-poçt ünvanı ilə artıq qeydiyyatdan keçilib."))
                    } else {
                        // Fallback to standard /auth/v1/signup
                        val stdBody = JSONObject().apply {
                            put("email", email.trim())
                            put("password", password)
                            put("data", JSONObject().apply {
                                put("full_name", fullName.trim())
                            })
                        }.toString()

                        val stdRequest = buildRequest("/auth/v1/signup", useServiceKey = false)
                            .post(stdBody.toRequestBody("application/json".toMediaType()))
                            .build()

                        val stdResponse = httpClient.newCall(stdRequest).execute()
                        val stdRespStr = stdResponse.body?.string().orEmpty()
                        if (stdResponse.isSuccessful) {
                            val stdJson = JSONObject(stdRespStr)
                            val token = stdJson.optString("access_token", "")
                            val userId = stdJson.optString("id", "")
                            return@withContext Result.success(
                                SupabaseAuthResult(
                                    accessToken = token,
                                    userId = userId,
                                    email = email,
                                    fullName = fullName
                                )
                            )
                        } else {
                            return@withContext Result.failure(Exception(msg.ifBlank { "Qeydiyyat zamanı xəta baş verdi." }))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error signUpWithEmail: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(
        email: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Supabase credentials not configured."))
        }
        try {
            val body = JSONObject().apply {
                put("email", email.trim())
            }.toString()

            val request = buildRequest("/auth/v1/recover", useServiceKey = false)
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    val respStr = response.body?.string().orEmpty()
                    val errJson = try { JSONObject(respStr) } catch (_: Exception) { null }
                    val desc = errJson?.optString("msg") ?: "Şifrə sıfırlama sorğusu göndərilə bilmədi."
                    Result.failure(Exception(desc))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error sendPasswordReset: ${e.message}", e)
            Result.failure(e)
        }
    }
}
