package com.tryon.app.data.remote

import android.util.Log
import com.tryon.app.domain.model.AdminPaymentRecord
import com.tryon.app.domain.model.AdminUserProfile
import com.tryon.app.domain.model.AppConfig
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.AppNotification
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.NotificationType
import com.tryon.app.domain.model.PhotoFramingMode
import com.tryon.app.domain.model.PhotoQualityStatus
import com.tryon.app.domain.model.SupportMessage
import com.tryon.app.domain.model.SupportTicket
import com.tryon.app.domain.model.ThemePreference
import com.tryon.app.domain.model.TryOnResultItem
import com.tryon.app.domain.model.UserPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SupabaseAuthResult(
    val accessToken: String,
    val refreshToken: String? = null,
    val userId: String,
    val email: String,
    val fullName: String
)

data class SupabaseProfileDto(
    val id: String,
    val email: String?,
    val fullName: String,
    val avatarIndex: Int = 1,
    val autoDelete24h: Boolean = false,
    val freeTryonRemaining: Int = 5,
    val subscriptionPlan: String = "free",
    val subscriptionExpiresAt: String? = null,
    val isAdmin: Boolean = false
)

data class ConsumeCreditResult(
    val allowed: Boolean,
    val unlimited: Boolean,
    val remaining: Int,
    val plan: String,
    val reason: String? = null
)

data class EpointCreateResult(
    val ok: Boolean,
    val orderId: String,
    val transaction: String,
    val redirectUrl: String,
    val amountAzn: Double,
    val currency: String
)

data class EpointVerifyResult(
    val ok: Boolean,
    val paid: Boolean,
    val planTier: String?,
    val expiresAt: String?
)

object SupabaseConfig {
    var SUPABASE_URL: String = System.getenv("SUPABASE_URL") ?: "https://vroszfbdcrnxwlehvtbf.supabase.co"
    var SUPABASE_ANON_KEY: String = System.getenv("SUPABASE_ANON_KEY")
        ?: "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZyb3N6ZmJkY3JueHdsZWh2dGJmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYzNTM0MzIsImV4cCI6MjExMTkyOTQzMn0.AcemJkfFCww9HJmLA7Ctln2PZAQylkDzV9GKwND4IL0"
    var SUPABASE_SERVICE_KEY: String = System.getenv("SUPABASE_SERVICE_ROLE_KEY") ?: ""

    const val GOOGLE_OAUTH_URL =
        "https://vroszfbdcrnxwlehvtbf.supabase.co/auth/v1/authorize?provider=google&redirect_to=alltryon%3A%2F%2Fauth-callback"

    // Storage Buckets
    const val BUCKET_PORTRAITS = "alltryon-portraits"
    const val BUCKET_RESULTS = "alltryon-results"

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

