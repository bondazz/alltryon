package com.tryon.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tryon.app.data.repository.TryOnCatalogRepository
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierPortraitAndGarmentCanvas
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.AtelierSecondaryButton
import com.tryon.app.ui.components.LanguagePillSelector
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassSurface
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.tryon.app.ui.theme.LocalTryOnColors
import kotlinx.coroutines.delay

/**
 * Screen 01: 5-Second Video Splash Screen
 * Plays the official alltryon brand video seamlessly via TextureView,
 * eliminating SurfaceView z-order black screen issues on Compose.
 */
@Composable
fun LaunchScreen(
    onSplashFinished: () -> Unit
) {
    val colors = LocalTryOnColors.current
    var hasFinished by remember { mutableStateOf(false) }

    fun finishSplash() {
        if (!hasFinished) {
            hasFinished = true
            onSplashFinished()
        }
    }

    // Safety timeout: transition after 5.15 seconds (Alltryon-Atelier-120fps.mp4 is 4.90s)
    LaunchedEffect(Unit) {
        delay(5150L)
        finishSplash()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.primaryCanvas),
        contentAlignment = Alignment.Center
    ) {
        // Instant visual anchor: First frame of video displayed with 0ms delay
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.tryon.app.R.drawable.splash_frame_first),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val textureView = TextureView(ctx)
                textureView.apply {
                    addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                        adjustTextureAspectRatio(textureView, 1080, 1920)
                    }

                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var player: MediaPlayer? = null

                        override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                            try {
                                adjustTextureAspectRatio(textureView, 1080, 1920, width, height)
                                val surface = Surface(surfaceTexture)
                                player = MediaPlayer().apply {
                                    setSurface(surface)
                                    setVolume(0f, 0f) // Completely silent splash as requested
                                    val videoUri = Uri.parse(
                                        "android.resource://${ctx.packageName}/${com.tryon.app.R.raw.splash_video}"
                                    )
                                    setDataSource(ctx, videoUri)
                                    setOnVideoSizeChangedListener { _, w, h ->
                                        if (w > 0 && h > 0) {
                                            adjustTextureAspectRatio(textureView, w, h)
                                        }
                                    }
                                    setOnPreparedListener { mp ->
                                        val vw = mp.videoWidth.takeIf { it > 0 } ?: 1080
                                        val vh = mp.videoHeight.takeIf { it > 0 } ?: 1920
                                        adjustTextureAspectRatio(textureView, vw, vh)
                                        mp.isLooping = false
                                        mp.setVolume(0f, 0f) // Ensure 0 volume
                                        mp.start()
                                    }
                                    setOnCompletionListener {
                                        finishSplash()
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        finishSplash()
                                        true
                                    }
                                    prepareAsync()
                                }
                            } catch (e: Exception) {
                                finishSplash()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                            adjustTextureAspectRatio(textureView, 1080, 1920, width, height)
                        }

                        override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                            try {
                                player?.stop()
                                player?.release()
                                player = null
                            } catch (_: Exception) {}
                            return true
                        }

                        override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
                    }
                }
            }
        )
    }
}

/**
 * Adjusts TextureView matrix transform so the 9:16 video preserves its exact natural proportions
 * via uniform center-crop, preventing vertical elongation or distortion on modern tall screens (e.g. 20:9, 19.5:9).
 */
private fun adjustTextureAspectRatio(
    textureView: TextureView,
    videoWidth: Int,
    videoHeight: Int,
    surfaceWidth: Int = 0,
    surfaceHeight: Int = 0
) {
    val viewWidth = if (textureView.width > 0) textureView.width.toFloat() else surfaceWidth.toFloat()
    val viewHeight = if (textureView.height > 0) textureView.height.toFloat() else surfaceHeight.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val viewRatio = viewWidth / viewHeight
    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

    var scaleX = 1f
    var scaleY = 1f

    if (viewRatio > videoRatio) {
        // View is wider than video: uniform scale by width
        scaleY = (viewWidth / videoWidth.toFloat()) / (viewHeight / videoHeight.toFloat())
    } else {
        // View is taller than video (e.g. 20:9 on modern phones): uniform scale by height
        scaleX = (viewHeight / videoHeight.toFloat()) / (viewWidth / videoWidth.toFloat())
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}

/**
 * Screen 02: Onboarding & Value Proposition Flow
 * Designed with verticalScroll and adaptive spacing so nothing overlaps on compact or tall phones.
 */
@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFinishOnboarding: () -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val adaptive = LocalAdaptiveLayout.current

    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    val samplePhoto = TryOnCatalogRepository.defaultPortraits().first()
    val sampleGarment = TryOnCatalogRepository.curatedGarments().first()

    val steps = listOf(
        Triple(strings.onboardingStep1Title, strings.onboardingStep1Body, Icons.Outlined.CameraAlt),
        Triple(strings.onboardingStep2Title, strings.onboardingStep2Body, Icons.Outlined.Checkroom),
        Triple(strings.onboardingStep3Title, strings.onboardingStep3Body, Icons.Outlined.AutoAwesome)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassAmbientBackdrop(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = adaptive.horizontalPadding, vertical = adaptive.verticalSpacing),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
        // Top Header: Brand Monogram + Live Language Pill + Skip CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.brandTitle,
                style = MaterialTheme.typography.titleLarge,
                color = colors.primaryText
            )

            LanguagePillSelector(
                selectedCode = currentLanguage.code,
                onSelectCode = { code ->
                    onSelectLanguage(AppLanguage.fromCode(code))
                }
            )

            Text(
                text = strings.skip,
                style = MaterialTheme.typography.labelLarge,
                color = colors.secondaryText,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onFinishOnboarding)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(adaptive.verticalSpacing))

        // Editorial Preview Card
        AtelierHairlineCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(adaptive.cardPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val previewHeight = if (adaptive.isCompactScreen) 210.dp else 280.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(previewHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(12.dp))
                ) {
                    AtelierPortraitAndGarmentCanvas(
                        userPhoto = samplePhoto,
                        garment = sampleGarment,
                        isAfterTryOn = currentStep >= 1,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Step badge overlay in top-left safe corner (Liquid Glass)
                    LiquidGlassSurface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 14.dp,
                        elevation = 4.dp,
                        darkTinted = true
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = steps[currentStep].third,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${currentStep + 1} / 3",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = currentStep,
                    label = "onboarding_step_text"
                ) { stepIdx ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = steps[stepIdx].first,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.primaryText
                        )
                        Text(
                            text = steps[stepIdx].second,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.secondaryText
                        )
                    }
                }

                // Step Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        val active = index == currentStep
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) colors.primaryCtaBg else colors.hairlineBorder)
                                .clickable { currentStep = index }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(adaptive.verticalSpacing))

        // Bottom Non-Overlapping Action Stack
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentStep < 2) {
                AtelierPrimaryButton(
                    text = strings.nextStep,
                    onClick = { currentStep += 1 },
                    modifier = Modifier.fillMaxWidth()
                )
                AtelierSecondaryButton(
                    text = strings.continueAsGuest,
                    onClick = onFinishOnboarding,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                AtelierPrimaryButton(
                    text = strings.continueAsGuest,
                    onClick = onFinishOnboarding,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        }
    }
}
