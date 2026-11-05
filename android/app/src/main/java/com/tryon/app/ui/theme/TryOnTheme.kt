package com.tryon.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.ThemePreference

/**
 * TRYON New Design Specification Palette:
 * - Primary Canvas: #F7F7F2 (Neutral warm oyster)
 * - Primary Text: #171B1A (Deep charcoal ink)
 * - Studio & Primary CTA: #1F2926 (Dark deep studio forest slate)
 * - Lime Accent: #D7F17A (Vibrant chartreuse lime, 5-8% balance)
 * - Secondary Text: #747B75 (Refined muted sage pewter)
 * - Card Surface: #FFFFFF (Crisp studio white)
 * - Hairline Dividers: #E4E8E1 (Architectural hairline border)
 */
@Immutable
data class TryOnColorPalette(
    val primaryCanvas: Color,
    val secondaryCanvas: Color,
    val elevatedSurface: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val hairlineBorder: Color,
    val primaryCtaBg: Color,
    val primaryCtaText: Color,
    val accent: Color,            // Lime #D7F17A
    val accentSoft: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

val LightTryOnColors = TryOnColorPalette(
    primaryCanvas = Color(0xFFF7F7F2),
    secondaryCanvas = Color(0xFFEEEEEC),
    elevatedSurface = Color(0xFFFFFFFF),
    primaryText = Color(0xFF171B1A),
    secondaryText = Color(0xFF747B75),
    hairlineBorder = Color(0xFFE4E8E1),
    primaryCtaBg = Color(0xFF1F2926),
    primaryCtaText = Color(0xFFFFFFFF),
    accent = Color(0xFFD7F17A),          // Lime Highlight
    accentSoft = Color(0xFFF3FAD8),
    success = Color(0xFF2E6F4E),
    warning = Color(0xFF9E6B27),
    danger = Color(0xFFA63A3A)
)

val DarkTryOnColors = TryOnColorPalette(
    primaryCanvas = Color(0xFF111413),
    secondaryCanvas = Color(0xFF191E1C),
    elevatedSurface = Color(0xFF1E2422),
    primaryText = Color(0xFFF4F6F4),
    secondaryText = Color(0xFF939B95),
    hairlineBorder = Color(0xFF29322E),
    primaryCtaBg = Color(0xFFD7F17A),
    primaryCtaText = Color(0xFF171B1A),
    accent = Color(0xFFD7F17A),
    accentSoft = Color(0xFF222B21),
    success = Color(0xFF58A67E),
    warning = Color(0xFFD49B53),
    danger = Color(0xFFD96B6B)
)

val LocalTryOnColors = staticCompositionLocalOf { LightTryOnColors }

/**
 * Editorial Typography System matching user specifications:
 * - Logo: Manrope ExtraBold (28 pt / 800)
 * - Hero Headline: Manrope ExtraBold (42 pt / 800)
 * - Italic Part: Instrument Serif Italic (49 pt / 400)
 * - Section Headers: Manrope Bold (22 pt / 700)
 * - Primary Button: Manrope SemiBold (20 pt / 600)
 * - Body Text: Manrope Regular (14 pt / 400)
 * - Navigation: Manrope Medium (12 pt / 500)
 * - Small Caps: Manrope Medium (10 pt / 500)
 */
fun buildTryOnTypography(fontScaleMultiplier: Float = 1f): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (42f * fontScaleMultiplier).sp,
            lineHeight = (46f * fontScaleMultiplier).sp,
            letterSpacing = (-1.2f).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Normal,
            fontSize = (49f * fontScaleMultiplier).sp,
            lineHeight = (52f * fontScaleMultiplier).sp,
            letterSpacing = (-0.5f).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = (22f * fontScaleMultiplier).sp,
            lineHeight = (28f * fontScaleMultiplier).sp,
            letterSpacing = (-0.4f).sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * fontScaleMultiplier).sp,
            lineHeight = (26f * fontScaleMultiplier).sp,
            letterSpacing = (-0.2f).sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * fontScaleMultiplier).sp,
            lineHeight = (22f * fontScaleMultiplier).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (15f * fontScaleMultiplier).sp,
            lineHeight = (22f * fontScaleMultiplier).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * fontScaleMultiplier).sp,
            lineHeight = (20f * fontScaleMultiplier).sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * fontScaleMultiplier).sp,
            lineHeight = (18f * fontScaleMultiplier).sp,
            letterSpacing = 0.2.sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * fontScaleMultiplier).sp,
            lineHeight = (16f * fontScaleMultiplier).sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Medium,
            fontSize = (10f * fontScaleMultiplier).sp,
            lineHeight = (14f * fontScaleMultiplier).sp,
            letterSpacing = 1.4.sp
        )
    )
}

@Composable
fun TryOnTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    compactTypographyScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val isDark = when (themePreference) {
        ThemePreference.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colors = if (isDark) DarkTryOnColors else LightTryOnColors
    val typography = buildTryOnTypography(compactTypographyScale)

    androidx.compose.runtime.CompositionLocalProvider(
        LocalTryOnColors provides colors
    ) {
        androidx.compose.material3.MaterialTheme(
            typography = typography,
            content = content
        )
    }
}
