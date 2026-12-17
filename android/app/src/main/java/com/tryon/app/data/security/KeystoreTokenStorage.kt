package com.tryon.app.data.security

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.ThemePreference
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Native Android Keystore AES-256-GCM & EncryptedSharedPreferences storage
 * for session tokens, privacy consents, and user preferences.
 */
class KeystoreTokenStorage(context: Context) {

    private val prefs: SharedPreferences = createSecurePreferences(context)

    private fun createSecurePreferences(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            // Fallback in unit test or JVM environments where hardware Keystore is unavailable
            context.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
        }
    }

    fun getOrCreateUserId(): String {
        val existing = prefs.getString(KEY_USER_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val newId = java.util.UUID.randomUUID().toString()
        prefs.edit().putString(KEY_USER_ID, newId).apply()
        return newId
    }

    fun setUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun isAuthenticated(): Boolean {
        return prefs.getBoolean(KEY_IS_AUTHENTICATED, false)
    }

    fun setAuthenticated(authenticated: Boolean) {
        prefs.edit().putBoolean(KEY_IS_AUTHENTICATED, authenticated).apply()
    }

    fun saveUserEmail(email: String?) {
        if (email == null) {
            prefs.edit().remove(KEY_USER_EMAIL).apply()
        } else {
            prefs.edit().putString(KEY_USER_EMAIL, email).apply()
        }
    }

    fun getUserEmail(): String? {
        return prefs.getString(KEY_USER_EMAIL, null)
    }

    fun saveUserDisplayName(name: String?) {
        if (name == null) {
            prefs.edit().remove(KEY_USER_DISPLAY_NAME).apply()
        } else {
            prefs.edit().putString(KEY_USER_DISPLAY_NAME, name).apply()
        }
    }

    fun getUserDisplayName(): String? {
        return prefs.getString(KEY_USER_DISPLAY_NAME, null)
    }

    fun saveAuthMode(mode: com.tryon.app.domain.model.AuthMode) {
        prefs.edit().putString(KEY_AUTH_MODE, mode.name).apply()
    }

    fun getAuthMode(): com.tryon.app.domain.model.AuthMode {
        val modeStr = prefs.getString(KEY_AUTH_MODE, com.tryon.app.domain.model.AuthMode.GUEST.name)
        return try {
            com.tryon.app.domain.model.AuthMode.valueOf(modeStr ?: com.tryon.app.domain.model.AuthMode.GUEST.name)
        } catch (_: Exception) {
            com.tryon.app.domain.model.AuthMode.GUEST
        }
    }

    fun signOut() {
        prefs.edit()
            .putBoolean(KEY_IS_AUTHENTICATED, false)
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_DISPLAY_NAME)
            .remove(KEY_IS_ADMIN)
            .remove(KEY_PENDING_ORDER_ID)
            .remove("free_tryon_remaining_v1")
            .remove("subscription_plan_key_v1")
            .putString(KEY_AUTH_MODE, com.tryon.app.domain.model.AuthMode.GUEST.name)
            .apply()
    }

    fun saveRefreshToken(token: String?) {
        if (token.isNullOrBlank()) {
            prefs.edit().remove(KEY_REFRESH_TOKEN).apply()
        } else {
            val encrypted = encryptWithKeystoreOrRaw(token)
            prefs.edit().putString(KEY_REFRESH_TOKEN, encrypted).apply()
        }
    }

    fun getRefreshToken(): String? {
        val stored = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        return decryptWithKeystoreOrRaw(stored)
    }

    fun saveIsAdmin(isAdmin: Boolean) {
        prefs.edit().putBoolean(KEY_IS_ADMIN, isAdmin).apply()
    }

    fun getIsAdmin(): Boolean {
        return prefs.getBoolean(KEY_IS_ADMIN, false)
    }

    fun savePendingOrderId(orderId: String?) {
        if (orderId.isNullOrBlank()) {
            prefs.edit().remove(KEY_PENDING_ORDER_ID).apply()
        } else {
            prefs.edit().putString(KEY_PENDING_ORDER_ID, orderId).apply()
        }
    }

    fun getPendingOrderId(): String? {
        return prefs.getString(KEY_PENDING_ORDER_ID, null)
    }

    fun saveAccessToken(token: String) {
        val encrypted = encryptWithKeystoreOrRaw(token)
        prefs.edit().putString(KEY_ACCESS_TOKEN, encrypted).apply()
    }

    fun getAccessToken(): String? {
        val stored = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        return decryptWithKeystoreOrRaw(stored)
    }

    fun clearTokens() {
        prefs.edit().remove(KEY_ACCESS_TOKEN).apply()
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun getLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.AZ.code) ?: AppLanguage.AZ.code
        return AppLanguage.fromCode(code)
    }

    fun saveThemePreference(theme: ThemePreference) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun getThemePreference(): ThemePreference {
        val name = prefs.getString(KEY_THEME, ThemePreference.SYSTEM.name)
        return ThemePreference.entries.firstOrNull { it.name == name } ?: ThemePreference.SYSTEM
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply()
    }

    fun getSelectedAvatarIndex(): Int {
        val existing = prefs.getInt(KEY_AVATAR_PRESET_INDEX, -1)
        if (existing in 1..12) return existing
        val randomIdx = (1..12).random()
        saveSelectedAvatarIndex(randomIdx)
        return randomIdx
    }

    fun saveSelectedAvatarIndex(index: Int) {
        prefs.edit().putInt(KEY_AVATAR_PRESET_INDEX, index.coerceIn(1, 12)).apply()
    }

    fun getDeletedPortraitIds(): Set<String> {
        return prefs.getStringSet(KEY_DELETED_PORTRAIT_IDS, emptySet()) ?: emptySet()
    }

    fun addDeletedPortraitId(id: String) {
        val current = getDeletedPortraitIds().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet(KEY_DELETED_PORTRAIT_IDS, current).apply()
    }

    fun getDeletedGarmentIds(): Set<String> {
        return prefs.getStringSet(KEY_DELETED_GARMENT_IDS, emptySet()) ?: emptySet()
    }

    fun addDeletedGarmentId(id: String) {
        val current = getDeletedGarmentIds().toMutableSet()
        current.add(id)
        prefs.edit().putStringSet(KEY_DELETED_GARMENT_IDS, current).apply()
    }

    fun getFreeTryOnRemaining(): Int {
        if (!prefs.contains("free_tryon_remaining_v1")) {
            prefs.edit().putInt("free_tryon_remaining_v1", 5).apply()
            return 5
        }
        return prefs.getInt("free_tryon_remaining_v1", 5).coerceAtLeast(0)
    }

    fun saveFreeTryOnRemaining(remaining: Int) {
        prefs.edit().putInt("free_tryon_remaining_v1", remaining.coerceAtLeast(0)).apply()
    }

    fun getSubscriptionPlanKey(): String {
        return prefs.getString("subscription_plan_key_v1", "free") ?: "free"
    }

    fun saveSubscriptionPlanKey(planKey: String) {
        prefs.edit().putString("subscription_plan_key_v1", planKey).apply()
    }

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false)
    }

    private fun getOrCreateAesKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getEntry(KEYSTORE_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (existing != null) return existing.secretKey

            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )
            val spec = KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        } catch (_: Exception) {
            null
        }
    }

    private fun encryptWithKeystoreOrRaw(plainText: String): String {
        val secretKey = getOrCreateAesKey() ?: return plainText
        return try {
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(1 + iv.size + cipherBytes.size)
            combined[0] = iv.size.toByte()
            System.arraycopy(iv, 0, combined, 1, iv.size)
            System.arraycopy(cipherBytes, 0, combined, 1 + iv.size, cipherBytes.size)
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (_: Exception) {
            plainText
        }
    }

    private fun decryptWithKeystoreOrRaw(encoded: String): String {
        val secretKey = getOrCreateAesKey() ?: return encoded
        return try {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            val ivLength = combined[0].toInt()
            val iv = combined.copyOfRange(1, 1 + ivLength)
            val cipherBytes = combined.copyOfRange(1 + ivLength, combined.size)
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (_: Exception) {
            encoded
        }
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEYSTORE_ALIAS = "tryon_atelier_session_key_v1"
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        private const val PREFS_FILE_NAME = "tryon_encrypted_atelier_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_THEME = "app_theme"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_USER_ID = "USER_ID_UUID"
        private const val KEY_IS_AUTHENTICATED = "is_authenticated_user"
        private const val KEY_USER_EMAIL = "authenticated_user_email"
        private const val KEY_USER_DISPLAY_NAME = "authenticated_user_display_name"
        private const val KEY_AUTH_MODE = "authenticated_auth_mode"
        private const val KEY_AVATAR_PRESET_INDEX = "user_avatar_preset_index"
        private const val KEY_DELETED_PORTRAIT_IDS = "deleted_portrait_ids"
        private const val KEY_DELETED_GARMENT_IDS = "deleted_garment_ids"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_IS_ADMIN = "user_is_admin"
        private const val KEY_PENDING_ORDER_ID = "pending_epoint_order_id"
    }
}
