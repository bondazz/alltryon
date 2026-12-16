package com.tryon.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.GarmentEditorialThumbnail
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState
import java.util.Calendar

/**
 * Screen 05: Explore / Geyim Seçimi
 * - Sol tərəfdə ayın tarixi
 * - Həmin tarixdə yaradılan / əlavə edilən geyimlər 2 sütun şəklində
 * - Şəkillərin altında yazı yoxdur, yalnız təmiz və professional "Geyimi seç" butonu
 * - Şəkillərin üzərində zərif glassmorphic Sevimli (ürək) və Silmə (zibil qutusu) ikonları
 * - Axtarış və kateqoriya filterləri yığışdırılıb
 */
@Composable
fun GarmentSelectionScreen(
    uiState: TryOnUiState,
    onSelectCategory: (GarmentCategory) -> Unit = {},
    onUpdateSearchQuery: (String) -> Unit = {},
    onToggleFavoritesFilter: () -> Unit = {},
    onToggleGarmentFavorite: (String) -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit,
    onCustomGarmentUploaded: (String) -> Unit,
    onDeleteGarment: (String) -> Unit = {}
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val adaptive = LocalAdaptiveLayout.current

    val customGarmentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onCustomGarmentUploaded(uri.toString())
        }
    }

    // Group garments by formatted date: e.g. "06 Noyabr 2026"
    val groupedByDate = remember(uiState.garments) {
        uiState.garments.groupBy { formatGroupDate(it.createdAtEpochMs) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            horizontal = adaptive.horizontalPadding,
            vertical = adaptive.verticalSpacing
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.exploreTitle,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "Kolleksiyadakı geyimləri seçin və ya öz qarderobunuzdan əlavə edin",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White.copy(alpha = 0.82f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Custom Garment Upload Card
                AtelierHairlineCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        customGarmentPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            cornerRadiusForMeniscus = 14.dp,
                            elevation = 4.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.uploadCustomGarment,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.primaryText
                            )
                            Text(
                                text = "Qalereyadan yeni geyim şəkli əlavə edin",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }
                    }
                }
            }
        }

        // Garments Grouped by Date
        if (uiState.garments.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Heç bir geyim yoxdur.\nYuxarıdakı düymə ilə qalereyadan geyim əlavə edin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
            }
        } else {
            groupedByDate.forEach { (dateLabel, dateGarments) ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Date Label inside sleek Burgundy Liquid Glass pill (100% legible over burgundy & white)
                        LiquidGlassSurface(
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 14.dp,
                            elevation = 4.dp,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        ) {
                            Text(
                                text = dateLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                fontFamily = FontFamily.SansSerif,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        // 2-Column Grid for this date
                        dateGarments.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { garment ->
                                    val isSelected = garment.id == uiState.selectedGarment.id
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Image Box (Burgundy Liquid Glass frame)
                                        LiquidGlassSurface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(0.74f)
                                                .then(
                                                    if (isSelected) Modifier.border(
                                                        width = 2.dp,
                                                        color = LiquidGlassPalette.BurgundyRimBright,
                                                        shape = RoundedCornerShape(22.dp)
                                                    ) else Modifier
                                                )
                                                .clickable { onSelectGarmentForStudio(garment) },
                                            shape = RoundedCornerShape(22.dp),
                                            cornerRadiusForMeniscus = 22.dp,
                                            elevation = 8.dp,
                                            translucentBodyAlpha = 0.85f
                                        ) {
                                            GarmentEditorialThumbnail(
                                                garment = garment,
                                                modifier = Modifier.fillMaxSize()
                                            )

                                            // Liquid Glass Delete Icon (Top-Left)
                                            LiquidGlassSurface(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(8.dp)
                                                    .size(34.dp)
                                                    .clickable { onDeleteGarment(garment.id) },
                                                shape = CircleShape,
                                                cornerRadiusForMeniscus = 17.dp,
                                                elevation = 4.dp,
                                                darkTinted = true
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Delete,
                                                        contentDescription = "Sil",
                                                        tint = Color.White.copy(alpha = 0.95f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }

                                            // Liquid Glass Favorite Icon (Top-Right)
                                            LiquidGlassSurface(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                                    .size(34.dp)
                                                    .clickable { onToggleGarmentFavorite(garment.id) },
                                                shape = CircleShape,
                                                cornerRadiusForMeniscus = 17.dp,
                                                elevation = 4.dp,
                                                darkTinted = true
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = if (garment.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                                        contentDescription = "Sevimli",
                                                        tint = if (garment.isFavorite) Color(0xFFFF6B8B) else Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Sole Button: "Geyimi seç" / "Seçildi" in Burgundy Liquid Glass
                                        LiquidGlassSurface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onSelectGarmentForStudio(garment) },
                                            shape = CircleShape,
                                            cornerRadiusForMeniscus = 18.dp,
                                            elevation = if (isSelected) 6.dp else 4.dp,
                                            darkTinted = isSelected
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = null,
                                                        tint = Color(0xFFFFD5E2),
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.size(5.dp))
                                                }
                                                Text(
                                                    text = if (isSelected) "Seçildi" else "Geyimi seç",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatGroupDate(epochMs: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val monthName = when (cal.get(Calendar.MONTH)) {
        0 -> "Yanvar"; 1 -> "Fevral"; 2 -> "Mart"; 3 -> "Aprel"
        4 -> "May"; 5 -> "İyun"; 6 -> "İyul"; 7 -> "Avqust"
        8 -> "Sentyabr"; 9 -> "Oktyabr"; 10 -> "Noyabr"; else -> "Dekabr"
    }
    val year = cal.get(Calendar.YEAR)
    return String.format("%02d %s %d", day, monthName, year)
}