    private fun buildRequest(
        path: String,
        accessToken: String? = null,
        useServiceKey: Boolean = false
    ): Request.Builder {
        val bearer = when {
            !accessToken.isNullOrBlank() -> accessToken
            useServiceKey && SupabaseConfig.SUPABASE_SERVICE_KEY.isNotBlank() -> SupabaseConfig.SUPABASE_SERVICE_KEY
            else -> SupabaseConfig.SUPABASE_ANON_KEY
        }
        return Request.Builder()
            .url("${SupabaseConfig.SUPABASE_URL.trimEnd('/')}$path")
            .header("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
            .header("Authorization", "Bearer $bearer")
            .header("Accept", "application/json")
    }

    // ==========================================
    // 1. User Profile (alltryon_profiles)
    // ==========================================
    suspend fun fetchOrCreateProfile(
        accessToken: String,
        userId: String,
        email: String?,
        fullName: String
    ): Result<SupabaseProfileDto> = withContext(Dispatchers.IO) {
        try {
            val getReq = buildRequest(
                "/rest/v1/alltryon_profiles?id=eq.$userId&select=*",
                accessToken = accessToken
            ).get().build()

            httpClient.newCall(getReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    if (arr.length() > 0) {
                        return@withContext Result.success(parseProfile(arr.getJSONObject(0)))
                    }
                }
            }

            // Upsert default profile if not found yet
            val upsertBody = JSONObject().apply {
                put("id", userId)
                if (!email.isNullOrBlank()) put("email", email)
                put("full_name", fullName.ifBlank { email?.substringBefore("@") ?: "Member" })
            }.toString()

            val postReq = buildRequest("/rest/v1/alltryon_profiles", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=representation")
                .post(upsertBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(postReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    if (arr.length() > 0) {
                        return@withContext Result.success(parseProfile(arr.getJSONObject(0)))
                    }
                }
                Result.success(
                    SupabaseProfileDto(
                        id = userId,
                        email = email,
                        fullName = fullName.ifBlank { "Member" }
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetchOrCreateProfile: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfilePreferences(
        accessToken: String,
        userId: String,
        avatarIndex: Int? = null,
        autoDelete24h: Boolean? = null,
        fullName: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val jsonBody = JSONObject().apply {
                if (avatarIndex != null) put("avatar_index", avatarIndex)
                if (autoDelete24h != null) put("auto_delete_24h", autoDelete24h)
                if (!fullName.isNullOrBlank()) put("full_name", fullName)
            }.toString()

            val req = buildRequest("/rest/v1/alltryon_profiles?id=eq.$userId", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .patch(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 204) Result.success(Unit)
                else Result.failure(Exception("Profile update failed (${resp.code})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseProfile(obj: JSONObject): SupabaseProfileDto {
        return SupabaseProfileDto(
            id = obj.optString("id"),
            email = obj.optString("email").takeIf { it.isNotBlank() && it != "null" },
            fullName = obj.optString("full_name").takeIf { it.isNotBlank() && it != "null" }
                ?: obj.optString("email").substringBefore("@").ifBlank { "Member" },
            avatarIndex = obj.optInt("avatar_index", 1).coerceIn(1, 12),
            autoDelete24h = obj.optBoolean("auto_delete_24h", false),
            freeTryonRemaining = obj.optInt("free_tryon_remaining", 5).coerceAtLeast(0),
            subscriptionPlan = obj.optString("subscription_plan", "free").ifBlank { "free" },
            subscriptionExpiresAt = obj.optString("subscription_expires_at").takeIf { it.isNotBlank() && it != "null" },
            isAdmin = obj.optBoolean("is_admin", false)
        )
    }

    // ==========================================
    // 2. Tamper-Proof Server Credit RPC
    // ==========================================
    suspend fun consumeTryOnCredit(accessToken: String): Result<ConsumeCreditResult> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest("/rest/v1/rpc/alltryon_consume_tryon_credit", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .post("{}".toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val obj = JSONObject(body)
                    Result.success(
                        ConsumeCreditResult(
                            allowed = obj.optBoolean("allowed", false),
                            unlimited = obj.optBoolean("unlimited", false),
                            remaining = obj.optInt("remaining", 0),
                            plan = obj.optString("plan", "free"),
                            reason = obj.optString("reason").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                } else {
                    Log.e(TAG, "consumeTryOnCredit failed ${resp.code}: $body")
                    Result.failure(Exception("Credit check failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error consumeTryOnCredit: ${e.message}", e)
            Result.failure(e)
        }
    }

    // ==========================================
    // 3. Epoint.az Edge Function Payment Flow
    // ==========================================
    suspend fun createEpointPayment(
        accessToken: String,
        planTier: String,
        language: String
    ): Result<EpointCreateResult> = withContext(Dispatchers.IO) {
        try {
            val epointLang = when (language.lowercase()) {
                "az" -> "az"
                "ru" -> "ru"
                else -> "en"
            }
            val payload = JSONObject().apply {
                put("action", "create")
                put("plan_tier", planTier)
                put("language", epointLang)
            }.toString()

            val req = buildRequest("/functions/v1/epoint-payment", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val obj = JSONObject(body)
                    val ok = obj.optBoolean("ok", false)
                    val redirectUrl = obj.optString("redirect_url", "")
                    if (ok && redirectUrl.isNotBlank()) {
                        Result.success(
                            EpointCreateResult(
                                ok = true,
                                orderId = obj.optString("order_id", ""),
                                transaction = obj.optString("transaction", ""),
                                redirectUrl = redirectUrl,
                                amountAzn = obj.optDouble("amount_azn", 1.0),
                                currency = obj.optString("currency", "AZN")
                            )
                        )
                    } else {
                        val err = obj.optString("error", "Payment creation failed")
                        Result.failure(Exception(err))
                    }
                } else {
                    Result.failure(Exception("Payment server error (${resp.code}): $body"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error createEpointPayment: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun verifyEpointPayment(
        accessToken: String,
        orderId: String
    ): Result<EpointVerifyResult> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("action", "verify")
                put("order_id", orderId)
            }.toString()

            val req = buildRequest("/functions/v1/epoint-payment", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val obj = JSONObject(body)
                    Result.success(
                        EpointVerifyResult(
                            ok = obj.optBoolean("ok", false),
                            paid = obj.optBoolean("paid", false),
                            planTier = obj.optString("plan_tier").takeIf { it.isNotBlank() && it != "null" },
                            expiresAt = obj.optString("expires_at").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                } else {
                    Result.failure(Exception("Verify payment failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error verifyEpointPayment: ${e.message}", e)
            Result.failure(e)
        }
    }

    // ==========================================
    // 4. App Config (alltryon_app_config)
    // ==========================================
    suspend fun fetchAppConfig(): Result<AppConfig> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest("/rest/v1/alltryon_app_config?id=eq.1&select=*")
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    if (arr.length() > 0) {
                        val obj = arr.getJSONObject(0)
                        return@withContext Result.success(
                            AppConfig(
                                logoUrl = obj.optString("logo_url").takeIf { it.isNotBlank() && it != "null" },
                                androidIconUrl = obj.optString("android_icon_url").takeIf { it.isNotBlank() && it != "null" },
                                iosIconUrl = obj.optString("ios_icon_url").takeIf { it.isNotBlank() && it != "null" },
                                weeklyPriceAzn = obj.optDouble("weekly_price_azn", 1.0),
                                monthlyPriceAzn = obj.optDouble("monthly_price_azn", 1.0),
                                yearlyPriceAzn = obj.optDouble("yearly_price_azn", 1.0),
                                freeCreditsDefault = obj.optInt("free_credits_default", 5)
                            )
                        )
                    }
                }
                Result.success(AppConfig())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAppConfig(accessToken: String, config: AppConfig): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                if (config.logoUrl != null) put("logo_url", config.logoUrl)
                if (config.androidIconUrl != null) put("android_icon_url", config.androidIconUrl)
                if (config.iosIconUrl != null) put("ios_icon_url", config.iosIconUrl)
                put("weekly_price_azn", config.weeklyPriceAzn)
                put("monthly_price_azn", config.monthlyPriceAzn)
                put("yearly_price_azn", config.yearlyPriceAzn)
                put("free_credits_default", config.freeCreditsDefault)
            }.toString()

            val req = buildRequest("/rest/v1/alltryon_app_config?id=eq.1", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .patch(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 204) Result.success(Unit)
                else Result.failure(Exception("Config update failed (${resp.code}): ${resp.body?.string().orEmpty()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadBrandingAsset(assetType: String, imageBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        val key = "branding/${assetType}_${System.currentTimeMillis()}.png"
        r2Client.uploadFile(key = key, fileBytes = imageBytes, mimeType = "image/png")
    }

    // ==========================================
    // 5. Notifications (alltryon_notifications)
    // ==========================================
    suspend fun fetchNotifications(
        accessToken: String?,
        userId: String?
    ): Result<List<AppNotification>> = withContext(Dispatchers.IO) {
        try {
            val filter = if (!userId.isNullOrBlank()) {
                "or=(user_id.is.null,user_id.eq.$userId)&order=created_at.desc&limit=50"
            } else {
                "user_id=is.null&order=created_at.desc&limit=50"
            }
            val req = buildRequest("/rest/v1/alltryon_notifications?$filter", accessToken = accessToken)
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    val list = mutableListOf<AppNotification>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val createdRaw = obj.optString("created_at", "")
                        val timeShort = if (createdRaw.length >= 16) createdRaw.substring(0, 16).replace("T", " ") else ""
                        list.add(
                            AppNotification(
                                id = obj.optString("id"),
                                title = obj.optString("title", ""),
                                body = obj.optString("body", ""),
                                timeAgo = timeShort,
                                type = when (obj.optString("type", "SYSTEM").uppercase()) {
                                    "COLLECTION" -> NotificationType.COLLECTION
                                    "TRY_ON_READY" -> NotificationType.TRY_ON_READY
                                    "STYLIST", "SUPPORT" -> NotificationType.STYLIST
                                    else -> NotificationType.SYSTEM
                                },
                                isRead = obj.optBoolean("is_read", false),
                                targetTab = obj.optString("target_tab").takeIf { it.isNotBlank() && it != "null" }
                            )
                        )
                    }
                    Result.success(list)
                } else {
                    Result.failure(Exception("Notifications fetch failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markNotificationReadRemote(accessToken: String, notificationId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest("/rest/v1/alltryon_notifications?id=eq.$notificationId", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .patch("{\"is_read\":true}".toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 204) Result.success(Unit)
                else Result.failure(Exception("Mark read failed (${resp.code})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminSendNotification(
        accessToken: String,
        targetUserId: String?,
        title: String,
        body: String,
        type: String = "SYSTEM",
        targetTab: String = "HOME"
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                if (!targetUserId.isNullOrBlank()) put("user_id", targetUserId) else put("user_id", JSONObject.NULL)
                put("title", title.trim())
                put("body", body.trim())
                put("type", type)
                put("target_tab", targetTab)
                put("is_read", false)
            }.toString()

            val req = buildRequest("/rest/v1/alltryon_notifications", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 201) Result.success(Unit)
                else Result.failure(Exception("Send notification failed (${resp.code}): ${resp.body?.string().orEmpty()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 6. Support Tickets & Live Messages
    // ==========================================
    suspend fun fetchUserSupportTickets(
        accessToken: String,
        userId: String
    ): Result<List<SupportTicket>> = withContext(Dispatchers.IO) {
        fetchSupportTicketsInternal(accessToken, "/rest/v1/alltryon_support_tickets?user_id=eq.$userId&order=updated_at.desc")
    }

    suspend fun fetchAllSupportTickets(accessToken: String): Result<List<SupportTicket>> = withContext(Dispatchers.IO) {
        fetchSupportTicketsInternal(accessToken, "/rest/v1/alltryon_support_tickets?order=updated_at.desc")
    }

    private fun fetchSupportTicketsInternal(accessToken: String, path: String): Result<List<SupportTicket>> {
        return try {
            val req = buildRequest(path, accessToken = accessToken).get().build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    val list = mutableListOf<SupportTicket>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            SupportTicket(
                                id = obj.optString("id"),
                                userId = obj.optString("user_id"),
                                userEmail = obj.optString("user_email").takeIf { it.isNotBlank() && it != "null" },
                                userName = obj.optString("user_name").takeIf { it.isNotBlank() && it != "null" },
                                subject = obj.optString("subject", ""),
                                status = obj.optString("status", "open"),
                                createdAt = obj.optString("created_at", ""),
                                updatedAt = obj.optString("updated_at", "")
                            )
                        )
                    }
                    Result.success(list)
                } else {
                    Result.failure(Exception("Fetch tickets failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createSupportTicket(
        accessToken: String,
        userId: String,
        userEmail: String?,
        userName: String?,
        subject: String,
        initialMessage: String
    ): Result<SupportTicket> = withContext(Dispatchers.IO) {
        try {
            val ticketPayload = JSONObject().apply {
                put("user_id", userId)
                if (!userEmail.isNullOrBlank()) put("user_email", userEmail)
                if (!userName.isNullOrBlank()) put("user_name", userName)
                put("subject", subject.trim())
                put("status", "open")
            }.toString()

            val ticketReq = buildRequest("/rest/v1/alltryon_support_tickets", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=representation")
                .post(ticketPayload.toRequestBody("application/json".toMediaType()))
                .build()

            val createdTicket = httpClient.newCall(ticketReq).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val obj = JSONArray(body).getJSONObject(0)
                    SupportTicket(
                        id = obj.optString("id"),
                        userId = obj.optString("user_id"),
                        userEmail = obj.optString("user_email").takeIf { it.isNotBlank() && it != "null" },
                        userName = obj.optString("user_name").takeIf { it.isNotBlank() && it != "null" },
                        subject = obj.optString("subject", subject),
                        status = obj.optString("status", "open"),
                        createdAt = obj.optString("created_at", ""),
                        updatedAt = obj.optString("updated_at", "")
                    )
                } else {
                    return@withContext Result.failure(Exception("Create ticket failed (${resp.code}): $body"))
                }
            }

            if (initialMessage.isNotBlank()) {
                sendSupportMessage(
                    accessToken = accessToken,
                    ticketId = createdTicket.id,
                    senderId = userId,
                    senderRole = "user",
                    body = initialMessage
                )
            }
            Result.success(createdTicket)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchTicketMessages(
        accessToken: String,
        ticketId: String
    ): Result<List<SupportMessage>> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest(
                "/rest/v1/alltryon_support_messages?ticket_id=eq.$ticketId&order=created_at.asc",
                accessToken = accessToken
            ).get().build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    val list = mutableListOf<SupportMessage>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            SupportMessage(
                                id = obj.optString("id"),
                                ticketId = obj.optString("ticket_id"),
                                senderId = obj.optString("sender_id"),
                                senderRole = obj.optString("sender_role", "user"),
                                body = obj.optString("body", ""),
                                createdAt = obj.optString("created_at", "")
                            )
                        )
                    }
                    Result.success(list)
                } else {
                    Result.failure(Exception("Fetch messages failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendSupportMessage(
        accessToken: String,
        ticketId: String,
        senderId: String,
        senderRole: String,
        body: String
    ): Result<SupportMessage> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("ticket_id", ticketId)
                put("sender_id", senderId)
                put("sender_role", senderRole)
                put("body", body.trim())
            }.toString()

            val req = buildRequest("/rest/v1/alltryon_support_messages", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=representation")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val respStr = resp.body?.string().orEmpty()
                if (resp.isSuccessful && respStr.startsWith("[")) {
                    val obj = JSONArray(respStr).getJSONObject(0)
                    Result.success(
                        SupportMessage(
                            id = obj.optString("id"),
                            ticketId = obj.optString("ticket_id"),
                            senderId = obj.optString("sender_id"),
                            senderRole = obj.optString("sender_role", senderRole),
                            body = obj.optString("body", body),
                            createdAt = obj.optString("created_at", "")
                        )
                    )
                } else {
                    Result.failure(Exception("Send message failed (${resp.code}): $respStr"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSupportTicketStatus(
        accessToken: String,
        ticketId: String,
        status: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply { put("status", status) }.toString()
            val req = buildRequest("/rest/v1/alltryon_support_tickets?id=eq.$ticketId", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .patch(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 204) Result.success(Unit)
                else Result.failure(Exception("Update ticket status failed (${resp.code})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 7. Admin Panel APIs
    // ==========================================
    suspend fun fetchAllProfiles(accessToken: String): Result<List<AdminUserProfile>> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest("/rest/v1/alltryon_profiles?order=created_at.desc&limit=200", accessToken = accessToken)
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    val list = mutableListOf<AdminUserProfile>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            AdminUserProfile(
                                id = obj.optString("id"),
                                email = obj.optString("email").takeIf { it.isNotBlank() && it != "null" },
                                fullName = obj.optString("full_name").takeIf { it.isNotBlank() && it != "null" } ?: "Member",
                                subscriptionPlan = obj.optString("subscription_plan", "free"),
                                freeTryonRemaining = obj.optInt("free_tryon_remaining", 5),
                                subscriptionExpiresAt = obj.optString("subscription_expires_at").takeIf { it.isNotBlank() && it != "null" },
                                isAdmin = obj.optBoolean("is_admin", false),
                                createdAt = obj.optString("created_at").takeIf { it.isNotBlank() && it != "null" }
                            )
                        )
                    }
                    Result.success(list)
                } else {
                    Result.failure(Exception("Fetch all profiles failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchAllPayments(accessToken: String): Result<List<AdminPaymentRecord>> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest("/rest/v1/alltryon_payments?order=created_at.desc&limit=100", accessToken = accessToken)
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful && body.startsWith("[")) {
                    val arr = JSONArray(body)
                    val list = mutableListOf<AdminPaymentRecord>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        list.add(
                            AdminPaymentRecord(
                                id = obj.optString("id"),
                                userId = obj.optString("user_id"),
                                orderId = obj.optString("order_id"),
                                transactionId = obj.optString("transaction_id").takeIf { it.isNotBlank() && it != "null" },
                                planTier = obj.optString("plan_tier", "monthly"),
                                amountAzn = obj.optDouble("amount_azn", 1.0),
                                currency = obj.optString("currency", "AZN"),
                                status = obj.optString("status", "pending"),
                                createdAt = obj.optString("created_at").takeIf { it.isNotBlank() && it != "null" },
                                verifiedAt = obj.optString("verified_at").takeIf { it.isNotBlank() && it != "null" }
                            )
                        )
                    }
                    Result.success(list)
                } else {
                    Result.failure(Exception("Fetch payments failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserProfile(
        accessToken: String,
        targetUserId: String,
        subscriptionPlan: String,
        freeTryonRemaining: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("subscription_plan", subscriptionPlan)
                put("free_tryon_remaining", freeTryonRemaining.coerceAtLeast(0))
            }.toString()

            val req = buildRequest("/rest/v1/alltryon_profiles?id=eq.$targetUserId", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .patch(payload.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 204) Result.success(Unit)
                else Result.failure(Exception("Admin update profile failed (${resp.code}): ${resp.body?.string().orEmpty()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 8. Supabase Authentication & OAuth User Fetch
    // ==========================================
    suspend fun fetchAuthUser(accessToken: String): Result<SupabaseAuthResult> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest("/auth/v1/user", accessToken = accessToken).get().build()
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val obj = JSONObject(body)
                    val userId = obj.optString("id", "")
                    val userEmail = obj.optString("email", "")
                    val meta = obj.optJSONObject("user_metadata")
                    val fullName = meta?.optString("full_name", "")?.takeIf { it.isNotBlank() }
                        ?: meta?.optString("name", "")?.takeIf { it.isNotBlank() }
                        ?: userEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
                    if (userId.isBlank()) {
                        return@withContext Result.failure(Exception("Invalid auth user response"))
                    }
                    Result.success(
                        SupabaseAuthResult(
                            accessToken = accessToken,
                            userId = userId,
                            email = userEmail,
                            fullName = fullName
                        )
                    )
                } else {
                    Result.failure(Exception("Auth user fetch failed (${resp.code})"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithEmail(
        email: String,
        password: String
    ): Result<SupabaseAuthResult> = withContext(Dispatchers.IO) {
        if (!SupabaseConfig.isConfigured()) {
            return@withContext Result.failure(IllegalStateException("Auth service not configured."))
        }
        try {
            val body = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }.toString()

            val request = buildRequest("/auth/v1/token?grant_type=password")
                .header("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                val responseStr = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val json = JSONObject(responseStr)
                    val accessToken = json.optString("access_token", "")
                    val refreshToken = json.optString("refresh_token", "").takeIf { it.isNotBlank() }
                    val userObj = json.optJSONObject("user") ?: JSONObject()
                    val userId = userObj.optString("id", "")
                    val userEmail = userObj.optString("email", email)
                    val userMeta = userObj.optJSONObject("user_metadata")
                    val fullName = userMeta?.optString("full_name", "")?.takeIf { it.isNotBlank() }
                        ?: userEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

                    Result.success(
                        SupabaseAuthResult(
                            accessToken = accessToken,
                            refreshToken = refreshToken,
                            userId = userId,
                            email = userEmail,
                            fullName = fullName
                        )
                    )
                } else {
                    val errJson = try { JSONObject(responseStr) } catch (_: Exception) { null }
                    val desc = errJson?.optString("error_description", "")?.takeIf { it.isNotBlank() }
                        ?: errJson?.optString("msg", "")?.takeIf { it.isNotBlank() }
                        ?: "Sign in failed (${response.code})"
                    Result.failure(Exception(desc))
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
            return@withContext Result.failure(IllegalStateException("Auth service not configured."))
        }
        try {
            val stdBody = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                put("data", JSONObject().apply {
                    put("full_name", fullName.trim())
                })
            }.toString()

            val stdRequest = buildRequest("/auth/v1/signup")
                .header("Content-Type", "application/json")
                .post(stdBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(stdRequest).execute().use { resp ->
                val respStr = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val json = JSONObject(respStr)
                    val token = json.optString("access_token", "")
                    val refreshToken = json.optString("refresh_token", "").takeIf { it.isNotBlank() }
                    val userObj = json.optJSONObject("user") ?: json
                    val userId = userObj.optString("id", "")
                    val userEmail = userObj.optString("email", email.trim())

                    if (token.isNotBlank() && userId.isNotBlank()) {
                        Result.success(
                            SupabaseAuthResult(
                                accessToken = token,
                                refreshToken = refreshToken,
                                userId = userId,
                                email = userEmail,
                                fullName = fullName.trim()
                            )
                        )
                    } else {
                        // Try immediate sign-in in case auto-confirm is enabled
                        signInWithEmail(email, password)
                    }
                } else {
                    val errJson = try { JSONObject(respStr) } catch (_: Exception) { null }
                    val msg = errJson?.optString("msg", "")?.takeIf { it.isNotBlank() }
                        ?: errJson?.optString("error_description", "")?.takeIf { it.isNotBlank() }
                        ?: "Sign up failed (${resp.code})"
                    Result.failure(Exception(msg))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error signUpWithEmail: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply { put("email", email.trim()) }.toString()
            val request = buildRequest("/auth/v1/recover")
                .header("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(Unit)
                else {
                    val respStr = response.body?.string().orEmpty()
                    val errJson = try { JSONObject(respStr) } catch (_: Exception) { null }
                    Result.failure(Exception(errJson?.optString("msg").orEmpty().ifBlank { "Reset request failed." }))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==========================================
    // 9. Portraits, Garments & Try-On Results
    // ==========================================
    suspend fun fetchUserPortraits(userId: String, accessToken: String? = null): Result<List<UserPhoto>> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest("/rest/v1/user_portraits?user_id=eq.$userId&order=created_at.desc", accessToken = accessToken)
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
                                title = obj.optString("title", "Personal Model"),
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
                    Result.failure(Exception("fetchUserPortraits error ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveUserPortrait(
        userId: String,
        portrait: UserPhoto,
        imageBytes: ByteArray?,
        userDisplayName: String? = null,
        accessToken: String? = null
    ): Result<UserPhoto> = withContext(Dispatchers.IO) {
        try {
            var imageUrl = portrait.localPathOrUri
            if (imageBytes != null) {
                val rawName = if (!userDisplayName.isNullOrBlank()) userDisplayName else "member"
                val userSlug = rawName.lowercase().replace(Regex("[^a-z0-9]"), "_").trim('_').ifBlank { "user" }
                val r2Key = "portraits/${userSlug}_${System.currentTimeMillis()}.jpg"
                val r2Res = r2Client.uploadFile(key = r2Key, fileBytes = imageBytes, mimeType = "image/jpeg")
                if (r2Res.isSuccess) {
                    imageUrl = r2Res.getOrThrow()
                }
            }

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

            val request = buildRequest("/rest/v1/user_portraits", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    Result.success(portrait.copy(localPathOrUri = imageUrl))
                } else {
                    Result.failure(Exception("Insert user_portrait failed ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteUserPortrait(userId: String, portraitId: String, accessToken: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            r2Client.deleteFile("portraits/$userId/$portraitId.jpg")
            val request = buildRequest("/rest/v1/user_portraits?id=eq.$portraitId&user_id=eq.$userId", accessToken = accessToken)
                .delete()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204) Result.success(Unit)
                else Result.failure(Exception("Delete portrait error ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGarment(garmentId: String, accessToken: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest("/rest/v1/catalog_garments?id=eq.$garmentId", accessToken = accessToken)
                .delete()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204) Result.success(Unit)
                else Result.failure(Exception("deleteGarment error ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun ensureGarmentExists(garment: GarmentItem, accessToken: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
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

            val request = buildRequest("/rest/v1/garments", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) Result.success(Unit)
                else Result.failure(Exception("Garment upsert error ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchUserTryOnResults(
        userId: String,
        defaultPortrait: UserPhoto,
        catalogGarments: List<GarmentItem>,
        accessToken: String? = null
    ): Result<List<TryOnResultItem>> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest("/rest/v1/tryon_results?user_id=eq.$userId&order=created_at.desc", accessToken = accessToken)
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
                                silhouetteNoteAz = "Zərif atelye kəsimi",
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
            Result.failure(e)
        }
    }

    suspend fun saveUserTryOnResult(
        userId: String,
        result: TryOnResultItem,
        imageBytes: ByteArray?,
        accessToken: String? = null
    ): Result<TryOnResultItem> = withContext(Dispatchers.IO) {
        try {
            ensureGarmentExists(result.garment, accessToken)
            var finalImageUrl = result.resultImageUrl.orEmpty()
            if (imageBytes != null) {
                val r2Res = r2Client.uploadFile(
                    key = "results/$userId/${result.id}.png",
                    fileBytes = imageBytes,
                    mimeType = "image/png"
                )
                if (r2Res.isSuccess) {
                    finalImageUrl = r2Res.getOrThrow()
                }
            }

            val jsonBody = JSONObject().apply {
                put("id", result.id)
                put("user_id", userId)
                put("garment_id", result.garment.id)
                put("result_image_url", finalImageUrl)
                put("confidence_score", result.confidenceScore.toDouble())
                put("is_saved_to_wardrobe", result.isSavedToWardrobe)
                put("is_favorite", result.isFavorite)
            }.toString()

            val request = buildRequest("/rest/v1/tryon_results", accessToken = accessToken)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 201 || response.code == 204) {
                    Result.success(result.copy(resultImageUrl = finalImageUrl))
                } else {
                    Result.failure(Exception("Save tryon_result failed ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteUserTryOnResult(userId: String, resultId: String, accessToken: String? = null): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            r2Client.deleteFile("results/$userId/$resultId.png")
            val request = buildRequest("/rest/v1/tryon_results?id=eq.$resultId&user_id=eq.$userId", accessToken = accessToken)
                .delete()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204) Result.success(Unit)
                else Result.failure(Exception("Delete tryon_result error ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
