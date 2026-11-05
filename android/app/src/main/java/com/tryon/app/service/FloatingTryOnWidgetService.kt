package com.tryon.app.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.tryon.app.MainActivity
import com.tryon.app.R
import com.tryon.app.domain.model.DetectedGarment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.abs

/**
 * Android Foreground Service managing the alltryon Lens Floating Magic Button.
 *
 * Capabilities:
 * - Operates over third-party applications (Instagram, Zara, Trendyol, Chrome).
 * - Implements SYSTEM_ALERT_WINDOW with fluid physics drag.
 * - Captures on-screen lookbooks using authorized MediaProjection & ImageReader.
 * - Performs instant on-device clothing detection via ClothingDetectionEngine.
 * - If 1 garment detected: automatically transitions to Virtual Try-On.
 * - If multiple garments detected: presents an interactive glassmorphic overlay selector.
 * - Respects Android 14+ foreground service types (FOREGROUND_SERVICE_MEDIA_PROJECTION).
 */
class FloatingTryOnWidgetService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private lateinit var detectionEngine: ClothingDetectionEngine

    private var windowManager: WindowManager? = null
    private var floatingBubbleView: View? = null
    private var selectionOverlayView: View? = null

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    private var isScanning = false

    companion object {
        const val CHANNEL_ID = "alltryon_lens_widget_channel"
        const val NOTIFICATION_ID = 2026
        const val ACTION_START = "START_FLOATING_WIDGET"
        const val ACTION_STOP = "STOP_FLOATING_WIDGET"

        var isRunning: Boolean = false
            private set
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        detectionEngine = ClothingDetectionEngine(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopFloatingWidget()
            stopSelf()
            return START_NOT_STICKY
        }

        // Start Foreground Service with MediaProjection type for Android 14+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            var fgsType = ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                fgsType = fgsType or ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            }
            startForeground(NOTIFICATION_ID, buildForegroundNotification(), fgsType)
        } else {
            startForeground(NOTIFICATION_ID, buildForegroundNotification())
        }

        isRunning = true
        showFloatingBubble()
        return START_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showFloatingBubble() {
        if (floatingBubbleView != null) return

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val sizePx = (64 * resources.displayMetrics.density).toInt()
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 400
        }

        val container = FrameLayout(this).apply {
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#121212"))
                setStroke((2.5f * resources.displayMetrics.density).toInt(), Color.parseColor("#C6FF00"))
            }
            background = bg
            elevation = 18f
        }

        val icon = ImageView(this).apply {
            setImageResource(R.drawable.alltryon_logo)
            val p = (12 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
        }
        container.addView(icon)

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isClick = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isClick = true
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dx) > 12 || abs(dy) > 12) {
                        isClick = false
                    }
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager?.updateViewLayout(container, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (isClick && !isScanning) {
                        captureAndAnalyzeScreen()
                    }
                    true
                }
                else -> false
            }
        }

        floatingBubbleView = container
        try {
            windowManager?.addView(container, params)
        } catch (_: Exception) {}
    }

    /**
     * Executes instant non-destructive screen grab via MediaProjection session
     */
    private fun captureAndAnalyzeScreen() {
        if (!MediaProjectionTokenStore.hasValidCredentials()) {
            Toast.makeText(this, "alltryon Lens: Sınaq üçün tətbiqdən icazə verin", Toast.LENGTH_SHORT).show()
            launchMainActivityForPermission()
            return
        }

        isScanning = true
        Toast.makeText(this, "alltryon Lens: Geyim axtarılır...", Toast.LENGTH_SHORT).show()

        serviceScope.launch {
            // Briefly hide bubble during capture so it doesn't occlude the garment
            floatingBubbleView?.visibility = View.INVISIBLE
            delay(120)

            val screenBitmap = grabScreenBitmap()

            floatingBubbleView?.visibility = View.VISIBLE

            if (screenBitmap == null) {
                isScanning = false
                Toast.makeText(this@FloatingTryOnWidgetService, "Ekran oxunmadı, təkrar sınayın", Toast.LENGTH_SHORT).show()
                return@launch
            }

            // Run on-device clothing detection
            val garments = detectionEngine.detectGarments(screenBitmap)
            isScanning = false

            when {
                garments.isEmpty() -> {
                    Toast.makeText(this@FloatingTryOnWidgetService, "Geyim aşkar edilmədi", Toast.LENGTH_SHORT).show()
                }
                garments.size == 1 -> {
                    // Auto-select single detected garment
                    val single = garments.first()
                    Toast.makeText(this@FloatingTryOnWidgetService, "Geyim seçildi: ${single.title}", Toast.LENGTH_SHORT).show()
                    launchVirtualTryOnWithGarment(single.previewUri ?: "")
                }
                else -> {
                    // Multiple garments found: display on-screen selector
                    showMultiGarmentSelector(garments)
                }
            }
        }
    }

    private suspend fun grabScreenBitmap(): Bitmap? = withContext(Dispatchers.IO) {
        try {
            mediaProjection = MediaProjectionTokenStore.getOrCreateMediaProjection(applicationContext)
            val mp = mediaProjection ?: return@withContext null

            val metrics = resources.displayMetrics
            val width = metrics.widthPixels
            val height = metrics.heightPixels
            val density = metrics.densityDpi

            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
            virtualDisplay = mp.createVirtualDisplay(
                "alltryon_lens_display",
                width,
                height,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader?.surface,
                null,
                null
            )

            // Allow one frame render cycle
            delay(200)

            val image = imageReader?.acquireLatestImage() ?: return@withContext null
            val planes = image.planes
            val buffer = planes[0].buffer
            val pixelStride = planes[0].pixelStride
            val rowStride = planes[0].rowStride
            val rowPadding = rowStride - pixelStride * width

            val bitmap = Bitmap.createBitmap(
                width + rowPadding / pixelStride,
                height,
                Bitmap.Config.ARGB_8888
            )
            bitmap.copyPixelsFromBuffer(buffer)
            image.close()

            // Crop excess row padding if present
            val finalBitmap = if (rowPadding > 0) {
                Bitmap.createBitmap(bitmap, 0, 0, width, height)
            } else {
                bitmap
            }

            // Clean up virtual display to free resources
            virtualDisplay?.release()
            virtualDisplay = null

            finalBitmap
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Shows an elegant floating glassmorphic card for selecting between multiple garments.
     */
    private fun showMultiGarmentSelector(garments: List<DetectedGarment>) {
        dismissMultiGarmentSelector()

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = 80
        }

        val overlayLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24 * resources.displayMetrics.density
                setColor(Color.parseColor("#181B1A"))
                setStroke((1.5f * resources.displayMetrics.density).toInt(), Color.parseColor("#33FFFFFF"))
            }
            background = bg
            val p = (18 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            elevation = 24f
        }

        // Header Title
        val header = TextView(this).apply {
            text = "alltryon Lens • Geyimi Seçin"
            setTextColor(Color.WHITE)
            textSize = 15f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        overlayLayout.addView(header)

        val rowLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, (12 * resources.displayMetrics.density).toInt(), 0, 0)
        }

        for (g in garments) {
            val itemContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((8 * resources.displayMetrics.density).toInt(), 0, (8 * resources.displayMetrics.density).toInt(), 0)
                setOnClickListener {
                    dismissMultiGarmentSelector()
                    launchVirtualTryOnWithGarment(g.previewUri ?: "")
                }
            }

            val imgView = ImageView(this).apply {
                val size = (84 * resources.displayMetrics.density).toInt()
                layoutParams = LinearLayout.LayoutParams(size, size)
                setImageBitmap(g.croppedBitmap)
                scaleType = ImageView.ScaleType.CENTER_CROP
                val imgBg = GradientDrawable().apply {
                    cornerRadius = 14 * resources.displayMetrics.density
                    setColor(Color.parseColor("#262928"))
                    setStroke(1, Color.parseColor("#55FFFFFF"))
                }
                background = imgBg
                clipToOutline = true
            }

            val label = TextView(this).apply {
                text = g.title
                setTextColor(Color.parseColor("#D7F17A"))
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding(0, 4, 0, 0)
            }

            itemContainer.addView(imgView)
            itemContainer.addView(label)
            rowLayout.addView(itemContainer)
        }

        overlayLayout.addView(rowLayout)

        selectionOverlayView = overlayLayout
        try {
            windowManager?.addView(overlayLayout, params)
        } catch (_: Exception) {}
    }

    private fun dismissMultiGarmentSelector() {
        selectionOverlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
        }
        selectionOverlayView = null
    }

    private fun launchVirtualTryOnWithGarment(imagePath: String) {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra("EXTRA_FROM_FLOATING_WIDGET", true)
            putExtra("EXTRA_TARGET_TAB", "STUDIO")
            putExtra("EXTRA_CUSTOM_GARMENT_URI", imagePath)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(openIntent)
    }

    private fun launchMainActivityForPermission() {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra("EXTRA_REQUEST_MEDIA_PROJECTION", true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(openIntent)
    }

    private fun stopFloatingWidget() {
        isRunning = false
        dismissMultiGarmentSelector()
        floatingBubbleView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
        }
        floatingBubbleView = null

        virtualDisplay?.release()
        virtualDisplay = null
        imageReader?.close()
        imageReader = null
    }

    override fun onDestroy() {
        stopFloatingWidget()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "alltryon Lens Xidməti",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Instagram və alış-veriş tətbiqlərində ekran geyimlərini aşkar edir"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val stopIntent = Intent(this, FloatingTryOnWidgetService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("alltryon Lens • Alış-veriş Rejimi Aktivdir")
            .setContentText("İstənilən tətbiqdə nişana toxunaraq geyimi anında aşkarlayın")
            .setSmallIcon(R.drawable.alltryon_logo)
            .setContentIntent(openPending)
            .addAction(R.drawable.logo_lime_slash, "Lens-i Bağla", stopPending)
            .setOngoing(true)
            .build()
    }
}
