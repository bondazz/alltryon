package com.tryon.app.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object CloudflareR2Config {
    val ACCOUNT_ID = System.getenv("R2_ACCOUNT_ID") ?: "2b079fb369cb232d35182f81120b85b1"
    const val BUCKET_NAME = "alltryon"
    val ACCESS_KEY_ID = System.getenv("R2_ACCESS_KEY_ID") ?: "7eb1a4e526d8187483cefd4040e537f3"
    val SECRET_ACCESS_KEY = System.getenv("R2_SECRET_ACCESS_KEY") ?: "0b9a20328aedb31a10e4e9cea2ac2ec6cb606fabbf35dd14c0876ea1a00d805c"
    val S3_HOST = "$ACCOUNT_ID.r2.cloudflarestorage.com"
    const val PUBLIC_BASE_URL = "https://pub-b6436a97558e4936bfa0172221653cf7.r2.dev"
    const val REGION = "auto"
    const val SERVICE = "s3"
}

/**
 * Pure Kotlin/Java implementation of AWS Signature Version 4 (SigV4)
 * for Cloudflare R2 Object Storage. Zero external SDK overhead.
 */
class CloudflareR2Client(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val TAG = "CloudflareR2Client"
    }

    suspend fun uploadFile(
        key: String,
        fileBytes: ByteArray,
        mimeType: String = "image/jpeg"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanKey = key.trimStart('/')
            val host = CloudflareR2Config.S3_HOST
            val bucket = CloudflareR2Config.BUCKET_NAME

            val now = Date()
            val amzFormat = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val dateStampFormat = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val amzDate = amzFormat.format(now)
            val dateStamp = dateStampFormat.format(now)

            val payloadHash = sha256Hex(fileBytes)

            val canonicalUri = "/$bucket/$cleanKey"
            val canonicalQueryString = ""
            val canonicalHeaders = "host:$host\nx-amz-content-sha256:$payloadHash\nx-amz-date:$amzDate\n"
            val signedHeaders = "host;x-amz-content-sha256;x-amz-date"

            val canonicalRequest = "PUT\n" +
                    "$canonicalUri\n" +
                    "$canonicalQueryString\n" +
                    "$canonicalHeaders\n" +
                    "$signedHeaders\n" +
                    payloadHash

            val algorithm = "AWS4-HMAC-SHA256"
            val credentialScope = "$dateStamp/${CloudflareR2Config.REGION}/${CloudflareR2Config.SERVICE}/aws4_request"
            val stringToSign = "$algorithm\n" +
                    "$amzDate\n" +
                    "$credentialScope\n" +
                    sha256Hex(canonicalRequest.toByteArray(Charsets.UTF_8))

            val signingKey = getSignatureKey(
                key = CloudflareR2Config.SECRET_ACCESS_KEY,
                dateStamp = dateStamp,
                regionName = CloudflareR2Config.REGION,
                serviceName = CloudflareR2Config.SERVICE
            )
            val signature = hmacSha256Hex(signingKey, stringToSign)

            val authHeader = "$algorithm Credential=${CloudflareR2Config.ACCESS_KEY_ID}/$credentialScope, " +
                    "SignedHeaders=$signedHeaders, Signature=$signature"

            val url = "https://$host/$bucket/$cleanKey"
            val requestBody = fileBytes.toRequestBody(mimeType.toMediaType())

            val request = Request.Builder()
                .url(url)
                .header("Host", host)
                .header("x-amz-date", amzDate)
                .header("x-amz-content-sha256", payloadHash)
                .header("Authorization", authHeader)
                .header("Content-Type", mimeType)
                .put(requestBody)
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val publicUrl = "${CloudflareR2Config.PUBLIC_BASE_URL}/$cleanKey"
                    Log.d(TAG, "Uploaded to Cloudflare R2 successfully: $publicUrl")
                    Result.success(publicUrl)
                } else {
                    val err = response.body?.string().orEmpty()
                    Log.e(TAG, "R2 upload failed ${response.code}: $err")
                    Result.failure(Exception("Cloudflare R2 upload failed (${response.code}): $err"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error uploadFile to R2: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteFile(key: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val cleanKey = key.trimStart('/')
            val host = CloudflareR2Config.S3_HOST
            val bucket = CloudflareR2Config.BUCKET_NAME

            val now = Date()
            val amzFormat = SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val dateStampFormat = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val amzDate = amzFormat.format(now)
            val dateStamp = dateStampFormat.format(now)

            val emptyBodyHash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"

            val canonicalUri = "/$bucket/$cleanKey"
            val canonicalQueryString = ""
            val canonicalHeaders = "host:$host\nx-amz-content-sha256:$emptyBodyHash\nx-amz-date:$amzDate\n"
            val signedHeaders = "host;x-amz-content-sha256;x-amz-date"

            val canonicalRequest = "DELETE\n" +
                    "$canonicalUri\n" +
                    "$canonicalQueryString\n" +
                    "$canonicalHeaders\n" +
                    "$signedHeaders\n" +
                    emptyBodyHash

            val algorithm = "AWS4-HMAC-SHA256"
            val credentialScope = "$dateStamp/${CloudflareR2Config.REGION}/${CloudflareR2Config.SERVICE}/aws4_request"
            val stringToSign = "$algorithm\n" +
                    "$amzDate\n" +
                    "$credentialScope\n" +
                    sha256Hex(canonicalRequest.toByteArray(Charsets.UTF_8))

            val signingKey = getSignatureKey(
                key = CloudflareR2Config.SECRET_ACCESS_KEY,
                dateStamp = dateStamp,
                regionName = CloudflareR2Config.REGION,
                serviceName = CloudflareR2Config.SERVICE
            )
            val signature = hmacSha256Hex(signingKey, stringToSign)

            val authHeader = "$algorithm Credential=${CloudflareR2Config.ACCESS_KEY_ID}/$credentialScope, " +
                    "SignedHeaders=$signedHeaders, Signature=$signature"

            val url = "https://$host/$bucket/$cleanKey"

            val request = Request.Builder()
                .url(url)
                .header("Host", host)
                .header("x-amz-date", amzDate)
                .header("x-amz-content-sha256", emptyBodyHash)
                .header("Authorization", authHeader)
                .delete()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code == 204 || response.code == 404) {
                    Log.d(TAG, "Deleted from Cloudflare R2 successfully: $cleanKey")
                    Result.success(true)
                } else {
                    val err = response.body?.string().orEmpty()
                    Log.e(TAG, "R2 delete failed ${response.code}: $err")
                    Result.failure(Exception("Cloudflare R2 delete failed (${response.code}): $err"))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleteFile from R2: ${e.message}", e)
            Result.failure(e)
        }
    }

    private fun sha256Hex(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun hmacSha256(key: ByteArray, data: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(data.toByteArray(Charsets.UTF_8))
    }

    private fun hmacSha256Hex(key: ByteArray, data: String): String {
        return hmacSha256(key, data).joinToString("") { "%02x".format(it) }
    }

    private fun getSignatureKey(
        key: String,
        dateStamp: String,
        regionName: String,
        serviceName: String
    ): ByteArray {
        val kSecret = ("AWS4$key").toByteArray(Charsets.UTF_8)
        val kDate = hmacSha256(kSecret, dateStamp)
        val kRegion = hmacSha256(kDate, regionName)
        val kService = hmacSha256(kRegion, serviceName)
        return hmacSha256(kService, "aws4_request")
    }
}

