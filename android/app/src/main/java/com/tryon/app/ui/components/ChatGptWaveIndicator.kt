package com.tryon.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tryon.app.localization.LocalTryOnStrings
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.tryon.app.domain.model.TryOnPipelineStage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature ChatGPT-style Dynamic Generative Wave & Particle Indicator.
 * Renders an organic, undulating constellation of pulsing wave dots and neural shockwaves,
 * perfectly capturing OpenAI's high-tech generative synthesis aesthetic.
 */
@Composable
fun ChatGptWaveDotsAnimation(
    modifier: Modifier = Modifier,
    primaryColor: Color = Color(0xFFC6FF00),   // Electric Lime
    secondaryColor: Color = Color(0xFF00E5FF), // Cyber Cyan
    accentWhite: Color = Color.White
) {
    val transition = rememberInfiniteTransition(label = "chatgpt_wave_transition")

    // Continuous 360-degree wave phase for smooth looping sinusoidal movement
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    // Breathing pulse scale for the core orb
    val pulseScale by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Outward radiating shockwave ripples
    val rippleProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple_progress"
    )

    Canvas(
        modifier = modifier
            .size(160.dp)
            .padding(8.dp)
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val center = Offset(centerX, centerY)
        val maxRadius = size.width.coerceAtMost(size.height) / 2f

        // 1. Expanding Concentric Aura Ripples (ChatGPT Neural Waves)
        val rippleCount = 3
        for (i in 0 until rippleCount) {
            val progress = (rippleProgress + i.toFloat() / rippleCount) % 1f
            val rippleRadius = 14f + progress * (maxRadius * 0.92f)
            val rippleAlpha = ((1f - progress) * 0.45f).coerceIn(0f, 1f)
            drawCircle(
                color = primaryColor.copy(alpha = rippleAlpha),
                radius = rippleRadius,
                center = center,
                style = Stroke(width = 1.8f)
            )
        }

        // 2. Central Pulsing Radial Glow Core
        val coreRadius = 22f * pulseScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentWhite.copy(alpha = 0.95f),
                    primaryColor.copy(alpha = 0.80f),
                    primaryColor.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                center = center,
                radius = coreRadius * 1.8f
            ),
            radius = coreRadius * 1.8f,
            center = center
        )

        // 3. Orbiting Neural Satellite Constellation (6 orbiting nodes)
        val orbitNodeCount = 6
        val orbitRadius = 40f
        for (i in 0 until orbitNodeCount) {
            val angle = wavePhase + (i * 2 * PI / orbitNodeCount).toFloat()
            val nodeX = centerX + cos(angle) * orbitRadius
            val nodeY = centerY + sin(angle) * orbitRadius * 0.72f // Elliptical slant
            val nodeAlpha = 0.45f + 0.55f * ((sin(angle) + 1f) / 2f)
            val nodeScale = 3.2f + 2.4f * ((cos(angle) + 1f) / 2f)

            // Connect subtle hairline strands to center
            drawLine(
                color = primaryColor.copy(alpha = nodeAlpha * 0.25f),
                start = center,
                end = Offset(nodeX, nodeY),
                strokeWidth = 1f
            )

            // Draw glowing node
            drawCircle(
                color = if (i % 2 == 0) primaryColor.copy(alpha = nodeAlpha) else secondaryColor.copy(alpha = nodeAlpha),
                radius = nodeScale,
                center = Offset(nodeX, nodeY)
            )
        }

        // 4. Undulating ChatGPT Dynamic Waveform Dots (7 dots underneath)
        val waveDotCount = 7
        val waveWidth = size.width * 0.78f
        val startX = centerX - waveWidth / 2f
        val stepX = waveWidth / (waveDotCount - 1)
        val waveBaseY = centerY + 52f
        val amplitude = 11f

        for (i in 0 until waveDotCount) {
            val dotPhase = wavePhase * 1.4f + (i * 0.62f)
            val currentY = waveBaseY + sin(dotPhase).toFloat() * amplitude
            val currentX = startX + (i * stepX)
            val dotFactor = ((sin(dotPhase) + 1f) / 2f).toFloat()

            val dotRadius = 2.8f + (dotFactor * 3.2f)
            val dotAlpha = 0.35f + (dotFactor * 0.65f)

            // Outer glow ring
            drawCircle(
                color = primaryColor.copy(alpha = dotAlpha * 0.35f),
                radius = dotRadius * 1.9f,
                center = Offset(currentX, currentY)
            )

            // Solid inner dot
            val dotColor = when {
                i == 3 -> accentWhite.copy(alpha = dotAlpha)
                i % 2 == 0 -> primaryColor.copy(alpha = dotAlpha)
                else -> secondaryColor.copy(alpha = dotAlpha)
            }
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = Offset(currentX, currentY)
            )
        }
    }
}

