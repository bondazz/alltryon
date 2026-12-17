package com.tryon.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.AppNotification
import com.tryon.app.domain.model.NotificationType
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import com.tryon.app.viewmodel.MainTab

/**
 * Screen: Notification Center
 * Quiet luxury editorial design with statusBarsPadding, unified typography,
 * unread lime badge indicators, and 1-tap navigation to relevant atelier tabs.
 */
@Composable
fun NotificationCenterScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 1. Top Header: Liquid Glass Back button + Unified Screen Title + Mark All Read Action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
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
                            text = strings.notificationsTitle,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = (-0.4).sp
                        )
                        Text(
                            text = strings.notificationsSubtitle,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.82f),
                            fontFamily = FontFamily.SansSerif
                        )
                    }
            }

            // Mark All Read Button (Burgundy Liquid Glass Capsule)
            if (notifications.any { !it.isRead }) {
                LiquidGlassSurface(
                    modifier = Modifier.clickable { onMarkAllRead() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DoneAll,
                            contentDescription = "Mark all as read",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.notificationsMarkAllRead,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassSurface(
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 32.dp,
                        elevation = 6.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsNone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.notificationsEmptyTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.primaryText,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = strings.notificationsEmptyBody,
                        fontSize = 13.sp,
                        color = colors.secondaryText,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notification ->
                    val icon = when (notification.type) {
                        NotificationType.COLLECTION -> Icons.Outlined.Checkroom
                        NotificationType.TRY_ON_READY -> Icons.Outlined.AutoAwesome
                        NotificationType.STYLIST -> Icons.Outlined.ChatBubbleOutline
                        NotificationType.SYSTEM -> Icons.Outlined.Info
                    }

                    AtelierHairlineCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        onClick = { onNotificationClick(notification) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Badge Icon in Burgundy Liquid Glass Circle
                            LiquidGlassSurface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                cornerRadiusForMeniscus = 20.dp,
                                elevation = 4.dp,
                                darkTinted = !notification.isRead
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (!notification.isRead) Color(0xFFFFD5E2) else Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = notification.title,
                                        fontSize = 14.sp,
                                        fontWeight = if (!notification.isRead) FontWeight.SemiBold else FontWeight.Medium,
                                        color = colors.primaryText,
                                        fontFamily = FontFamily.SansSerif
                                    )

                                    if (!notification.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(LiquidGlassPalette.BurgundyPrimary)
                                        )
                                    }
                                }

                                Text(
                                    text = notification.body,
                                    fontSize = 13.sp,
                                    color = colors.secondaryText,
                                    fontFamily = FontFamily.SansSerif,
                                    lineHeight = 18.sp
                                )

                                Text(
                                    text = notification.timeAgo,
                                    fontSize = 11.sp,
                                    color = colors.secondaryText.copy(alpha = 0.75f),
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

