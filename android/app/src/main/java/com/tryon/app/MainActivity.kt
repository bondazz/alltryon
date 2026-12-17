package com.tryon.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tryon.app.ui.TryOnAppRoot
import com.tryon.app.viewmodel.MainTab
import com.tryon.app.viewmodel.TryOnViewModel

class MainActivity : ComponentActivity() {

    private var activeViewModel: TryOnViewModel? = null
    private var lastHandledDeepLink: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        // Request native highest refresh rate (120Hz / 144Hz) for ultra-fluid animations
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.supportedModes?.maxByOrNull { it.refreshRate }?.let { bestMode ->
                val params = window.attributes
                params.preferredDisplayModeId = bestMode.modeId
                window.attributes = params
            }
        }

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

    private fun handleIntent(intent: Intent?, viewModel: TryOnViewModel) {
        if (intent == null) return

        // Deep link callbacks: alltryon://auth-callback and alltryon://payment-result
        val dataUri = intent.data
        if (dataUri != null && dataUri.scheme == "alltryon") {
            val rawUri = dataUri.toString()
            if (rawUri != lastHandledDeepLink) {
                lastHandledDeepLink = rawUri
                when (dataUri.host) {
                    "auth-callback" -> {
                        val params = parseFragmentAndQuery(dataUri)
                        val accessToken = params["access_token"].orEmpty()
                        val refreshToken = params["refresh_token"]
                        if (accessToken.isNotBlank()) {
                            viewModel.handleOAuthCallback(accessToken, refreshToken)
                        }
                        intent.data = null
                        return
                    }
                    "payment-result" -> {
                        val params = parseFragmentAndQuery(dataUri)
                        val orderId = params["order_id"]
                        viewModel.verifyEpointPayment(orderId)
                        intent.data = null
                        return
                    }
                }
            }
        }

        // 0. Check if a custom garment image was grabbed by Floating Widget (from Trendyol / screenshot)
        val customGarmentUri = intent.getStringExtra("EXTRA_CUSTOM_GARMENT_URI")
        if (!customGarmentUri.isNullOrBlank()) {
            viewModel.addCustomGarmentFromGallery(customGarmentUri)
            viewModel.selectTab(MainTab.STUDIO)
            return
        }

        // 1. Check if opened from Floating Overlay Widget
        if (intent.getBooleanExtra("EXTRA_FROM_FLOATING_WIDGET", false)) {
            viewModel.selectTab(MainTab.STUDIO)
            if (intent.getBooleanExtra("EXTRA_OPEN_GARMENT_SOURCE_SHEET", false)) {
                viewModel.openGarmentSourceSheet(true)
            }
        }

        // 2. Check if shared image from Trendyol, Instagram, Chrome, etc.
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

    private fun parseFragmentAndQuery(uri: Uri): Map<String, String> {
        val result = mutableMapOf<String, String>()
        uri.queryParameterNames.forEach { name ->
            uri.getQueryParameter(name)?.let { result[name] = it }
        }
        val fragment = uri.fragment.orEmpty()
        if (fragment.isNotBlank()) {
            fragment.split("&").forEach { pair ->
                val idx = pair.indexOf('=')
                if (idx > 0) {
                    val key = Uri.decode(pair.substring(0, idx))
                    val value = Uri.decode(pair.substring(idx + 1))
                    result[key] = value
                }
            }
        }
        return result
    }
}
