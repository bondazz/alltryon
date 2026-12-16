package com.tryon.app.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.tryon.app.R
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Screen 01: 3-Second 120fps Silent Splash Screen (`Alltryon-Atelier-3s-120fps.mp4`)
 * Plays once per fresh cold start via TextureView with instant first-frame anchor.
 */
@Composable
fun LaunchScreen(
    onSplashFinished: () -> Unit
) {
    var hasFinished by remember { mutableStateOf(false) }

    fun finishSplash() {
        if (!hasFinished) {
            hasFinished = true
            onSplashFinished()
        }
    }

    // Safety timeout: transition after 3.25 seconds (Alltryon-Atelier-3s-120fps.mp4 is 3.00s)
    LaunchedEffect(Unit) {
        delay(3250L)
        finishSplash()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF28050E)),
        contentAlignment = Alignment.Center
    ) {
        // Instant 0ms visual anchor matching exact first frame of 3s 120fps splash video
        Image(
            painter = painterResource(id = R.drawable.splash_frame_first),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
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
                                    setVolume(0f, 0f) // Completely silent
                                    val videoUri = Uri.parse(
                                        "android.resource://${ctx.packageName}/${R.raw.splash_video}"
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
                                        mp.setVolume(0f, 0f)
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
                            } catch (_: Exception) {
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
        scaleY = (viewWidth / videoWidth.toFloat()) / (viewHeight / videoHeight.toFloat())
    } else {
        scaleX = (viewHeight / videoHeight.toFloat()) / (viewWidth / videoWidth.toFloat())
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}

private data class OnboardingSlide(
    val imageRes: Int,
    val eyebrow: String,
    val titleLine1: String,
    val titleLine2Italic: String,
    val subtitle: String
)

/**
 * Screen 02: Full-Bleed Editorial Onboarding (First Install Only — right after Splash)
 * - Uses Home screen signature typography (SansSerif Bold + Serif Italic in crisp pure white)
 * - 3 bespoke haute-couture burgundy slides with smooth HorizontalPager swipe
 * - Burgundy Liquid Glass Skip button, page indicators, and Next / Start CTA
 */
@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onFinishOnboarding: () -> Unit
) {
    val strings = LocalTryOnStrings.current
    val scope = rememberCoroutineScope()

    val slides = remember {
        listOf(
            OnboardingSlide(
                imageRes = R.drawable.onboarding_step_1,
                eyebrow = "YOUR DIGITAL FITTING ROOM",
                titleLine1 = "Upload your",
                titleLine2Italic = "photo.",
                subtitle = "Öz şəklinizi yükləyin və ya canlı kamera ilə saniyələr ərzində çəkin."
            ),
            OnboardingSlide(
                imageRes = R.drawable.onboarding_step_2,
                eyebrow = "CAPTURE ANY GARMENT",
                titleLine1 = "Choose any",
                titleLine2Italic = "outfit.",
                subtitle = "Mağazadan, qalereyadan və ya brend kolleksiyalarından istənilən geyimi seçin."
            ),
            OnboardingSlide(
                imageRes = R.drawable.onboarding_step_3,
                eyebrow = "AI ATELIER SYNTHESIS",
                titleLine1 = "Looks better",
                titleLine2Italic = "on you.",
                subtitle = "Süni intellekt geyimi üzünüzü və duruşunuzu dəyişmədən üzərinizdə canlandırır."
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })
    val isLastPage = pagerState.currentPage == slides.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF340310))
    ) {
        // Full-bleed swipeable editorial slides
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val slide = slides[page]
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = slide.imageRes),
                    contentDescription = slide.titleLine1,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Soft top vignette for logo/skip legibility + seamless deep burgundy bottom floor
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to Color(0xFF28050E).copy(alpha = 0.42f),
                                0.16f to Color.Transparent,
                                0.56f to Color.Transparent,
                                0.74f to Color(0xFF3E0414).copy(alpha = 0.88f),
                                1.00f to Color(0xFF2B030E).copy(alpha = 0.98f)
                            )
                        )
                )
            }
        }

        // Top Overlay: Div-free White Official Logo + Burgundy Liquid Glass Skip Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.alltryon_logo_white),
                contentDescription = "alltryon",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(32.dp)
            )

            LiquidGlassSurface(
                modifier = Modifier.clickable { onFinishOnboarding() },
                shape = CircleShape,
                cornerRadiusForMeniscus = 18.dp,
                elevation = 6.dp
            ) {
                Text(
                    text = strings.skip,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom Editorial Typography & Burgundy Liquid Glass Controls
        val activeSlide = slides[pagerState.currentPage]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Eyebrow (exact Home screen style)
            Text(
                text = activeSlide.eyebrow,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.8.sp,
                fontFamily = FontFamily.SansSerif,
                color = Color.White.copy(alpha = 0.86f)
            )

            // Dual-font Editorial Headline (exact Home screen "Looks better / on you." typography)
            Column(verticalArrangement = Arrangement.spacedBy((-6).dp)) {
                Text(
                    text = activeSlide.titleLine1,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.0).sp,
                    lineHeight = 40.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White
                )
                Text(
                    text = activeSlide.titleLine2Italic,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 42.sp,
                    fontFamily = FontFamily.Serif,
                    color = Color.White
                )
            }

            // Subtitle
            Text(
                text = activeSlide.subtitle,
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                fontFamily = FontFamily.SansSerif,
                color = Color.White.copy(alpha = 0.84f)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Page Indicator Pills + Liquid Glass Next / Start Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Animated Liquid Glass Progress Pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(slides.size) { idx ->
                        val selected = idx == pagerState.currentPage
                        val pillWidth by animateDpAsState(
                            targetValue = if (selected) 28.dp else 8.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                            label = "indicatorWidth"
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (selected) Color(0xFFFFD5E2) else Color.White.copy(alpha = 0.34f),
                            label = "indicatorColor"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(pillWidth)
                                .clip(CircleShape)
                                .background(pillColor)
                                .border(
                                    width = if (selected) 0.8.dp else 0.dp,
                                    color = if (selected) Color.White.copy(alpha = 0.85f) else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                        )
                    }
                }

                // Liquid Glass Next / Start CTA Capsule
                LiquidGlassSurface(
                    modifier = Modifier.clickable {
                        if (isLastPage) {
                            onFinishOnboarding()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 28.dp,
                    elevation = 10.dp,
                    darkTinted = isLastPage
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isLastPage) "Başla" else strings.nextStep,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.White
                        )
                        Icon(
                            imageVector = if (isLastPage) Icons.Outlined.AutoAwesome else Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFFFD5E2),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
