package com.tryon.app.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.TryOnResultItem
import com.tryon.app.domain.model.UserPhoto
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierPortraitAndGarmentCanvas
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.GarmentEditorialThumbnail
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState

/**
 * Screen 09: Wardrobe & Saved History Screen
 * Displays saved try-on results, favorite garments, and saved portraits in an adaptive grid
 * that scales seamlessly across all phone sizes and foldables.
 */
@Composable
fun WardrobeScreen(
    uiState: TryOnUiState,
    onReopenResultInStudio: (TryOnResultItem) -> Unit,
    onDeleteSavedResult: (String) -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit,
    onToggleGarmentFavorite: (String) -> Unit,
    onSelectPortraitForStudio: (UserPhoto) -> Unit,
    onExploreGarments: () -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val adaptive = LocalAdaptiveLayout.current

    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0: Saved Try-Ons, 1: Favorites, 2: Portraits

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = adaptive.gridMinCellWidth),
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(
            horizontal = adaptive.horizontalPadding,
            vertical = adaptive.verticalSpacing
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Segmented Filter Tabs
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.wardrobeTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = strings.wardrobeSubtitle,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.White.copy(alpha = 0.82f)
                )

                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 24.dp,
                    elevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf(
                            "${strings.tabSavedTryOns} (${uiState.savedTryOnResults.size})",
                            "${strings.tabFavoriteGarments} (${uiState.favoriteGarments.size})",
                            "${strings.tabMyPortraits} (${uiState.portraits.size})"
                        )
                        tabs.forEachIndexed { idx, title ->
                            val active = selectedSection == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (active) Color.White.copy(alpha = 0.24f) else Color.Transparent)
                                    .border(
                                        width = if (active) 0.8.dp else 0.dp,
                                        color = if (active) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.85f) else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedSection = idx }
                                    .padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else LiquidGlassPalette.RoseMutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        when (selectedSection) {
            0 -> {
                if (uiState.savedTryOnResults.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyWardrobeCard(
                            title = strings.emptyWardrobeTitle,
                            body = strings.emptyWardrobeBody,
                            ctaText = strings.ctaTrySomethingOn,
                            onAction = onExploreGarments
                        )
                    }
                } else {
                    items(uiState.savedTryOnResults, key = { it.id }) { result ->
                        AtelierHairlineCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onReopenResultInStudio(result) }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (adaptive.isCompactScreen) 176.dp else 208.dp)
                                ) {
                                    AtelierPortraitAndGarmentCanvas(
                                        userPhoto = result.userPhoto,
                                        garment = result.garment,
                                        isAfterTryOn = true,
                                        modifier = Modifier.fillMaxSize(),
                                        resultImageUrl = result.resultImageUrl
                                    )
                                    LiquidGlassSurface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(34.dp)
                                            .clickable { onDeleteSavedResult(result.id) },
                                        shape = CircleShape,
                                        cornerRadiusForMeniscus = 17.dp,
                                        elevation = 4.dp,
                                        darkTinted = true
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = strings.deleteItemAction,
                                                tint = Color(0xFFFF8A9B),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = result.garment.brand,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = result.garment.localizedTitle(uiState.language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryText,
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    LiquidGlassSurface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = CircleShape,
                                        cornerRadiusForMeniscus = 14.dp,
                                        elevation = 4.dp
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = strings.reopenInStudioAction,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (uiState.favoriteGarments.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyWardrobeCard(
                            title = strings.emptyWardrobeTitle,
                            body = strings.emptyWardrobeBody,
                            ctaText = strings.quickBrowseGarments,
                            onAction = onExploreGarments
                        )
                    }
                } else {
                    items(uiState.favoriteGarments, key = { it.id }) { garment ->
                        AtelierHairlineCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onSelectGarmentForStudio(garment) }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (adaptive.isCompactScreen) 168.dp else 196.dp)
                                ) {
                                    GarmentEditorialThumbnail(
                                        garment = garment,
                                        modifier = Modifier.fillMaxSize()
                                    )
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
                                                imageVector = Icons.Outlined.Favorite,
                                                contentDescription = null,
                                                tint = Color(0xFFFF6B8B),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = garment.brand,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = garment.localizedTitle(uiState.language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryText,
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                items(uiState.portraits, key = { it.id }) { portrait ->
                    AtelierHairlineCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onSelectPortraitForStudio(portrait) }
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (adaptive.isCompactScreen) 170.dp else 200.dp)
                            ) {
                                AtelierPortraitAndGarmentCanvas(
                                    userPhoto = portrait,
                                    garment = null,
                                    isAfterTryOn = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = portrait.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.selectPortraitAction,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyWardrobeCard(
    title: String,
    body: String,
    ctaText: String,
    onAction: () -> Unit
) {
    val colors = LocalTryOnColors.current
    AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Checkroom,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.primaryText,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText,
                textAlign = TextAlign.Center
            )
            AtelierPrimaryButton(
                text = ctaText,
                onClick = onAction,
                leadingIcon = Icons.Outlined.AutoAwesome
            )
        }
    }
}
