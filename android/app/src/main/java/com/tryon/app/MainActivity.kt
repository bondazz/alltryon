package com.tryon.app

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tryon.app.service.FloatingTryOnWidgetService
import com.tryon.app.service.MediaProjectionTokenStore
import com.tryon.app.ui.TryOnAppRoot
import com.tryon.app.viewmodel.MainTab
import com.tryon.app.viewmodel.TryOnViewModel

class MainActivity : ComponentActivity() {

    private var activeViewModel: TryOnViewModel? = null

    // Launcher for MediaProjection screen capture authorization (Shopping Mode)
    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            MediaProjectionTokenStore.setCredentials(result.resultCode, result.data!!)
            startFloatingLensService()
        } else {
            Toast.makeText(this, "alltryon Lens: Ekran oxuma icazəsi verilmədi", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher for SYSTEM_ALERT_WINDOW (Draw over other apps)
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Settings.canDrawOverlays(this)) {
            requestMediaProjectionPermission()
        } else {
            Toast.makeText(this, "alltryon Lens üçün 'Digər tətbiqlər üzərində göstər' icazəsi lazımdır", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TryOnApplication

        setContent {
            val tryOnViewModel: TryOnViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return TryOnViewModel(
                            tokenStorage = app.tokenStorage,
                            apiClient = app.apiClient,
                            openAiTryOnService = app.openAiTryOnService,
                            appContext = applicationContext
                        ) as T
                    }
                }
            )
            activeViewModel = tryOnViewModel

            handleIntent(intent, tryOnViewModel)

            TryOnAppRoot(viewModel = tryOnViewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        activeViewModel?.let { handleIntent(intent, it) }
    }

    fun startShoppingMode() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            overlayPermissionLauncher.launch(intent)
            return
        }

        if (!MediaProjectionTokenStore.hasValidCredentials()) {
            requestMediaProjectionPermission()
        } else {
            startFloatingLensService()
        }
    }

    private fun requestMediaProjectionPermission() {
        val mpManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjectionLauncher.launch(mpManager.createScreenCaptureIntent())
    }

    private fun startFloatingLensService() {
        val serviceIntent = Intent(this, FloatingTryOnWidgetService::class.java).apply {
            action = FloatingTryOnWidgetService.ACTION_START
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        Toast.makeText(this, "alltryon Lens aktivləşdirildi! Alış-veriş tətbiqlərində istifadə edin", Toast.LENGTH_SHORT).show()
    }

    private fun handleIntent(intent: Intent?, viewModel: TryOnViewModel) {
        if (intent == null) return

        if (intent.getBooleanExtra("EXTRA_REQUEST_MEDIA_PROJECTION", false)) {
            startShoppingMode()
            return
        }

        // Check if a custom garment image was grabbed by alltryon Lens
        val customGarmentUri = intent.getStringExtra("EXTRA_CUSTOM_GARMENT_URI")
        if (!customGarmentUri.isNullOrBlank()) {
            viewModel.addCustomGarmentFromGallery(customGarmentUri)
            viewModel.selectTab(MainTab.STUDIO)
            return
        }

        // Check if opened from Floating Overlay Widget
        if (intent.getBooleanExtra("EXTRA_FROM_FLOATING_WIDGET", false)) {
            viewModel.selectTab(MainTab.STUDIO)
            if (intent.getBooleanExtra("EXTRA_OPEN_GARMENT_SOURCE_SHEET", false)) {
                viewModel.openGarmentSourceSheet(true)
            }
        }

        // Check if shared image from Trendyol, Instagram, Chrome, etc.
        if (intent.action == Intent.ACTION_SEND) {
            val type = intent.type.orEmpty()
            if (type.startsWith("image/")) {
                val imageUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (imageUri != null) {
                    viewModel.addCustomGarmentFromGallery(imageUri.toString())
                    viewModel.selectTab(MainTab.STUDIO)
                }
            }
        }
    }
}
