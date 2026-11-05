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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.GarmentEditorialThumbnail
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState

/**
 * Screen 05: Garment Selection / Explore Screen
 * Uses LazyVerticalGrid(GridCells.Adaptive(minSize = adaptive.gridMinCellWidth)) so cards
 * automatically scale from 2 columns on compact/standard phones to 3-4 columns on foldables/tablets
 * without ever clipping or overlapping.
 */
@Composable
fun GarmentSelectionScreen(
    uiState: TryOnUiState,
    onSelectCategory: (GarmentCategory) -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleGarmentFavorite: (String) -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit,
    onCustomGarmentUploaded: (String) -> Unit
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
        // Header & Search Section spanning full width
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.exploreTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    color = colors.primaryText,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = strings.exploreSubtitle,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = colors.secondaryText
                )

                // Search Bar + Favorites Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onUpdateSearchQuery,
                        placeholder = {
                            Text(
                                text = strings.searchGarmentsPlaceholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = colors.secondaryText
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onUpdateSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = null,
                                        tint = colors.secondaryText
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.elevatedSurface,
                            unfocusedContainerColor = colors.elevatedSurface,
                            focusedBorderColor = colors.primaryCtaBg,
                            unfocusedBorderColor = colors.hairlineBorder.copy(alpha = 0.6f),
                            focusedTextColor = colors.primaryText,
                            unfocusedTextColor = colors.primaryText
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    // Favorites Filter Chip
                    Box(
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (uiState.showFavoritesOnly) colors.primaryCtaBg else colors.elevatedSurface)
                            .border(1.dp, if (uiState.showFavoritesOnly) colors.accent else colors.hairlineBorder, RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleFavoritesFilter)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.showFavoritesOnly) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (uiState.showFavoritesOnly) colors.accent else colors.primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                            if (!adaptive.isCompactScreen) {
                                Text(
                                    text = strings.filterFavoritesOnly,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.showFavoritesOnly) colors.primaryCtaText else colors.primaryText
                                )
                            }
                        }
                    }
                }

                // Category Chips Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(GarmentCategory.entries, key = { it.id }) { category ->
                        val isSelected = uiState.selectedCategory == category
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) colors.primaryCtaBg else colors.elevatedSurface)
                                .border(1.dp, if (isSelected) colors.accent else colors.hairlineBorder, CircleShape)
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = strings.categoryLabel(category),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) colors.primaryCtaText else colors.primaryText
                            )
                        }
                    }
                }

                // Custom Garment Upload Banner Card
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
                            .padding(adaptive.cardPadding),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                contentDescription = null,
                                tint = colors.accent
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.uploadCustomGarment,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText
                            )
                            Text(
                                text = strings.uploadCustomGarmentSub,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText
                            )
                        }
                    }
                }
            }
        }

        // Adaptive Garment Grid Items
        items(uiState.filteredGarments, key = { it.id }) { garment ->
            val isSelected = garment.id == uiState.selectedGarment.id
            AtelierHairlineCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) colors.primaryCtaBg else colors.hairlineBorder,
                        shape = RoundedCornerShape(14.dp)
                    ),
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

                        // Favorite Icon
                        IconButton(
                            onClick = { onToggleGarmentFavorite(garment.id) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colors.elevatedSurface.copy(alpha = 0.90f))
                        ) {
                            Icon(
                                imageVector = if (garment.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = if (garment.isFavorite) colors.accent else colors.primaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        if (isSelected) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryCtaBg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = colors.primaryCtaText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = strings.selectedBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryCtaText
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
                        Text(
                            text = garment.localizedFabric(uiState.language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.secondaryCanvas)
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.selectForTryOn,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
