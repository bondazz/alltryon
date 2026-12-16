package com.tryon.app.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tryon.app.R
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.UserPhoto
import java.io.File
import com.tryon.app.ui.theme.LocalTryOnColors

@Composable
fun AtelierPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .height(56.dp)
            .shadow(
                elevation = if (enabled) 10.dp else 2.dp,
                shape = shape,
                ambientColor = Color(0xFF28050E).copy(alpha = 0.42f),
                spotColor = Color(0xFF28050E).copy(alpha = 0.50f)
            )
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.verticalGradient(
                        0.00f to Color(0xFF7B1934),
                        0.48f to Color(0xFF4D0A1C),
                        1.00f to Color(0xFF2F0410)
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFF6B3A48).copy(alpha = 0.55f), Color(0xFF4B2631).copy(alpha = 0.55f))
                    )
                }
            )
            .drawWithContent {
                drawContent()
                val r = size.height / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFFFFD5E2).copy(alpha = if (enabled) 0.28f else 0.12f),
                        0.42f to Color.Transparent
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFFFD5E2).copy(alpha = if (enabled) 0.85f else 0.35f),
                        LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.58f),
                        Color(0xFFFFC5D6).copy(alpha = 0.55f)
                    )
                ),
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFFFFD5E2)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AtelierSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .height(48.dp)
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = Color(0xFF3A0715).copy(alpha = 0.22f),
                spotColor = Color(0xFF3A0715).copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF7B1C35).copy(alpha = 0.58f),
                        Color(0xFF4D0D1E).copy(alpha = 0.50f),
                        Color(0xFF64152B).copy(alpha = 0.62f)
                    )
                )
            )
            .drawWithContent {
                drawContent()
                val r = size.height / 2f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to LiquidGlassPalette.BurgundySheen.copy(alpha = 0.28f),
                        0.38f to Color.Transparent
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.80f),
                        LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.55f),
                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.65f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFFFFD5E2)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AtelierHairlineCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0xFF3A0715).copy(alpha = 0.20f),
                spotColor = Color(0xFF3A0715).copy(alpha = 0.26f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFFFAFC).copy(alpha = 0.72f),
                        Color(0xFFF6E3E9).copy(alpha = 0.56f),
                        Color(0xFFFFF7FA).copy(alpha = 0.68f)
                    )
                )
            )
            .drawWithContent {
                drawContent()
                val r = cornerRadius.toPx()
                // Glossy top crystal meniscus highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.52f),
                        0.28f to Color.Transparent
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
                // Inner optical refraction ring
                val inset = 1.4.dp.toPx()
                if (size.width > inset * 2 && size.height > inset * 2) {
                    drawRoundRect(
                        color = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.34f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius((r - inset).coerceAtLeast(0f), (r - inset).coerceAtLeast(0f)),
                        style = Stroke(width = 0.7.dp.toPx())
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.92f),
                        LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.62f),
                        LiquidGlassPalette.BurgundyRimMid.copy(alpha = 0.38f),
                        Color.White.copy(alpha = 0.80f)
                    )
                ),
                shape = shape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        content()
    }
}

/**
 * Real Photo & High-Fashion Virtual Try-On Canvas.
 * Seamlessly presents:
 * 1. AI-Generated Try-On Result (when available from OpenAI gpt-image-2.5-sunburst)
 * 2. User's real camera/gallery portrait via Coil AsyncImage
 * 3. High-resolution editorial model studio photography for samples (slide_before / slide_after)
 */
