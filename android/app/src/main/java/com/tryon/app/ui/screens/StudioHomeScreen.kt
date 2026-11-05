package com.tryon.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.R
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.GarmentCategory
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.domain.model.TryOnResultItem
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.adaptive.LocalAdaptiveLayout
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState

/**
 * Screen 03: Home Screen pixel-matched to the new design:
 * - Header: TRYON (28pt/800) + Lime Slash emblem + Notification Bell + Profile Avatar
 * - Tagline: "YOUR DIGITAL FITTING ROOM" (10pt/500 uppercase)
 * - Headline: "Looks better" (42pt/800 Manrope) + "on you." (49pt/400 Italic Serif) + Lime asterisk ✳
 * - Subtitle: "Discover your next favorite look." (14pt/400)
 * - Studio Card: Ratio ~1.2:1, 22pt corner radius. Real model photos (before/after toggle preview)
 *   with floating "THE NEW LOOK" blazer card and bottom-right mini Before/After switcher pills!
 * - Main CTA Button: 56pt height, 18pt radius, dark studio color (#1F2926), camera icon,
 *   "Try a look on" text + 42x42pt Lime accent arrow button (#D7F17A).
 * - "Made for you" section with "Explore all →"
 * - Editorial garment cards: 145x108pt ratio, 16pt radius, with wishlist heart icons.
 */
