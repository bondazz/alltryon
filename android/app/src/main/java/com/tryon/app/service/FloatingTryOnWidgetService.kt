package com.tryon.app.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.MediaStore
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.tryon.app.MainActivity
import com.tryon.app.R
import kotlin.math.abs

class FloatingTryOnWidgetService : Service() {

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null

    companion object {
        const val CHANNEL_ID = "alltryon_floating_widget_channel"
        const val NOTIFICATION_ID = 2026
        const val ACTION_START = "START_FLOATING_WIDGET"
        const val ACTION_STOP = "STOP_FLOATING_WIDGET"
        var isRunning: Boolean = false
            private set
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopFloatingWidget()
            stopSelf()
            return START_NOT_STICKY
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                buildForegroundNotification(),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, buildForegroundNotification())
        }
        isRunning = true
        showFloatingBubble()
        return START_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showFloatingBubble() {
        if (floatingView != null) return

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val sizePx = (60 * resources.displayMetrics.density).toInt()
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

        // Circular Floating Button with Atelier Styling
        val bubble = ImageView(this).apply {
            setImageResource(R.drawable.alltryon_logo)
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#121212"))
                setStroke((2 * resources.displayMetrics.density).toInt(), Color.parseColor("#C6FF00")) // Lime accent
            }
            background = bg
            val p = (10 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            elevation = 16f
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isClick = false

        bubble.setOnTouchListener { _, event ->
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
                    if (abs(dx) > 10 || abs(dy) > 10) {
                        isClick = false
                    }
                    params.x = initialX + dx
                    params.y = initialY + dy
                    windowManager?.updateViewLayout(bubble, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (isClick) {
                        val recentUri = getLatestMediaImageUri()
                        val openAppIntent = Intent(this, MainActivity::class.java).apply {
                            action = Intent.ACTION_VIEW
                            putExtra("EXTRA_FROM_FLOATING_WIDGET", true)
                            putExtra("EXTRA_TARGET_TAB", "STUDIO")
                            if (recentUri != null) {
                                putExtra("EXTRA_CUSTOM_GARMENT_URI", recentUri.toString())
                            } else {
                                putExtra("EXTRA_OPEN_GARMENT_SOURCE_SHEET", true)
                            }
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                        if (recentUri != null) {
                            Toast.makeText(this, "Trendyol / Ekran geyimi ALLTRYON-a əlavə edildi!", Toast.LENGTH_SHORT).show()
                        }
                        startActivity(openAppIntent)
                    }
                    true
                }
                else -> false
            }
        }

        floatingView = bubble
        try {
            windowManager?.addView(bubble, params)
        } catch (_: Exception) {}
    }

    private fun stopFloatingWidget() {
        isRunning = false
        floatingView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {}
        }
        floatingView = null
    }

    private fun getLatestMediaImageUri(): android.net.Uri? {
        return try {
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATE_ADDED
            )
            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
            val cursor = contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val idCol = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    val dateCol = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                    val id = it.getLong(idCol)
                    val dateAddedSeconds = it.getLong(dateCol)
                    val currentSeconds = System.currentTimeMillis() / 1000
                    // If image was taken or saved within the last 15 minutes (900 seconds)
                    if (currentSeconds - dateAddedSeconds < 900) {
                        return ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    override fun onDestroy() {
        stopFloatingWidget()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "alltryon Üzən Sınaq Düyməsi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Trendyol və mağazalarda geyimləri tez sınaqdan keçirmək üçün aktivdir"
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
            .setContentTitle("alltryon Üzən Sınaq Düyməsi Aktivdir")
            .setContentText("Trendyol və digər tətbiqlərdə ekrandakı nişana toxunaraq geyimi sınayın")
            .setSmallIcon(R.drawable.alltryon_logo)
            .setContentIntent(openPending)
            .addAction(R.drawable.logo_lime_slash, "Düyməni Bağla", stopPending)
            .setOngoing(true)
            .build()
    }
}

