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
            .background(colors.primaryCanvas),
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    color = colors.primaryText,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = strings.wardrobeSubtitle,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = colors.secondaryText
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.secondaryCanvas)
                        .border(0.5.dp, colors.hairlineBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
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
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) colors.elevatedSurface else Color.Transparent)
                                .clickable { selectedSection = idx }
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) colors.primaryText else colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
                                    IconButton(
                                        onClick = { onDeleteSavedResult(result.id) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(colors.elevatedSurface.copy(alpha = 0.88f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.deleteItemAction,
                                            tint = colors.danger,
                                            modifier = Modifier.size(16.dp)
                                        )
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
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(colors.secondaryCanvas)
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = strings.reopenInStudioAction,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.primaryText
                                        )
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
                                    IconButton(
                                        onClick = { onToggleGarmentFavorite(garment.id) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(colors.elevatedSurface.copy(alpha = 0.88f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Favorite,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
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
