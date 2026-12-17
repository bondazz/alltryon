package com.tryon.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow
import com.tryon.app.domain.model.AvatarPresets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.tryon.app.ui.components.LiquidGlassPalette
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.R
import com.tryon.app.domain.model.AppLanguage
import com.tryon.app.domain.model.AuthMode
import com.tryon.app.domain.model.ThemePreference
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierSecondaryButton
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.TryOnUiState

/**
 * Screen 10: Clean Quiet Luxury Profile & Atelier Settings
 * Features statusBarsPadding to prevent notch/clock collision,
 * streamlined preferences, language chips, theme selection, and model management.
 */
@Composable
fun ProfileSettingsScreen(
    uiState: TryOnUiState,
    onBack: () -> Unit = {},
    onOpenPhotoSetup: () -> Unit = {},
    onOpenPlans: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onSelectAvatarPreset: (Int) -> Unit = {},
    onToggleAutoDelete24h: (Boolean) -> Unit,
    onToggleAiConsent: (Boolean) -> Unit = {},
    onUpgradeAccount: (String) -> Unit,
    onClearAllPersonalData: (String) -> Unit,
    onSignOut: () -> Unit = {}
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header with Liquid Glass Back Button and Crisp White Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidGlassSurface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onBack() },
                shape = CircleShape,
                cornerRadiusForMeniscus = 20.dp,
                elevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = strings.profileTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "alltryon atelier account",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.82f),
                    fontFamily = FontFamily.SansSerif
                )
            }
        }

        // 2. User Identity Card (Clean Editorial Style)
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // User Avatar
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, colors.hairlineBorder, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = AvatarPresets.getDrawableForIndex(uiState.userAccount.avatarPresetIndex)),
                        contentDescription = "User Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = uiState.userAccount.displayName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText
                        )
                        LiquidGlassSurface(
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 10.dp,
                            elevation = 2.dp,
                            darkTinted = true
                        ) {
                            Text(
                                text = if (uiState.userAccount.authMode == AuthMode.GUEST) "GUEST" else "MEMBER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD5E2),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = if (uiState.userAccount.authMode == AuthMode.GUEST) {
                            strings.guestModeBadge
                        } else {
                            uiState.userAccount.email.orEmpty()
                        },
                        fontSize = 13.sp,
                        color = colors.secondaryText
                    )
                }

                if (uiState.userAccount.authMode == AuthMode.GUEST) {
                    LiquidGlassSurface(
                        modifier = Modifier.clickable { onUpgradeAccount("atelier.member@tryon.luxury") },
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 14.dp,
                        elevation = 4.dp,
                        darkTinted = true
                    ) {
                        Text(
                            text = strings.upgradeAccountAction,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // 2a. Subscription Plan & Free Try-On Credits Card
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        cornerRadiusForMeniscus = 14.dp,
                        elevation = 4.dp,
                        darkTinted = true
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFFFD5E2),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = uiState.subscriptionPlan.title,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText
                        )
                        Text(
                            text = if (uiState.subscriptionPlan == SubscriptionPlanTier.FREE)
                                "${uiState.freeTryOnRemaining} / 5 pulsuz Try-On qalıb"
                            else
                                "Limitsiz AI Virtual Try-On aktivdir ✦",
                            fontSize = 12.sp,
                            color = colors.secondaryText
                        )
                    }
                }

                LiquidGlassSurface(
                    modifier = Modifier.clickable { onOpenPlans() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 4.dp,
                    darkTinted = true
                ) {
                    Text(
                        text = "Planlar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 2b. Avatar Selection Palette (12 Presets)
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profil Şəkli Seçimi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primaryText
                    )
                    Text(
                        text = "${uiState.userAccount.avatarPresetIndex} / 12",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.secondaryText
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(12) { idx ->
                        val presetIndex = idx + 1
                        val isSelected = uiState.userAccount.avatarPresetIndex == presetIndex
                        val drawableRes = AvatarPresets.getDrawableForIndex(presetIndex)

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) LiquidGlassPalette.BurgundyPrimary else LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable { onSelectAvatarPreset(presetIndex) }
                        ) {
                            Image(
                                painter = painterResource(id = drawableRes),
                                contentDescription = "Avatar $presetIndex",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            if (isSelected) {
                                LiquidGlassSurface(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(18.dp),
                                    shape = CircleShape,
                                    cornerRadiusForMeniscus = 9.dp,
                                    elevation = 2.dp,
                                    darkTinted = true
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected",
                                            tint = Color(0xFFFFD5E2),
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Model & Fitting Photo Card
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        cornerRadiusForMeniscus = 14.dp,
                        elevation = 4.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Model & Fitting Photo",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryText
                        )
                        Text(
                            text = uiState.selectedPortrait.title,
                            fontSize = 12.sp,
                            color = colors.secondaryText
                        )
                    }
                }

                LiquidGlassSurface(
                    modifier = Modifier.clickable { onOpenPhotoSetup() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 4.dp
                ) {
                    Text(
                        text = "Change",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // 4. Preferences Card: Language & Appearance
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Language Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = colors.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.languageSectionTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = uiState.language == lang
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) {
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF7A1833), Color(0xFF470818))
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.72f),
                                                    Color(0xFFF3E2E7).copy(alpha = 0.58f)
                                                )
                                            )
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.85f)
                                        else Color.White.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectLanguage(lang) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.flagCode,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else LiquidGlassPalette.BurgundyPrimary
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = colors.hairlineBorder, thickness = 0.5.dp)

                // Appearance Mode (System / Light / Dark)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = colors.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.appearanceSectionTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val themes = listOf(
                            ThemePreference.SYSTEM to strings.themeSystem,
                            ThemePreference.LIGHT to strings.themeLight,
                            ThemePreference.DARK to strings.themeDark
                        )
                        themes.forEach { (theme, label) ->
                            val selected = uiState.themePreference == theme
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) {
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF7A1833), Color(0xFF470818))
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = 0.72f),
                                                    Color(0xFFF3E2E7).copy(alpha = 0.58f)
                                                )
                                            )
                                        }
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.85f)
                                        else Color.White.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectTheme(theme) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else LiquidGlassPalette.BurgundyPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Privacy & Data Controls
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = strings.autoDelete24hTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.primaryText
                        )
                        Text(
                            text = strings.autoDelete24hSubtitle,
                            fontSize = 11.sp,
                            color = colors.secondaryText
                        )
                    }
                    Switch(
                        checked = uiState.userAccount.autoDeletePhotosAfter24h,
                        onCheckedChange = onToggleAutoDelete24h,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = LiquidGlassPalette.BurgundyPrimary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.45f),
                            uncheckedBorderColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.7f)
                        )
                    )
                }

                HorizontalDivider(color = colors.hairlineBorder, thickness = 0.5.dp)

                // Delete personal data action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClearAllPersonalData(strings.dataClearedConfirmation) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = colors.danger,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.clearAllDataAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.danger
                    )
                }

                HorizontalDivider(color = colors.hairlineBorder.copy(alpha = 0.5f), thickness = 0.5.dp)

                // Sign out action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSignOut() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = colors.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Hesabdan çıxış et",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.secondaryText
                    )
                }
            }
        }

        // 6. Security Footer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(colors.success)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "alltryon AI Engine • End-to-End Encrypted",
                fontSize = 11.sp,
                color = colors.secondaryText
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