/**
 * High-tech ChatGPT Shimmer Progress Bar with travelling laser beam.
 */
@Composable
fun ChatGptShimmerProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    barHeight: Int = 5,
    accentColor: Color = Color(0xFFC6FF00),
    secondaryColor: Color = Color(0xFF00E5FF)
) {
    val transition = rememberInfiniteTransition(label = "shimmer_bar_transition")
    val shimmerOffset by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(Color.White.copy(alpha = 0.12f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val activeWidth = size.width * progress.coerceIn(0f, 1f)
            if (activeWidth > 0f) {
                // Gradient base fill
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(secondaryColor, accentColor)
                    ),
                    size = Size(activeWidth, size.height)
                )

                // Laser shimmer highlight beam
                val beamStart = (activeWidth * shimmerOffset).coerceAtLeast(0f)
                val beamEnd = (beamStart + 80f).coerceAtMost(activeWidth)
                if (beamEnd > beamStart) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.85f),
                                Color.Transparent
                            ),
                            startX = beamStart,
                            endX = beamEnd
                        ),
                        topLeft = Offset(beamStart, 0f),
                        size = Size(beamEnd - beamStart, size.height)
                    )
                }
            }
        }
    }
}

/**
 * Full-screen Glassmorphic Generative Overlay for the 5-Stage Synthesis Process:
 * 1/5: Portret və Duruş Təhlili
 * 2/5: Geyim Həndəsəsi və Kəsim Uyğunlaşdırması
 * 3/5: İşıqlandırma və Doku Qatlarının Sintezi
 * 4/5: Fiziki Drap və Parça Axıcılığı
 * 5/5: Ultra-HD Render
 */
@Composable
fun ChatGptSynthesisOverlay(
    stage: TryOnPipelineStage,
    stageTitle: String,
    progress: Float,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF007080A),
                        Color(0xFA0B0E11),
                        Color(0xF207080A)
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // 1. ChatGPT Animated Wave Particles & Neural Aura
            ChatGptWaveDotsAnimation(
                modifier = Modifier.size(150.dp)
            )

            // 2. Main Title
            Text(
                text = "Fərdi Görünüşünüz Hazırlanır",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            // 3. Animated 5-Stage Status Pill Badge
            AnimatedContent(
                targetState = Pair(stage.stepIndex, stageTitle),
                transitionSpec = {
                    (slideInVertically { height -> height / 2 } + fadeIn())
                        .togetherWith(slideOutVertically { height -> -height / 2 } + fadeOut())
                },
                label = "stage_label_animation"
            ) { (_, title) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Color(0xFF141916))
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF00E5FF).copy(alpha = 0.5f), Color(0xFFC6FF00).copy(alpha = 0.8f))
                            ),
                            shape = RoundedCornerShape(percent = 50)
                        )
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFC6FF00))
                        )
                        Text(
                            text = "${stage.stepIndex}/5 • $title",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = Color(0xFFC6FF00)
                        )
                    }
                }
            }

            // 4. Glowing Shimmer Progress Bar
            ChatGptShimmerProgressBar(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .padding(vertical = 4.dp),
                barHeight = 5
            )

            // 5. Subtle Clean Hint (localized, no internal model names)
            val strings = LocalTryOnStrings.current
            Text(
                text = strings.studioWaveHint,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                ),
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 6. Cancel Action Button
            AtelierSecondaryButton(
                text = strings.cancelGenerationAction,
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(0.55f)
            )
        }
    }
}

