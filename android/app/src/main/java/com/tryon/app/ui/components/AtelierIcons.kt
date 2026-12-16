package com.tryon.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Bespoke Luxury Editorial Vector Icons (SF Symbols / iOS 26 inspired precision strokes).
 * Replaces generic Material icons with cohesive, thin-stroke boutique iconography.
 */

@Composable
fun LuxuryCameraIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(24.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.078f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Camera body with sculpted top viewfinder plateau
        val body = Path().apply {
            moveTo(w * 0.14f, h * 0.30f)
            lineTo(w * 0.30f, h * 0.30f)
            lineTo(w * 0.37f, h * 0.18f)
            lineTo(w * 0.63f, h * 0.18f)
            lineTo(w * 0.70f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.30f)
            quadraticTo(w * 0.94f, h * 0.30f, w * 0.94f, h * 0.39f)
            lineTo(w * 0.94f, h * 0.76f)
            quadraticTo(w * 0.94f, h * 0.85f, w * 0.86f, h * 0.85f)
            lineTo(w * 0.14f, h * 0.85f)
            quadraticTo(w * 0.06f, h * 0.85f, w * 0.06f, h * 0.76f)
            lineTo(w * 0.06f, h * 0.39f)
            quadraticTo(w * 0.06f, h * 0.30f, w * 0.14f, h * 0.30f)
            close()
        }
        drawPath(path = body, color = tint, style = stroke)

        // Precision circular optical lens
        drawCircle(
            color = tint,
            radius = w * 0.165f,
            center = Offset(w * 0.50f, h * 0.56f),
            style = stroke
        )
        // Subtle lens glint dot
        drawCircle(
            color = tint.copy(alpha = 0.85f),
            radius = w * 0.036f,
            center = Offset(w * 0.77f, h * 0.42f)
        )
    }
}

@Composable
fun LuxuryArrowUpRightIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(16.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.115f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.76f)
            lineTo(w * 0.76f, h * 0.24f)
            moveTo(w * 0.36f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.64f)
        }
        drawPath(path, color = tint, style = stroke)
    }
}

@Composable
fun LuxuryBellIcon(
    tint: Color,
    modifier: Modifier = Modifier.size(20.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val bell = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.50f, h * 0.18f)
            moveTo(w * 0.24f, h * 0.48f)
            cubicTo(w * 0.24f, h * 0.28f, w * 0.35f, h * 0.19f, w * 0.50f, h * 0.19f)
            cubicTo(w * 0.65f, h * 0.19f, w * 0.76f, h * 0.28f, w * 0.76f, h * 0.48f)
            lineTo(w * 0.78f, h * 0.66f)
            quadraticTo(w * 0.80f, h * 0.74f, w * 0.85f, h * 0.76f)
            lineTo(w * 0.15f, h * 0.76f)
            quadraticTo(w * 0.20f, h * 0.74f, w * 0.22f, h * 0.66f)
            close()
        }
        drawPath(bell, color = tint, style = stroke)

        // Delicate clapper arc
        drawArc(
            color = tint,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.74f),
            size = Size(w * 0.20f, h * 0.14f),
            style = stroke
        )
    }
}

@Composable
fun LuxuryHomeIcon(
    tint: Color,
    filled: Boolean = false,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val house = Path().apply {
            moveTo(w * 0.15f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.17f)
            lineTo(w * 0.85f, h * 0.46f)
            moveTo(w * 0.23f, h * 0.42f)
            lineTo(w * 0.23f, h * 0.80f)
            quadraticTo(w * 0.23f, h * 0.86f, w * 0.30f, h * 0.86f)
            lineTo(w * 0.70f, h * 0.86f)
            quadraticTo(w * 0.77f, h * 0.86f, w * 0.77f, h * 0.80f)
            lineTo(w * 0.77f, h * 0.42f)
        }
        drawPath(house, color = tint, style = stroke)

        // Architectural arched doorway
        val door = Path().apply {
            moveTo(w * 0.41f, h * 0.86f)
            lineTo(w * 0.41f, h * 0.63f)
            quadraticTo(w * 0.41f, h * 0.56f, w * 0.50f, h * 0.56f)
            quadraticTo(w * 0.59f, h * 0.56f, w * 0.59f, h * 0.63f)
            lineTo(w * 0.59f, h * 0.86f)
        }
        if (filled) {
            drawPath(door, color = tint.copy(alpha = 0.26f))
        }
        drawPath(door, color = tint, style = stroke)
    }
}

