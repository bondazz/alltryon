package com.tryon.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.viewmodel.MainTab
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private data class WaterNavItem(
    val tab: MainTab,
    val label: String,
    val icon: ImageVector
)

/**
 * Nimbus "Waterline" Liquid Glass Bottom Navbar — Native 120 FPS Compose Edition:
 * - Two-body spring water droplet (leading + trailing bodies) that stretches elastically on tab jumps
 * - Concentric water ripple wave on tap & release
 * - Press-Hold-Magnify-Slide-Release: holding any tab lifts & magnifies the Liquid Glass pill
 *   closer to the screen; dragging slides the glowing glass droplet smoothly across all tabs with
 *   tactile haptics, and releasing opens the tab you stopped on.
 */
@Composable
fun LiquidWaterBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val strings = LocalTryOnStrings.current

    val items = remember(strings) {
        listOf(
            WaterNavItem(MainTab.HOME, strings.navHome, Icons.Outlined.Home),
            WaterNavItem(MainTab.EXPLORE, strings.navExplore, Icons.Outlined.Search),
            WaterNavItem(MainTab.STUDIO, strings.navStudio, Icons.Outlined.Checkroom),
            WaterNavItem(MainTab.CHAT, strings.navChat, Icons.Outlined.ChatBubbleOutline),
            WaterNavItem(MainTab.PROFILE, strings.navProfile, Icons.Outlined.PersonOutline)
        )
    }

    val activeIndex = items.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
    var barWidthPx by remember { mutableFloatStateOf(1f) }

    // Press-hold-drag magnification state
    var isHoldingOrDragging by remember { mutableStateOf(false) }
    var hoveredIndex by remember { mutableIntStateOf(activeIndex) }

    // Keep hoveredIndex synced with external activeTab changes when not dragging
    LaunchedEffect(activeIndex) {
        if (!isHoldingOrDragging) {
            hoveredIndex = activeIndex
        }
    }

    val displayedIndex = if (isHoldingOrDragging) hoveredIndex else activeIndex

    // Two-body liquid droplet physics (fast lead body + lagging tail body => elastic water stretch!)
    val headFraction = remember { Animatable(activeIndex.toFloat()) }
    val tailFraction = remember { Animatable(activeIndex.toFloat()) }

    // Concentric ripple wave on tap / release
    val rippleProgress = remember { Animatable(1f) }
    var rippleCenterFraction by remember { mutableFloatStateOf((activeIndex + 0.5f) / items.size) }

    // Icon spring pop trigger
    val iconBounce = remember { Animatable(1f) }

    // Animate water droplet whenever displayedIndex changes
    LaunchedEffect(displayedIndex, isHoldingOrDragging) {
        val target = displayedIndex.toFloat()
        if (isHoldingOrDragging) {
            // Instant responsive liquid tracking while finger slides across tabs
            launch {
                headFraction.animateTo(
                    target,
                    spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh)
                )
            }
            launch {
                tailFraction.animateTo(
                    target,
                    spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)
                )
            }
        } else {
            // Dramatic elastic water-stretch jump on tap/release
            launch {
                headFraction.animateTo(
                    target,
                    spring(dampingRatio = 0.68f, stiffness = 420f)
                )
            }
            launch {
                tailFraction.animateTo(
                    target,
                    spring(dampingRatio = 0.62f, stiffness = 170f)
                )
            }
            launch {
                iconBounce.snapTo(0.82f)
                iconBounce.animateTo(
                    1f,
                    spring(dampingRatio = 0.45f, stiffness = 480f)
                )
            }
        }
    }

    // Hold-to-magnify floating zoom (pill scales up & lifts toward the user!)
    val barScale by animateFloatAsState(
        targetValue = if (isHoldingOrDragging) 1.055f else 1.0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f),
        label = "liquid_nav_bar_scale"
    )
    val barLiftPx by animateFloatAsState(
        targetValue = if (isHoldingOrDragging) with(density) { (-7).dp.toPx() } else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f),
        label = "liquid_nav_bar_lift"
    )
    val dropMagnify by animateFloatAsState(
        targetValue = if (isHoldingOrDragging) 1.12f else 1.0f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 360f),
        label = "liquid_drop_magnify"
    )

    fun triggerRippleAt(index: Int) {
        rippleCenterFraction = (index + 0.5f) / items.size
        scope.launch {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                1f,
                tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
        }
    }

    val barShape = CircleShape
    val rimBorderBrush = Brush.linearGradient(
        colors = listOf(
            LiquidGlassPalette.BurgundyRimBright.copy(alpha = if (isHoldingOrDragging) 0.95f else 0.78f),
            LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.56f),
            LiquidGlassPalette.BurgundyRimDeep.copy(alpha = 0.45f),
            LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.72f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .graphicsLayer {
                    scaleX = barScale
                    scaleY = barScale
                    translationY = barLiftPx
                }
                .shadow(
                    elevation = if (isHoldingOrDragging) 20.dp else 10.dp,
                    shape = barShape,
                    ambientColor = Color(0xFF28050E).copy(alpha = 0.34f),
                    spotColor = Color(0xFF28050E).copy(alpha = 0.44f)
                )
                .clip(barShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF7B213A).copy(alpha = if (isHoldingOrDragging) 0.74f else 0.62f),
                            Color(0xFF531022).copy(alpha = if (isHoldingOrDragging) 0.68f else 0.54f),
                            Color(0xFF69182E).copy(alpha = if (isHoldingOrDragging) 0.76f else 0.64f)
                        )
                    )
                )
                .border(width = if (isHoldingOrDragging) 1.3.dp else 1.dp, brush = rimBorderBrush, shape = barShape)
                .onSizeChanged { size ->
                    if (size.width > 0) barWidthPx = size.width.toFloat()
                }
                // Unified Press + Hold-Magnify + Slide-Across-Tabs + Release-to-Open Gesture
                .pointerInput(items) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val width = barWidthPx.coerceAtLeast(1f)
                        val initialIdx = ((down.position.x / width) * items.size)
                            .toInt()
                            .coerceIn(0, items.lastIndex)

                        isHoldingOrDragging = true
                        hoveredIndex = initialIdx
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        triggerRippleAt(initialIdx)

                        var currentIdx = initialIdx
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                // Finger released -> commit & open whichever tab user landed on!
                                break
                            }
                            val x = change.position.x.coerceIn(0f, width)
                            val newIdx = ((x / width) * items.size)
                                .toInt()
                                .coerceIn(0, items.lastIndex)
                            if (newIdx != currentIdx) {
                                currentIdx = newIdx
                                hoveredIndex = newIdx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            change.consume()
                        }

                        isHoldingOrDragging = false
                        triggerRippleAt(currentIdx)
                        onSelectTab(items[currentIdx].tab)
                    }
                }
        ) {
            // Layer 1: GPU-drawn Liquid Water Droplet + Specular Caustics + Ripple Wave
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val slotW = w / items.size
                val insetPad = 5.dp.toPx()

                // Glossy outer pill top meniscus sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to LiquidGlassPalette.BurgundySheen.copy(alpha = 0.30f),
                        0.32f to Color.Transparent
                    ),
                    cornerRadius = CornerRadius(h / 2f, h / 2f)
                )

                // Elastic two-body stretched water droplet bounds
                val minIdx = min(headFraction.value, tailFraction.value)
                val maxIdx = max(headFraction.value, tailFraction.value)
                val stretchDist = abs(headFraction.value - tailFraction.value)
                // Thin slightly vertically while stretching like real water surface tension
                val squashY = (1f - 0.14f * min(stretchDist, 1.5f)) * dropMagnify

                val baseDropH = (h - insetPad * 2f) * squashY.coerceAtMost(1.06f)
                val dropTop = (h - baseDropH) / 2f
                val dropLeft = (minIdx * slotW + insetPad).coerceAtLeast(insetPad)
                val dropRight = ((maxIdx + 1f) * slotW - insetPad).coerceAtMost(w - insetPad)
                val dropW = (dropRight - dropLeft).coerceAtLeast(slotW - insetPad * 2f)
                val dropRadius = baseDropH / 2f

                // Soft under-shadow beneath the water droplet
                drawRoundRect(
                    color = Color(0xFF22030B).copy(alpha = if (isHoldingOrDragging) 0.32f else 0.20f),
                    topLeft = Offset(dropLeft, dropTop + 3.dp.toPx()),
                    size = Size(dropW, baseDropH),
                    cornerRadius = CornerRadius(dropRadius, dropRadius)
                )

                // Translucent refractive water droplet body
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFA83455).copy(alpha = if (isHoldingOrDragging) 0.72f else 0.56f),
                            Color(0xFF7D1D38).copy(alpha = if (isHoldingOrDragging) 0.58f else 0.44f),
                            Color(0xFF962A48).copy(alpha = if (isHoldingOrDragging) 0.74f else 0.58f)
                        ),
                        start = Offset(dropLeft, dropTop),
                        end = Offset(dropLeft + dropW, dropTop + baseDropH)
                    ),
                    topLeft = Offset(dropLeft, dropTop),
                    size = Size(dropW, baseDropH),
                    cornerRadius = CornerRadius(dropRadius, dropRadius)
                )

                // Bright curved specular liquid highlight on top of the droplet (water meniscus)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFFFFD8E3).copy(alpha = if (isHoldingOrDragging) 0.62f else 0.46f),
                        0.45f to Color.Transparent,
                        startY = dropTop,
                        endY = dropTop + baseDropH
                    ),
                    topLeft = Offset(dropLeft + 2.dp.toPx(), dropTop + 1.dp.toPx()),
                    size = Size((dropW - 4.dp.toPx()).coerceAtLeast(1f), baseDropH * 0.55f),
                    cornerRadius = CornerRadius(dropRadius, dropRadius)
                )

                // Iridescent rose-burgundy crystal rim around the droplet
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFDCE6).copy(alpha = if (isHoldingOrDragging) 0.92f else 0.72f),
                            LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.45f),
                            Color(0xFFFFDCE6).copy(alpha = 0.60f)
                        ),
                        start = Offset(dropLeft, dropTop),
                        end = Offset(dropLeft + dropW, dropTop + baseDropH)
                    ),
                    topLeft = Offset(dropLeft, dropTop),
                    size = Size(dropW, baseDropH),
                    cornerRadius = CornerRadius(dropRadius, dropRadius),
                    style = Stroke(width = if (isHoldingOrDragging) 1.3.dp.toPx() else 0.95.dp.toPx())
                )

                // Concentric expanding water ripple ring on tap/release
                val rp = rippleProgress.value
                if (rp < 0.99f) {
                    val cx = w * rippleCenterFraction
                    val cy = h / 2f
                    val radius = (12.dp.toPx() + rp * (slotW * 1.15f))
                    val alpha = (1f - rp) * 0.52f
                    drawCircle(
                        color = Color(0xFFFFD9E4).copy(alpha = alpha),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = (2.2f * (1f - rp) + 0.6f).dp.toPx())
                    )
                }
            }

            // Layer 2: Crisp Foreground Tab Icons & Labels
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == displayedIndex
                    val iconScale = if (selected) {
                        if (isHoldingOrDragging) 1.16f else (1.06f * iconBounce.value)
                    } else {
                        1.0f
                    }
                    val activeInk = Color.White
                    val inactiveInk = LiquidGlassPalette.RoseMutedText

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val iconTint = if (selected) activeInk else inactiveInk
                        val iconMod = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                                translationY = if (selected) -1.5f else 0f
                            }

                        when (item.tab) {
                            MainTab.HOME -> LuxuryHomeIcon(tint = iconTint, filled = selected, modifier = iconMod)
                            MainTab.EXPLORE -> LuxuryExploreIcon(tint = iconTint, filled = selected, modifier = iconMod)
                            MainTab.STUDIO -> LuxuryHangerIcon(tint = iconTint, filled = selected, modifier = iconMod)
                            MainTab.CHAT -> LuxuryAiChatIcon(tint = iconTint, filled = selected, modifier = iconMod)
                            MainTab.PROFILE, MainTab.WARDROBE -> LuxuryProfileIcon(tint = iconTint, filled = selected, modifier = iconMod)
                        }

                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) activeInk else inactiveInk,
                            fontFamily = FontFamily.SansSerif,
                            maxLines = 1
                        )

                        // Luminous rose-pearl active dot
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Color(0xFFFFDCE6) else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}
