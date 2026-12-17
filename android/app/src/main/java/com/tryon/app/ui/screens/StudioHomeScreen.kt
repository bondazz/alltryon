package com.tryon.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.R
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.AvatarPresets
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.TryOnResultItem
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierImageViewerDialog
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.components.LiquidGlassTryOnBar
import com.tryon.app.ui.components.LuxuryBellIcon
import com.tryon.app.ui.components.isDarkGlassTheme
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState

/**
 * Screen 03: Home Screen — Realistic Frosted & Glossy Liquid Glass Edition
 * Minimal composition, muted pastel ambient lighting, crisp high-contrast ink,
 * layered optical glass transparency, soft diffused shadows, zero harsh neon.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudioHomeScreen(
    uiState: TryOnUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onStartTryOnStudio: () -> Unit,
    onOpenPhotoSetup: () -> Unit,
    onOpenProfile: () -> Unit = {},
    onSelectAvatarPreset: (Int) -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenExplore: () -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onReopenSavedResult: (TryOnResultItem) -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    val screenHeightDp = configuration.screenHeightDp
    val screenWidthDp = configuration.screenWidthDp
    val horizontalPad = if (screenWidthDp < 360) 14.dp else 18.dp
    // Full-scale editorial magazine hero stage — keeps influencer large & commanding on all screen inches
    val heroStageHeight = (screenHeightDp * 0.58f).dp.coerceIn(430.dp, 570.dp)

    val primaryInk = LiquidGlassPalette.RosePearlText

    // Before / After split curtain starts at FAR RIGHT (0.90f); user drags left to reveal Before
    var splitFraction by remember { mutableFloatStateOf(0.90f) }
    var heroContainerWidthPx by remember { mutableFloatStateOf(1f) }
    var showQuickAvatarMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPad, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (screenHeightDp < 720) 12.dp else 16.dp)
        ) {
            // 1. Minimal Top Bar: alltryon Logo | Grouped Frosted-Glossy Control Capsule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dynamic Brand Logo directly on background (falls back to bundled white logo)
                val dynamicLogoUrl = uiState.appConfig.logoUrl
                if (!dynamicLogoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = dynamicLogoUrl,
                        contentDescription = "alltryon",
                        error = painterResource(id = R.drawable.alltryon_logo_white),
                        placeholder = painterResource(id = R.drawable.alltryon_logo_white),
                        modifier = Modifier
                            .height(36.dp)
                            .width(150.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.alltryon_logo_white),
                        contentDescription = "alltryon",
                        modifier = Modifier
                            .height(36.dp)
                            .width(150.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                // Grouped Frosted & Glossy Liquid Glass Capsule: [Bell | Avatar]
                LiquidGlassSurface(
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 26.dp,
                    elevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { onOpenNotifications() },
                            contentAlignment = Alignment.Center
                        ) {
                            LuxuryBellIcon(
                                tint = primaryInk,
                                modifier = Modifier.size(20.dp)
                            )

                            if (uiState.notifications.any { !it.isRead }) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 6.dp, end = 6.dp)
                                        .size(6.5.dp)
                                        .clip(CircleShape)
                                        .background(LiquidGlassPalette.BurgundyRimBright)
                                        .border(
                                            1.dp,
                                            LiquidGlassPalette.BurgundyDeep,
                                            CircleShape
                                        )
                                )
                            }
                        }

                        // Delicate optical hairline divider
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(16.dp)
                                .background(LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.30f))
                        )

                        // User Avatar: single-tap unfurls slow-motion Liquid Glass 12-Avatar Picker!
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.1.dp,
                                    color = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.85f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showQuickAvatarMenu = !showQuickAvatarMenu
                                }
                        ) {
                            Image(
                                painter = painterResource(
                                    id = AvatarPresets.getDrawableForIndex(uiState.userAccount.avatarPresetIndex)
                                ),
                                contentDescription = "Profile",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            // 2. Unified Hero Stage + Overlapping Liquid Glass "Try on | Start ↗" Bar:
            //    The influencer's sneaker & stool feet tuck naturally BEHIND the Liquid Glass Try On bar!
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroStageHeight + 36.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroStageHeight)
                        .widthIn(max = 480.dp)
                        .zIndex(1f)
                ) {
                    // Layer 1 (Back): 120 FPS borderless ticker subtly flowing behind the model
                    BlurredInfiniteTicker(
                        text = "Discover your next favorite look",
                        inkColor = Color.White.copy(alpha = 0.56f),
                        accentColor = Color(0xFFD9C096),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(top = if (screenWidthDp < 360) 172.dp else 190.dp)
                    )

                    // Layer 2 (Right Full-Height & Full-Scale): Interactive Draggable Before / After Split-Curtain Influencer
                    // Handle starts at FAR RIGHT (0.90f); dragging left smoothly wipes After -> Before!
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .fillMaxWidth()
                            .fillMaxHeight(0.98f)
                            .offset(x = 20.dp, y = 18.dp)
                            .onSizeChanged { size ->
                                if (size.width > 0) {
                                    heroContainerWidthPx = size.width.toFloat()
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    val width = heroContainerWidthPx.coerceAtLeast(1f)
                                    splitFraction = (splitFraction + dragAmount / width).coerceIn(0.10f, 0.92f)
                                }
                            },
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        // Left Side [0 .. splitFraction]: AFTER (cream tailored blazer & trousers)
                        Image(
                            painter = painterResource(id = R.drawable.home_hero_after),
                            contentDescription = "After Try-On Look",
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    clipRect(right = size.width * splitFraction) {
                                        this@drawWithContent.drawContent()
                                    }
                                },
                            alignment = Alignment.BottomEnd,
                            contentScale = ContentScale.Fit
                        )

                        // Right Side [splitFraction .. 1]: BEFORE (casual black tee & denim shorts)
                        Image(
                            painter = painterResource(id = R.drawable.home_hero_before),
                            contentDescription = "Before Look",
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    clipRect(left = size.width * splitFraction) {
                                        this@drawWithContent.drawContent()
                                    }
                                },
                            alignment = Alignment.BottomEnd,
                            contentScale = ContentScale.Fit
                        )

                        // Vertical Luminous Glass Split Line + Draggable Frosted Handle (< >)
                        val handleSizePx = with(density) { 38.dp.toPx() }
                        val lineWidthPx = with(density) { 1.5.dp.toPx() }
                        val splitX = heroContainerWidthPx * splitFraction

                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset { IntOffset((splitX - lineWidthPx / 2f).toInt(), 0) }
                                .width(1.5.dp)
                                .fillMaxHeight(0.80f)
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.16f to LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.88f),
                                        0.84f to LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.88f),
                                        1.0f to Color.Transparent
                                    )
                                )
                        )

                        LiquidGlassSurface(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset {
                                    IntOffset(
                                        x = (splitX - handleSizePx / 2f).toInt(),
                                        y = with(density) { 24.dp.roundToPx() }
                                    )
                                }
                                .size(38.dp),
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 19.dp,
                            elevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChevronLeft,
                                    contentDescription = "Slide Left",
                                    tint = primaryInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ChevronRight,
                                    contentDescription = "Slide Right",
                                    tint = primaryInk,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .offset(x = (-3).dp)
                                )
                            }
                        }
                    }

                    // Layer 3 (Top-Left): Pure Crisp White Editorial Headline
                    val whiteHeadlineShadow = remember {
                        Shadow(
                            color = Color(0xFF28050E).copy(alpha = 0.28f),
                            offset = Offset(0f, 2f),
                            blurRadius = 8f
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = if (screenHeightDp < 720) 20.dp else 28.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "YOUR DIGITAL FITTING ROOM",
                            style = TextStyle(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.6.sp,
                                color = Color.White.copy(alpha = 0.92f),
                                fontFamily = FontFamily.SansSerif,
                                shadow = whiteHeadlineShadow
                            )
                        )

                        Text(
                            text = "Looks better",
                            style = TextStyle(
                                fontSize = if (screenWidthDp < 360) 40.sp else 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-1.6).sp,
                                lineHeight = if (screenWidthDp < 360) 42.sp else 48.sp,
                                color = Color.White,
                                fontFamily = FontFamily.SansSerif,
                                shadow = whiteHeadlineShadow
                            ),
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.offset(y = (-7).dp)
                        ) {
                            Text(
                                text = "on you.",
                                style = TextStyle(
                                    fontSize = if (screenWidthDp < 360) 46.sp else 56.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = (-0.6).sp,
                                    lineHeight = if (screenWidthDp < 360) 48.sp else 54.sp,
                                    color = Color.White,
                                    fontFamily = FontFamily.Serif,
                                    shadow = whiteHeadlineShadow
                                )
                            )
                            Text(
                                text = "*",
                                style = TextStyle(
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    shadow = whiteHeadlineShadow
                                )
                            )
                        }
                    }
                }

                // 5. Sculpted Metaball Liquid Glass "Try on | Start ↗" Bar overlapping the lower shoe edge!
                LiquidGlassTryOnBar(
                    onStartClick = onStartTryOnStudio,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .zIndex(2f)
                )
            }

            // 6. Centered "Partners" Header
            Text(
                text = "Partners",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = LiquidGlassPalette.BurgundyPrimary,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )

            // 7. 3x2 Responsive Frosted Liquid Glass Partner Brand Grid
            //    Row 1: ZARA | Calvin Klein | FENDI
            //    Row 2: MANGO | M&S | Massimo Dutti
            PartnersLiquidGlassGrid(
                isCompact = screenWidthDp < 360,
                onOpenPartner = { onOpenExplore() }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Slow-Motion Liquid Glass Quick Avatar Picker Dropdown (unfurled by long-pressing Top-Right Avatar)
        if (showQuickAvatarMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showQuickAvatarMenu = false }
            )
        }

        AnimatedVisibility(
            visible = showQuickAvatarMenu,
            enter = expandVertically(
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top
            ) + fadeIn(animationSpec = tween(durationMillis = 480)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top
            ) + fadeOut(animationSpec = tween(durationMillis = 320)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 62.dp, end = horizontalPad)
                .zIndex(10f)
        ) {
            LiquidGlassSurface(
                modifier = Modifier.width(248.dp),
                shape = RoundedCornerShape(24.dp),
                cornerRadiusForMeniscus = 24.dp,
                elevation = 16.dp,
                translucentBodyAlpha = 1.15f
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Profil Şəkli Seçin",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = 0.2.sp
                    )

                    // 4x3 Grid of all 12 Avatar Presets
                    for (row in 0 until 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (col in 0 until 4) {
                                val presetIndex = row * 4 + col + 1
                                val isSelected = uiState.userAccount.avatarPresetIndex == presetIndex
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isSelected) 2.2.dp else 1.dp,
                                            color = if (isSelected) Color.White
                                            else LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.55f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectAvatarPreset(presetIndex)
                                            showQuickAvatarMenu = false
                                        }
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = AvatarPresets.getDrawableForIndex(presetIndex)
                                        ),
                                        contentDescription = "Avatar $presetIndex",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class PartnerBrandLogo(
    val name: String,
    val logoResId: Int,
    val maxHeightDp: Int
)

/**
 * Responsive 3x2 Liquid Glass Partner Logo Grid matching the user's exact layout:
 * - Scales cleanly across every phone screen size via weight(1f) columns
 * - Soft blush-frosted Liquid Glass cards with glossy crystal borders
 */
