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
    val colors = LocalTryOnColors.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primaryCtaBg,
            contentColor = Color.White,
            disabledContainerColor = colors.hairlineBorder,
            disabledContentColor = colors.secondaryText
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.accent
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

@Composable
fun AtelierSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val colors = LocalTryOnColors.current
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.5.dp, colors.hairlineBorder.copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.elevatedSurface,
            contentColor = colors.primaryText
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = colors.primaryText
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AtelierHairlineCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colors = LocalTryOnColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(0.5.dp, colors.hairlineBorder.copy(alpha = 0.55f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = colors.elevatedSurface,
        shape = shape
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
    val colors = LocalTryOnColors.current
    val codes = listOf("AZ", "EN", "TR", "RU")
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.secondaryCanvas)
            .border(1.dp, colors.hairlineBorder, CircleShape)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        codes.forEach { code ->
            val isSelected = selectedCode.equals(code, ignoreCase = true)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) colors.primaryCtaBg else Color.Transparent)
                    .clickable { onSelectCode(code) }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) colors.primaryCtaText else colors.secondaryText
                )
            }
        }
    }
}
