package com.tryon.app.ui.components

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tryon.app.ui.theme.LocalTryOnColors
import kotlin.random.Random

/**
 * Photorealistic Frosted & Glossy Liquid Glass Design System (iOS 26/27 inspired):
 * - Muted pastel ambient lighting (pearlescent mist, glacier blue, silk lavender, soft sage)
 * - True multi-layer transparency with glossy specular highlights & double optical rim
 * - High-contrast legible ink, ultra-soft diffused shadows, zero harsh neon colors
 */

object LiquidGlassPalette {
    // iPhone 18 Pro Launch Burgundy Palette
    val BurgundyDeep = Color(0xFF28050E)
    val BurgundyPrimary = Color(0xFF4D0D1E)
    val BurgundyGarnet = Color(0xFF6F1B31)
    val BurgundyRoseMist = Color(0xFF8C2F47)
    val BurgundyRimBright = Color(0xFFE495AA)
    val BurgundyRimMid = Color(0xFFB34462)
    val BurgundyRimDeep = Color(0xFF6B182E)
    val BurgundySheen = Color(0xFFD66A86)
    val RosePearlText = Color(0xFFFCEFF3)
    val RoseMutedText = Color(0xFFD9B2BD)

    // Legacy accents kept for compatibility
    val SoftSageAccent = Color(0xFFB7CCA2)
    val SoftSageLight = Color(0xFFD5E3C6)
    val SoftSageDeep = Color(0xFF7B9468)
    val ObsidianInk = Color(0xFF161C1E)
    val MutedSlateInk = Color(0xFF5A656B)
}

@Composable
fun isDarkGlassTheme(): Boolean {
    val colors = LocalTryOnColors.current
    return colors.primaryCanvas.luminance() < 0.5f
}

private object LiquidGlassGrainCache {
    val grainBrush: ShaderBrush by lazy {
        val sizePx = 120
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(sizePx * sizePx)
        val rng = Random(658757)
        for (i in pixels.indices) {
            val v = rng.nextInt(256)
            pixels[i] = (15 shl 24) or (v shl 16) or (v shl 8) or v
        }
        bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    }
}

/**
 * iPhone 18 Pro Launch Burgundy Gradient Backdrop with Fine Monochrome Film Grain:
 * - Starts from TOP-RIGHT corner (#4A0A1B -> #6E162E -> #9E3651 -> #FFFFFF toward bottom)
 * - Uses process-level cached 120x120 grain tile (0ms allocation on tab switches)
 */
@Composable
fun LiquidGlassAmbientBackdrop(
    modifier: Modifier = Modifier
) {
    val grainBrush = LiquidGlassGrainCache.grainBrush

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
    ) {
        val w = size.width
        val h = size.height

        // Crisp white base at bottom
        drawRect(color = Color.White)

        // Extended iPhone 18 Pro Burgundy -> Pure White gradient flowing from TOP-RIGHT downward
        val burgundyToWhiteGradient = Brush.linearGradient(
            0.00f to Color(0xFF4A0A1B),
            0.26f to Color(0xFF6E162E),
            0.50f to Color(0xFF9E3651),
            0.74f to Color(0xFFE5BEC8),
            0.90f to Color(0xFFFAF1F4),
            1.00f to Color(0xFFFFFFFF),
            start = Offset(w * 0.90f, 0f),
            end = Offset(w * 0.25f, h * 0.96f)
        )
        drawRect(brush = burgundyToWhiteGradient)

        // Subtle top-right deeper Burgundy richness accent
        val topRightGlowCenter = Offset(w * 0.95f, h * 0.04f)
        drawCircle(
            brush = Brush.radialGradient(
                0.00f to Color(0xFF3A0614).copy(alpha = 0.55f),
                0.52f to Color(0xFF5D1126).copy(alpha = 0.22f),
                1.00f to Color.Transparent,
                center = topRightGlowCenter,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = topRightGlowCenter
        )

        // Subtle fine film grain pass (opacity 0.06)
        drawRect(brush = grainBrush)
    }
}

/**
 * Photorealistic Burgundy Liquid Glass Surface (iPhone 18 Pro Edition):
 * - Translucent burgundy-tinted refractive crystal fill
 * - Glossy rose-burgundy top specular meniscus sheen
 * - Luminous Burgundy optical rim border & inner refraction ring (no stark white rims)
 * - Ultra-soft diffused burgundy shadow
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    cornerRadiusForMeniscus: Dp = 26.dp,
    elevation: Dp = 8.dp,
    darkTinted: Boolean = false,
    translucentBodyAlpha: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val fillBrush = if (darkTinted) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF420A19).copy(alpha = (0.86f * translucentBodyAlpha).coerceIn(0f, 1f)),
                Color(0xFF2A050F).copy(alpha = (0.92f * translucentBodyAlpha).coerceIn(0f, 1f)),
                Color(0xFF1F030B).copy(alpha = (0.94f * translucentBodyAlpha).coerceIn(0f, 1f))
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF6B192E).copy(alpha = (0.58f * translucentBodyAlpha).coerceIn(0f, 1f)),
                Color(0xFF490D1D).copy(alpha = (0.48f * translucentBodyAlpha).coerceIn(0f, 1f)),
                Color(0xFF5D1528).copy(alpha = (0.60f * translucentBodyAlpha).coerceIn(0f, 1f))
            )
        )
    }

    // Luminous Burgundy optical rim border (replacing white borders with iPhone 18 Pro Burgundy crystal)
    val rimBorderBrush = Brush.linearGradient(
        colors = listOf(
            LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.78f),
            LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.56f),
            LiquidGlassPalette.BurgundyRimDeep.copy(alpha = 0.45f),
            LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.62f)
        )
    )

    val glossyTopHighlight = LiquidGlassPalette.BurgundySheen.copy(alpha = 0.28f)
    val innerRimColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.26f)

    // Ultra-soft diffused burgundy shadow
    val shadowAmbient = Color(0xFF1A0208).copy(alpha = 0.36f)
    val shadowSpot = Color(0xFF1A0208).copy(alpha = 0.44f)

    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = shadowAmbient,
                        spotColor = shadowSpot
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(fillBrush)
            .drawWithContent {
                drawContent()
                val radiusPx = cornerRadiusForMeniscus.toPx()
                // Glossy burgundy top meniscus highlight (optical crystal sheen)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to glossyTopHighlight,
                        0.28f to Color.Transparent
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
                // Fine inner burgundy specular refraction ring
                val inset = 1.5.dp.toPx()
                if (size.width > inset * 2 && size.height > inset * 2) {
                    drawRoundRect(
                        color = innerRimColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(
                            (radiusPx - inset).coerceAtLeast(0f),
                            (radiusPx - inset).coerceAtLeast(0f)
                        ),
                        style = Stroke(width = 0.65.dp.toPx())
                    )
                }
            }
            .border(width = 1.dp, brush = rimBorderBrush, shape = shape),
        content = content
    )
}