@Composable
private fun PartnersLiquidGlassGrid(
    isCompact: Boolean,
    onOpenPartner: (String) -> Unit
) {
    val row1 = remember {
        listOf(
            PartnerBrandLogo("ZARA", R.drawable.partner_logo_zara, 28),
            PartnerBrandLogo("Calvin Klein", R.drawable.partner_logo_calvin_klein, 20),
            PartnerBrandLogo("FENDI", R.drawable.partner_logo_fendi, 21)
        )
    }
    val row2 = remember {
        listOf(
            PartnerBrandLogo("MANGO", R.drawable.partner_logo_mango, 18),
            PartnerBrandLogo("M&S", R.drawable.partner_logo_ms, 24),
            PartnerBrandLogo("Massimo Dutti", R.drawable.partner_logo_massimo_dutti, 17)
        )
    }

    val cardHeight = if (isCompact) 58.dp else 66.dp
    val gridGap = if (isCompact) 8.dp else 10.dp

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gridGap)
    ) {
        listOf(row1, row2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gridGap)
            ) {
                rowItems.forEach { partner ->
                    val cardShape = RoundedCornerShape(20.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(cardHeight)
                            .clip(cardShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFFFAF0F3).copy(alpha = 0.86f),
                                        Color(0xFFF3E2E7).copy(alpha = 0.72f),
                                        Color(0xFFFAF0F3).copy(alpha = 0.82f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.92f),
                                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.42f),
                                        Color.White.copy(alpha = 0.72f)
                                    )
                                ),
                                shape = cardShape
                            )
                            .clickable { onOpenPartner(partner.name) }
                            .padding(horizontal = if (isCompact) 10.dp else 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = partner.logoResId),
                            contentDescription = partner.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(partner.maxHeightDp.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }
    }
}