@Composable
fun LuxuryExploreIcon(
    tint: Color,
    filled: Boolean = false,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Precision compass outer ring
        if (filled) {
            drawCircle(color = tint.copy(alpha = 0.16f), radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f))
        }
        drawCircle(
            color = tint,
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = stroke
        )

        // Sculpted diamond compass needle
        val diamond = Path().apply {
            moveTo(w * 0.64f, h * 0.36f)
            lineTo(w * 0.55f, h * 0.55f)
            lineTo(w * 0.36f, h * 0.64f)
            lineTo(w * 0.45f, h * 0.45f)
            close()
        }
        if (filled) {
            drawPath(diamond, color = tint.copy(alpha = 0.35f))
        }
        drawPath(diamond, color = tint, style = stroke)
    }
}

@Composable
fun LuxuryHangerIcon(
    tint: Color,
    filled: Boolean = false,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Couture hanger hook
        val hook = Path().apply {
            moveTo(w * 0.42f, h * 0.28f)
            cubicTo(w * 0.42f, h * 0.16f, w * 0.59f, h * 0.16f, w * 0.59f, h * 0.27f)
            cubicTo(w * 0.59f, h * 0.34f, w * 0.50f, h * 0.36f, w * 0.50f, h * 0.43f)
        }
        drawPath(hook, color = tint, style = stroke)

        // Sculpted tailored shoulder bar
        val frame = Path().apply {
            moveTo(w * 0.50f, h * 0.43f)
            lineTo(w * 0.87f, h * 0.68f)
            quadraticTo(w * 0.91f, h * 0.71f, w * 0.89f, h * 0.76f)
            quadraticTo(w * 0.87f, h * 0.80f, w * 0.82f, h * 0.80f)
            lineTo(w * 0.18f, h * 0.80f)
            quadraticTo(w * 0.13f, h * 0.80f, w * 0.11f, h * 0.76f)
            quadraticTo(w * 0.09f, h * 0.71f, w * 0.13f, h * 0.68f)
            close()
        }
        if (filled) {
            drawPath(frame, color = tint.copy(alpha = 0.18f))
        }
        drawPath(frame, color = tint, style = stroke)
    }
}

@Composable
fun LuxuryAiChatIcon(
    tint: Color,
    filled: Boolean = false,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Sleek editorial speech bubble
        val bubble = Path().apply {
            moveTo(w * 0.26f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.20f)
            quadraticTo(w * 0.88f, h * 0.20f, w * 0.88f, h * 0.35f)
            lineTo(w * 0.88f, h * 0.60f)
            quadraticTo(w * 0.88f, h * 0.75f, w * 0.74f, h * 0.75f)
            lineTo(w * 0.44f, h * 0.75f)
            lineTo(w * 0.24f, h * 0.86f)
            lineTo(w * 0.28f, h * 0.73f)
            quadraticTo(w * 0.12f, h * 0.70f, w * 0.12f, h * 0.58f)
            lineTo(w * 0.12f, h * 0.35f)
            quadraticTo(w * 0.12f, h * 0.20f, w * 0.26f, h * 0.20f)
            close()
        }
        if (filled) {
            drawPath(bubble, color = tint.copy(alpha = 0.16f))
        }
        drawPath(bubble, color = tint, style = stroke)

        // Minimal 4-point AI star inside bubble
        val star = Path().apply {
            moveTo(w * 0.50f, h * 0.34f)
            quadraticTo(w * 0.51f, h * 0.46f, w * 0.63f, h * 0.47f)
            quadraticTo(w * 0.51f, h * 0.48f, w * 0.50f, h * 0.60f)
            quadraticTo(w * 0.49f, h * 0.48f, w * 0.37f, h * 0.47f)
            quadraticTo(w * 0.49f, h * 0.46f, w * 0.50f, h * 0.34f)
            close()
        }
        drawPath(star, color = tint)
    }
}

@Composable
fun LuxuryProfileIcon(
    tint: Color,
    filled: Boolean = false,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.082f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        if (filled) {
            drawCircle(color = tint.copy(alpha = 0.22f), radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.34f))
        }
        drawCircle(
            color = tint,
            radius = w * 0.17f,
            center = Offset(w * 0.50f, h * 0.34f),
            style = stroke
        )

        val shoulders = Path().apply {
            moveTo(w * 0.19f, h * 0.84f)
            cubicTo(w * 0.21f, h * 0.64f, w * 0.34f, h * 0.59f, w * 0.50f, h * 0.59f)
            cubicTo(w * 0.66f, h * 0.59f, w * 0.79f, h * 0.64f, w * 0.81f, h * 0.84f)
        }
        drawPath(shoulders, color = tint, style = stroke)
    }
}

