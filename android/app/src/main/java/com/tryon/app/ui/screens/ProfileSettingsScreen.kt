package com.tryon.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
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
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onToggleAutoDelete24h: (Boolean) -> Unit,
    onToggleAiConsent: (Boolean) -> Unit,
    onUpgradeAccount: (String) -> Unit,
    onClearAllPersonalData: (String) -> Unit,
    onSignOut: () -> Unit = {}
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.primaryCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Header with Back Navigation and Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(colors.elevatedSurface)
                    .border(0.5.dp, colors.hairlineBorder.copy(alpha = 0.6f), CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.primaryText,
                    modifier = Modifier.size(19.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = strings.profileTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryText,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = "alltryon atelier account",
                    fontSize = 13.sp,
                    color = colors.secondaryText,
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
                // User Avatar with edit badge
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, colors.hairlineBorder, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.user_avatar_editorial),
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
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFD7F17A).copy(alpha = 0.25f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (uiState.userAccount.authMode == AuthMode.GUEST) "GUEST" else "MEMBER",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryText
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primaryCtaBg)
                            .clickable { onUpgradeAccount("atelier.member@tryon.luxury") }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = strings.upgradeAccountAction,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryCtaText
                        )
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.secondaryCanvas),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = colors.primaryText,
                            modifier = Modifier.size(20.dp)
                        )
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

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.secondaryCanvas)
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(10.dp))
                        .clickable { onOpenPhotoSetup() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Change",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.primaryText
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
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) colors.primaryCtaBg else colors.secondaryCanvas)
                                    .border(1.dp, colors.hairlineBorder, RoundedCornerShape(10.dp))
                                    .clickable { onSelectLanguage(lang) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.flagCode,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colors.primaryCtaText else colors.primaryText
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
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) colors.primaryCtaBg else colors.secondaryCanvas)
                                    .border(1.dp, colors.hairlineBorder, RoundedCornerShape(10.dp))
                                    .clickable { onSelectTheme(theme) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) colors.primaryCtaText else colors.primaryText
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
                            checkedThumbColor = colors.primaryCtaText,
                            checkedTrackColor = colors.primaryCtaBg
                        )
                    )
                }

                HorizontalDivider(color = colors.hairlineBorder, thickness = 0.5.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = strings.aiConsentTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.primaryText
                        )
                        Text(
                            text = strings.aiConsentSubtitle,
                            fontSize = 11.sp,
                            color = colors.secondaryText
                        )
                    }
                    Switch(
                        checked = uiState.userAccount.aiProcessingConsentGranted,
                        onCheckedChange = onToggleAiConsent,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.primaryCtaText,
                            checkedTrackColor = colors.primaryCtaBg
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