@Composable
fun StudioHomeScreen(
    uiState: TryOnUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onStartTryOnStudio: () -> Unit,
    onOpenPhotoSetup: () -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenExplore: () -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onReopenSavedResult: (TryOnResultItem) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val adaptive = LocalAdaptiveLayout.current

    // Active preview mode on the hero card: 0 = Before (White top), 1 = After (White blazer try-on)
    var selectedPhotoIndex by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.primaryCanvas)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 16.dp, // 16pt screen padding from spec
                vertical = 10.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header: alltryon Brand Logo | Bell icon + User Avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // alltryon Official Brand Logo
            Image(
                painter = painterResource(id = R.drawable.alltryon_logo),
                contentDescription = "alltryon",
                modifier = Modifier
                    .height(32.dp)
                    .width(130.dp),
                contentScale = ContentScale.Fit
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Subtle circular notification bell button with unread indicator
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.elevatedSurface)
                        .border(0.5.dp, colors.hairlineBorder.copy(alpha = 0.6f), CircleShape)
                        .clickable { onOpenNotifications() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = colors.primaryText,
                        modifier = Modifier.size(19.dp)
                    )

                    if (uiState.notifications.any { !it.isRead }) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 7.dp, end = 7.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD7F17A)) // Lime unread dot
                        )
                    }
                }

                // User Avatar - Directly opens Profile & Settings (Nastroyka)
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(0.5.dp, colors.hairlineBorder.copy(alpha = 0.6f), CircleShape)
                        .clickable { onOpenProfile() }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.user_avatar_editorial),
                        contentDescription = "Profile",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // 2. Editorial Tagline & Dual-Font Headline
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-4).dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "YOUR DIGITAL FITTING ROOM",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.4.sp,
                color = colors.secondaryText,
                fontFamily = FontFamily.SansSerif
            )

            // "Looks better" (42pt Bold Sans)
            Text(
                text = "Looks better",
                fontSize = if (adaptive.isCompactScreen) 36.sp else 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1.4).sp,
                lineHeight = if (adaptive.isCompactScreen) 38.sp else 42.sp,
                color = colors.primaryText,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(top = 2.dp)
            )

            // "on you." tightly placed right under "Looks better"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.offset(y = (-6).dp) // Tightly close to "Looks better"
            ) {
                Text(
                    text = "on you.",
                    fontSize = if (adaptive.isCompactScreen) 42.sp else 49.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.5).sp,
                    lineHeight = if (adaptive.isCompactScreen) 44.sp else 48.sp,
                    color = colors.primaryText,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "*",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD7F17A) // Lime accent
                )
            }
        }

        // 3. Studio Card: Exact full image aspect ratio (819 / 1024 = 0.80f), completely transparent background
        // Displays 100% of the original photo without ANY cropping or clipping!
        // Top-left overlay: "Discover your next favorite look." pushed slightly down
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(819f / 1024f) // Exact 100% natural dimensions of your photos
                .clip(RoundedCornerShape(22.dp))
                .background(Color.Transparent) // Completely transparent background
        ) {
            // Main Model Image - Full size, Fit scaling with Zero crop, completely transparent background
            Image(
                painter = painterResource(
                    id = if (selectedPhotoIndex == 0) R.drawable.slide_before else R.drawable.slide_after
                ),
                contentDescription = "Studio Fitting Model",
                modifier = Modifier.fillMaxSize(),
                alignment = Alignment.Center,
                contentScale = ContentScale.Fit // Shows 100% full photo from head to toe
            )

            // Overlaid on top-left of image: "Discover your next favorite look." lowered down slightly
            Text(
                text = "Discover your next favorite look.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = colors.primaryText,
                lineHeight = 20.sp,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = 16.dp) // Lowered down as requested
            )

            // Floating "THE NEW LOOK" Garment Card (Left side)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 14.dp)
                    .width(115.dp)
                    .height(154.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.floating_garment_card),
                    contentDescription = "Garment: The New Look",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            // Bottom-Right mini Before / After selector pills with arrow (refined subtle editorial pill)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.5.dp, colors.hairlineBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                color = colors.elevatedSurface.copy(alpha = 0.92f)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Thumbnail 0: Before (tank top)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (selectedPhotoIndex == 0) 1.dp else 0.dp,
                                color = if (selectedPhotoIndex == 0) colors.primaryCtaBg else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedPhotoIndex = 0 }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.slide_before),
                            contentDescription = "Before Look",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Mini chevron arrow
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = colors.secondaryText,
                        modifier = Modifier.size(14.dp)
                    )

                    // Thumbnail 1: After (blazer try-on)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (selectedPhotoIndex == 1) 1.dp else 0.dp,
                                color = if (selectedPhotoIndex == 1) colors.primaryCtaBg else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedPhotoIndex = 1 }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.slide_after),
                            contentDescription = "Try-On Result",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }

        // 4. Primary Try-On Action Bar
        // 56pt height, 18pt radius, dark studio color (#1F2926), camera icon + 42x42pt Lime arrow button (#D7F17A)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .clickable { onStartTryOnStudio() },
            color = colors.primaryCtaBg // #1F2926
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )

                    // Vertical hairline divider inside button
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.White.copy(alpha = 0.18f))
                    )

                    Text(
                        text = "Try a look on",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                // 42x42 pt Lime circular accent button (#D7F17A) with dark arrow
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD7F17A)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NorthEast,
                        contentDescription = "Start",
                        tint = Color(0xFF171B1A),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 4.5 alltryon Lens: "Shopping Mode" Trigger Card
        val context = androidx.compose.ui.platform.LocalContext.current
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    (context as? com.tryon.app.MainActivity)?.startShoppingMode()
                },
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFEBEAE5).copy(alpha = 0.85f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x22171B1A))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2926)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.alltryon_logo),
                            contentDescription = "alltryon Lens",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "alltryon Lens",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF171B1A),
                                fontFamily = FontFamily.SansSerif
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD7F17A))
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "SHOPPING MODE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF171B1A),
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        Text(
                            text = "Trendyol, Zara və Instagram-da üzən düymə ilə sına",
                            fontSize = 11.5.sp,
                            color = Color(0xFF6B726D),
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = "Enable",
                    tint = Color(0xFF171B1A),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // 5. "Made for you" Section Header (22pt Bold Manrope)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Made for you",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                color = colors.primaryText,
                fontFamily = FontFamily.SansSerif
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.clickable { onOpenExplore() }
            ) {
                Text(
                    text = "Explore all",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.secondaryText
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = null,
                    tint = colors.secondaryText,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // 6. Editorial Garment Cards: 145x108pt ratio, 16pt radius, 8-10pt gap
        // Soft tailoring • After dark • Modern classics with wishlist heart icons
        EditorialGarmentCollectionRow(
            onOpenGarment = { onOpenExplore() }
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * Editorial collection cards (145x108pt ratio, 16pt radius, 8-10pt gap) with wishlist hearts
 */
@Composable
private fun EditorialGarmentCollectionRow(
    onOpenGarment: () -> Unit
) {
    val items = listOf(
        Triple("Soft tailoring", R.drawable.cat_soft_tailoring, GarmentCategory.JACKETS),
        Triple("After dark", R.drawable.cat_after_dark, GarmentCategory.DRESSES),
        Triple("Modern classics", R.drawable.cat_modern_classics, GarmentCategory.JACKETS)
    )

    LazyRow(
        contentPadding = PaddingValues(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items) { (title, resId, _) ->
            Column(
                modifier = Modifier
                    .width(152.dp)
                    .clickable { onOpenGarment() },
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEBEAE5))
                ) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF171B1A),
                        fontFamily = FontFamily.SansSerif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Save",
                        tint = Color(0xFF747B75),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
