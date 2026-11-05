package com.tryon.app.ui.adaptive

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Responsive screen width buckets covering all phone inches:
 * - COMPACT: Small phones (e.g., 4.7"–5.4" mini phones, < 360dp width)
 * - STANDARD: Standard phones (e.g., 5.8"–6.3" phones, 360dp–411dp width)
 * - EXPANDED_PHONE: Large/Ultra phones (e.g., 6.5"–6.9" Pro Max / Ultra, 412dp–599dp width)
 * - TABLET_OR_FOLDABLE: Unfolded foldables & tablets (>= 600dp width)
 */
enum class ScreenWidthBucket {
    COMPACT,
    STANDARD,
    EXPANDED_PHONE,
    TABLET_OR_FOLDABLE
}

enum class ScreenHeightBucket {
    SHORT,      // < 640dp height (compact / landscape / split-screen)
    NORMAL,     // 640dp..820dp height
    TALL        // > 820dp height (20:9 / 21:9 tall flagships)
}

@Immutable
data class AdaptiveLayoutInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val widthBucket: ScreenWidthBucket,
    val heightBucket: ScreenHeightBucket,
    val horizontalPadding: Dp,
    val verticalSpacing: Dp,
    val cardPadding: Dp,
    val gridMinCellWidth: Dp,
    val studioCanvasMaxHeightRatio: Float,
    val typographyScale: Float,
    val isCompactScreen: Boolean,
    val isLargeTabletOrFoldable: Boolean
)

val LocalAdaptiveLayout = staticCompositionLocalOf {
    AdaptiveLayoutInfo(
        widthDp = 390.dp,
        heightDp = 800.dp,
        widthBucket = ScreenWidthBucket.STANDARD,
        heightBucket = ScreenHeightBucket.NORMAL,
        horizontalPadding = 16.dp,
        verticalSpacing = 12.dp,
        cardPadding = 14.dp,
        gridMinCellWidth = 156.dp,
        studioCanvasMaxHeightRatio = 0.56f,
        typographyScale = 1.0f,
        isCompactScreen = false,
        isLargeTabletOrFoldable = false
    )
}

@Composable
fun BoxWithConstraintsScope.rememberAdaptiveLayoutInfo(): AdaptiveLayoutInfo {
    val configuration = LocalConfiguration.current
    val w = maxWidth
    val h = maxHeight
    val fontScale = configuration.fontScale

    return remember(w, h, fontScale) {
        val widthBucket = when {
            w < 360.dp -> ScreenWidthBucket.COMPACT
            w < 412.dp -> ScreenWidthBucket.STANDARD
            w < 600.dp -> ScreenWidthBucket.EXPANDED_PHONE
            else -> ScreenWidthBucket.TABLET_OR_FOLDABLE
        }

        val heightBucket = when {
            h < 640.dp -> ScreenHeightBucket.SHORT
            h <= 820.dp -> ScreenHeightBucket.NORMAL
            else -> ScreenHeightBucket.TALL
        }

        val isCompact = widthBucket == ScreenWidthBucket.COMPACT || heightBucket == ScreenHeightBucket.SHORT
        val isTabletOrFoldable = widthBucket == ScreenWidthBucket.TABLET_OR_FOLDABLE

        val horizontalPadding = when (widthBucket) {
            ScreenWidthBucket.COMPACT -> 12.dp
            ScreenWidthBucket.STANDARD -> 16.dp
            ScreenWidthBucket.EXPANDED_PHONE -> 20.dp
            ScreenWidthBucket.TABLET_OR_FOLDABLE -> 28.dp
        }

        val verticalSpacing = when {
            isCompact -> 8.dp
            isTabletOrFoldable -> 16.dp
            else -> 12.dp
        }

        val cardPadding = when (widthBucket) {
            ScreenWidthBucket.COMPACT -> 10.dp
            ScreenWidthBucket.STANDARD -> 14.dp
            ScreenWidthBucket.EXPANDED_PHONE -> 16.dp
            ScreenWidthBucket.TABLET_OR_FOLDABLE -> 20.dp
        }

        val gridMinCellWidth = when (widthBucket) {
            ScreenWidthBucket.COMPACT -> 136.dp
            ScreenWidthBucket.STANDARD -> 156.dp
            ScreenWidthBucket.EXPANDED_PHONE -> 172.dp
            ScreenWidthBucket.TABLET_OR_FOLDABLE -> 210.dp
        }

        val studioCanvasMaxHeightRatio = when (heightBucket) {
            ScreenHeightBucket.SHORT -> 0.45f
            ScreenHeightBucket.NORMAL -> 0.54f
            ScreenHeightBucket.TALL -> 0.60f
        }

        // Prevent oversized system font scales from breaking cards or colliding buttons
        val typographyScale = when {
            widthBucket == ScreenWidthBucket.COMPACT && fontScale > 1.15f -> 0.88f
            widthBucket == ScreenWidthBucket.COMPACT -> 0.92f
            fontScale > 1.30f -> 0.94f
            else -> 1.0f
        }

        AdaptiveLayoutInfo(
            widthDp = w,
            heightDp = h,
            widthBucket = widthBucket,
            heightBucket = heightBucket,
            horizontalPadding = horizontalPadding,
            verticalSpacing = verticalSpacing,
            cardPadding = cardPadding,
            gridMinCellWidth = gridMinCellWidth,
            studioCanvasMaxHeightRatio = studioCanvasMaxHeightRatio,
            typographyScale = typographyScale,
            isCompactScreen = isCompact,
            isLargeTabletOrFoldable = isTabletOrFoldable
        )
    }
}