/**
 * Custom Connected Metaball / Ticket-Notch Liquid Glass "Try on | Start ↗" Bar:
 * Matches the user's exact sculpted Liquid Glass reference:
 * - Left circular Liquid Glass orb housing a glossy deep-burgundy glass bubble with custom camera icon
 * - Smooth concave liquid bridge neck with vertical dotted white divider
 * - Right horizontal Liquid Glass pill with crisp "Try on" label & interactive 3D burgundy "Start ↗" button
 * - ONLY the "Start ↗" button is clickable, as requested!
 */
@Composable
fun LiquidGlassTryOnBar(
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startInteraction = remember { MutableInteractionSource() }
    val isStartPressed by startInteraction.collectIsPressedAsState()
    val startScale by animateFloatAsState(
        targetValue = if (isStartPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "start_btn_scale"
    )

    val totalHeight: Dp = 74.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Sculpted Connected Liquid Glass Silhouette (Left Orb + Concave Neck + Right Pill)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h / 2f

            // Geometry proportions matching reference image
            val orbR = h * 0.47f                     // Left circular orb outer radius
            val orbCx = orbR + 2.dp.toPx()           // Left orb center X
            val pillHalfH = h * 0.37f                // Right pill half-height
            val pillTop = cy - pillHalfH
            val pillBottom = cy + pillHalfH
            val neckX = orbCx + orbR + 12.dp.toPx()  // Center X of the concave pinched bridge
            val neckPinchY = pillHalfH * 0.58f       // Narrower waist half-height at the pinch
            val pillLeft = neckX + 12.dp.toPx()
            val pillRight = w - 2.dp.toPx()

            fun buildMetaballPath(inset: Float): Path {
                val r = (orbR - inset).coerceAtLeast(4f)
                val pHalf = (pillHalfH - inset).coerceAtLeast(4f)
                val pTop = cy - pHalf
                val pBot = cy + pHalf
                val pRight = pillRight - inset
                val pinch = (neckPinchY - inset * 0.7f).coerceAtLeast(4f)

                return Path().apply {
                    // Start on top-right edge of the left orb (~ -35 degrees)
                    val joinX = orbCx + r * 0.78f
                    val joinTopY = cy - r * 0.62f
                    val joinBotY = cy + r * 0.62f

                    moveTo(joinX, joinTopY)

                    // Top concave liquid bridge neck dipping inward then rising into the right pill
                    cubicTo(
                        x1 = neckX - 4.dp.toPx(), y1 = cy - pinch,
                        x2 = neckX + 4.dp.toPx(), y2 = cy - pinch,
                        x3 = pillLeft + 6.dp.toPx(), y3 = pTop
                    )

                    // Top straight edge of right pill
                    lineTo(pRight - pHalf, pTop)

                    // Right semicircular cap
                    arcTo(
                        rect = Rect(pRight - pHalf * 2f, pTop, pRight, pBot),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )

                    // Bottom straight edge of right pill
                    lineTo(pillLeft + 6.dp.toPx(), pBot)

                    // Bottom concave liquid bridge neck
                    cubicTo(
                        x1 = neckX + 4.dp.toPx(), y1 = cy + pinch,
                        x2 = neckX - 4.dp.toPx(), y2 = cy + pinch,
                        x3 = joinX, y3 = joinBotY
                    )

                    // Left circular orb outer arc (sweeping around the left ~280 degrees)
                    arcTo(
                        rect = Rect(orbCx - r, cy - r, orbCx + r, cy + r),
                        startAngleDegrees = 38f,
                        sweepAngleDegrees = 284f,
                        forceMoveTo = false
                    )
                    close()
                }
            }

            val outerPath = buildMetaballPath(0f)
            val innerPath = buildMetaballPath(2.2.dp.toPx())

            // 1. Soft diffused under-shadow beneath the whole Liquid Glass silhouette
            drawPath(
                path = outerPath,
                color = Color(0xFF28050E).copy(alpha = 0.24f),
                style = Stroke(width = 6.dp.toPx())
            )

            // 2. Main translucent Burgundy Liquid Glass body
            drawPath(
                path = outerPath,
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFFA64C66).copy(alpha = 0.72f),
                    0.22f to Color(0xFF7E243E).copy(alpha = 0.66f),
                    0.78f to Color(0xFF6B1A31).copy(alpha = 0.70f),
                    1.00f to Color(0xFF8E3A53).copy(alpha = 0.78f)
                )
            )

            // 3. Glossy curved upper specular meniscus sheen
            drawPath(
                path = innerPath,
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFFFFDCE6).copy(alpha = 0.44f),
                    0.34f to Color.Transparent,
                    0.76f to Color.Transparent,
                    1.00f to Color(0xFFFFC5D6).copy(alpha = 0.26f)
                )
            )

            // 4. Crisp luminous rose-white crystal outer rim
            drawPath(
                path = outerPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFE5EE).copy(alpha = 0.92f),
                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.62f),
                        Color(0xFFFFDCE6).copy(alpha = 0.85f)
                    )
                ),
                style = Stroke(width = 1.25.dp.toPx())
            )

            // 5. Inner delicate refraction bevel line
            drawPath(
                path = innerPath,
                color = Color(0xFFFFE5EE).copy(alpha = 0.30f),
                style = Stroke(width = 0.75.dp.toPx())
            )

            // 6. Vertical dotted white divider right through the pinched liquid bridge neck
            drawLine(
                color = Color.White.copy(alpha = 0.88f),
                start = Offset(neckX, cy - neckPinchY + 5.dp.toPx()),
                end = Offset(neckX, cy + neckPinchY - 5.dp.toPx()),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 8f), 0f)
            )

            // 7. Left 3D Glossy Deep-Burgundy Glass Camera Bubble (inside the left orb)
            val bubbleR = orbR * 0.76f
            // Soft bubble shadow
            drawCircle(
                color = Color(0xFF22020A).copy(alpha = 0.34f),
                radius = bubbleR,
                center = Offset(orbCx, cy + 2.dp.toPx())
            )
            // Deep rich 3D glossy burgundy sphere fill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7D1B35),
                        Color(0xFF4B091A),
                        Color(0xFF2F0410)
                    ),
                    center = Offset(orbCx - bubbleR * 0.22f, cy - bubbleR * 0.25f),
                    radius = bubbleR * 1.25f
                ),
                radius = bubbleR,
                center = Offset(orbCx, cy)
            )
            // Top glossy glass dome reflection on the camera bubble
            drawArc(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFDCE6).copy(alpha = 0.62f),
                        Color.Transparent
                    ),
                    startY = cy - bubbleR,
                    endY = cy
                ),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(orbCx - bubbleR + 2.dp.toPx(), cy - bubbleR + 2.dp.toPx()),
                size = Size((bubbleR - 2.dp.toPx()) * 2f, (bubbleR - 2.dp.toPx()) * 2f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
            // Luminous crystal rim around the camera bubble
            drawCircle(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFFFDCE6).copy(alpha = 0.85f),
                        LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.55f),
                        Color(0xFFFFDCE6).copy(alpha = 0.50f)
                    )
                ),
                radius = bubbleR,
                center = Offset(orbCx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Layer 2: Foreground Content (Camera icon in left bubble, "Try on" label, clickable "Start ↗" pill)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Camera Icon centered inside the 3D glass orb (non-clickable — only Start button works)
            Box(
                modifier = Modifier
                    .width(74.dp)
                    .height(74.dp),
                contentAlignment = Alignment.Center
            ) {
                LuxuryCameraIcon(
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.width(24.dp))

            // Crisp "Try on" editorial text
            Text(
                text = "Try on",
                color = Color.White,
                fontSize = 18.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.weight(1f)
            )

            // ONLY CLICKABLE ELEMENT: Glossy Deep-Burgundy 3D Liquid Glass "Start ↗" Button
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .graphicsLayer {
                        scaleX = startScale
                        scaleY = startScale
                    }
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF1F0209).copy(alpha = 0.55f),
                        spotColor = Color(0xFF1F0209).copy(alpha = 0.65f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            0.00f to Color(0xFF6B0F26),
                            0.45f to Color(0xFF470616),
                            1.00f to Color(0xFF2D030D)
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color(0xFFFFCFE0).copy(alpha = 0.85f),
                                LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.55f),
                                Color(0xFFFFB5CA).copy(alpha = 0.45f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = startInteraction,
                        indication = null,
                        onClick = onStartClick
                    )
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Start",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.1.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                    LuxuryArrowUpRightIcon(
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
