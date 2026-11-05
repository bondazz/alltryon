package com.tryon.app.service

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager

/**
 * Manages the authorized MediaProjection session for alltryon Lens.
 * Ensures a single authorized session is captured during Shopping Mode and reused
 * across multiple floating scans without bothering the user with repeated system dialogs.
 */
object MediaProjectionTokenStore {
    var resultCode: Int = Activity.RESULT_CANCELED
        private set
    var data: Intent? = null
        private set

    private var activeMediaProjection: MediaProjection? = null

    fun setCredentials(code: Int, intentData: Intent) {
        resultCode = code
        data = intentData
    }

    fun hasValidCredentials(): Boolean =
        resultCode == Activity.RESULT_OK && data != null

    fun getOrCreateMediaProjection(context: Context): MediaProjection? {
        if (activeMediaProjection != null) return activeMediaProjection
        val intentData = data ?: return null
        val mpManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        activeMediaProjection = mpManager?.getMediaProjection(resultCode, intentData)
        return activeMediaProjection
    }

    fun clear() {
        try {
            activeMediaProjection?.stop()
        } catch (_: Exception) {}
        activeMediaProjection = null
        resultCode = Activity.RESULT_CANCELED
        data = null
    }
}
