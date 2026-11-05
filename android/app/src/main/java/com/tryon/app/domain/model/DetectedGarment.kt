package com.tryon.app.domain.model

import android.graphics.Bitmap
import android.graphics.RectF

/**
 * Represents a single garment detected on screen by alltryon Lens.
 */
data class DetectedGarment(
    val id: String,
    val category: GarmentCategory,
    val confidence: Float,
    val boundingBox: RectF,
    val croppedBitmap: Bitmap,
    val previewUri: String? = null,
    val title: String,
    val colorToneHex: Long = 0xFF171B1A
)