@Composable
fun AtelierPortraitAndGarmentCanvas(
    userPhoto: UserPhoto,
    garment: GarmentItem?,
    isAfterTryOn: Boolean,
    modifier: Modifier = Modifier,
    resultImageUrl: String? = null
) {
    val hasCustomPhotoUri = !userPhoto.isSamplePortrait &&
        (userPhoto.localPathOrUri.startsWith("http://") ||
         userPhoto.localPathOrUri.startsWith("https://") ||
         userPhoto.localPathOrUri.startsWith("content://") ||
         userPhoto.localPathOrUri.startsWith("file://") ||
         userPhoto.localPathOrUri.startsWith("/") ||
         userPhoto.localPathOrUri.startsWith("android.resource://"))

    Box(modifier = modifier) {
        if (isAfterTryOn && !resultImageUrl.isNullOrBlank()) {
            // Real AI-Generated Try-On Result from OpenAI
            val imageModel: Any = if (resultImageUrl.startsWith("http://") ||
                resultImageUrl.startsWith("https://") ||
                resultImageUrl.startsWith("content://") ||
                resultImageUrl.startsWith("file://") ||
                resultImageUrl.startsWith("android.resource://")
            ) {
                Uri.parse(resultImageUrl)
            } else {
                File(resultImageUrl)
            }
            AsyncImage(
                model = imageModel,
                contentDescription = "AI Try-On Result",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (hasCustomPhotoUri) {
            val userPhotoModel: Any = if (userPhoto.localPathOrUri.startsWith("http://") ||
                userPhoto.localPathOrUri.startsWith("https://") ||
                userPhoto.localPathOrUri.startsWith("content://") ||
                userPhoto.localPathOrUri.startsWith("file://") ||
                userPhoto.localPathOrUri.startsWith("android.resource://")
            ) {
                Uri.parse(userPhoto.localPathOrUri)
            } else {
                File(userPhoto.localPathOrUri)
            }
            AsyncImage(
                model = userPhotoModel,
                contentDescription = userPhoto.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Editorial Photo Canvas for Sample Portrait (High Fashion Model Photography)
            val sampleImageRes = if (isAfterTryOn) R.drawable.slide_after else R.drawable.slide_before
            AsyncImage(
                model = sampleImageRes,
                contentDescription = if (isAfterTryOn) "After Try-On Model" else "Before Model",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Editorial garment flat-lay illustration card preview.
 */
@Composable
fun GarmentEditorialThumbnail(
    garment: GarmentItem,
    modifier: Modifier = Modifier
) {
    val hasCustomUri = garment.isCustomUpload && !garment.customImageUri.isNullOrBlank()
    Box(
        modifier = modifier
            .background(Color(0xFFF2F0EC))
    ) {
        if (hasCustomUri) {
            val customUri = garment.customImageUri.orEmpty()
            val model: Any = if (customUri.startsWith("/") && !customUri.startsWith("file://")) {
                File(customUri)
            } else {
                Uri.parse(customUri)
            }
            AsyncImage(
                model = model,
                contentDescription = garment.brand,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val primary = Color(garment.primaryColorHex)
                val secondary = Color(garment.secondaryColorHex)
                val accent = Color(garment.accentColorHex)

                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.16f),
                            secondary.copy(alpha = 0.28f)
                        )
                    )
                )

                val silhouette = Path().apply {
                    moveTo(w * 0.30f, h * 0.18f)
                    lineTo(w * 0.70f, h * 0.18f)
                    lineTo(w * 0.82f, h * 0.36f)
                    lineTo(w * 0.70f, h * 0.42f)
                    lineTo(w * 0.66f, h * 0.84f)
                    lineTo(w * 0.34f, h * 0.84f)
                    lineTo(w * 0.30f, h * 0.42f)
                    lineTo(w * 0.18f, h * 0.36f)
                    close()
                }

                drawPath(
                    path = silhouette,
                    brush = Brush.linearGradient(
                        colors = listOf(primary, secondary)
                    )
                )
                drawPath(
                    path = silhouette,
                    color = accent.copy(alpha = 0.45f),
                    style = Stroke(width = 2.5f)
                )
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = LocalTryOnColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun LanguagePillSelector(
    selectedCode: String,
    onSelectCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val codes = listOf("AZ", "EN", "TR", "RU")
    LiquidGlassSurface(
        modifier = modifier,
        shape = CircleShape,
        cornerRadiusForMeniscus = 18.dp,
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            codes.forEach { code ->
                val isSelected = selectedCode.equals(code, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isSelected) Color.White.copy(alpha = 0.24f) else Color.Transparent
                        )
                        .border(
                            width = if (isSelected) 0.8.dp else 0.dp,
                            color = if (isSelected) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.8f) else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onSelectCode(code) }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) Color.White else LiquidGlassPalette.RoseMutedText
                    )
                }
            }
        }
    }
}