/**
 * Whisper-light 120 FPS continuous marquee ticker with soft horizontal fade edges.
 */
@Composable
private fun BlurredInfiniteTicker(
    text: String,
    inkColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val textStyle = TextStyle(
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontFamily.SansSerif,
        letterSpacing = 1.1.sp
    )

    val annotatedUnit = remember(text, textStyle, accentColor) {
        buildAnnotatedString {
            append(text)
            append("   ")
            withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                append("✦")
            }
            append("   ")
        }
    }

    val cycleWidthPx = remember(annotatedUnit, textStyle) {
        val measured = textMeasurer.measure(
            text = annotatedUnit,
            style = textStyle
        )
        measured.size.width.toFloat().coerceAtLeast(150f)
    }

    val transition = rememberInfiniteTransition(label = "discover_ticker_120fps")
    val scrollOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = -cycleWidthPx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discover_ticker_offset"
    )

    val fadeBrush = remember {
        Brush.horizontalGradient(
            0.0f to Color.Transparent,
            0.12f to Color.Black,
            0.88f to Color.Black,
            1.0f to Color.Transparent
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithContent {
                drawContent()
                drawRect(brush = fadeBrush, blendMode = BlendMode.DstIn)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .graphicsLayer {
                    translationX = scrollOffset
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(14) {
                Text(
                    text = annotatedUnit,
                    style = textStyle,
                    color = inkColor,
                    maxLines = 1
                )
            }
        }
    }
}
