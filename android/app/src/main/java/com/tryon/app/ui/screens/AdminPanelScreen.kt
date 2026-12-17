package com.tryon.app.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tryon.app.domain.model.AdminPaymentRecord
import com.tryon.app.domain.model.AdminUserProfile
import com.tryon.app.domain.model.AppConfig
import com.tryon.app.domain.model.SupportMessage
import com.tryon.app.domain.model.SupportTicket
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import kotlinx.coroutines.delay

@Composable
fun AdminPanelScreen(
    profiles: List<AdminUserProfile>,
    payments: List<AdminPaymentRecord>,
    tickets: List<SupportTicket>,
    activeTicket: SupportTicket?,
    activeTicketMessages: List<SupportMessage>,
    appConfig: AppConfig,
    isLoading: Boolean,
    statusMessage: String?,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onUpdateUser: (userId: String, planTier: String, freeRemaining: Int) -> Unit,
    onOpenTicket: (SupportTicket) -> Unit,
    onCloseTicket: () -> Unit,
    onRefreshTicketMessages: () -> Unit,
    onReplyTicket: (String) -> Unit,
    onToggleTicketStatus: (SupportTicket) -> Unit,
    onSendNotification: (targetUserId: String?, title: String, body: String) -> Unit,
    onUploadBrandingAsset: (assetType: String, uriString: String) -> Unit,
    onSavePricing: (weeklyAzn: Double, monthlyAzn: Double, yearlyAzn: Double) -> Unit
) {
    val strings = LocalTryOnStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassAmbientBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .clickable {
                                if (activeTicket != null) onCloseTicket() else onBack()
                            },
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 20.dp,
                        elevation = 0.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = strings.adminHeaderTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = strings.adminHeaderSubtitle,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                }

                LiquidGlassSurface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onRefresh() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 20.dp,
                    elevation = 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color(0xFFFFD5E2),
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // Status Banner
            if (!statusMessage.isNullOrBlank()) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    cornerRadiusForMeniscus = 14.dp,
                    elevation = 0.dp,
                    darkTinted = true
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = statusMessage,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // 4 Sleek Liquid Glass Tabs
            if (activeTicket == null) {
                val tabLabels = listOf(
                    strings.adminTabUsers,
                    strings.adminTabTickets,
                    strings.adminTabNotify,
                    strings.adminTabBranding
                )
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 22.dp,
                    elevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabLabels.forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Brush.verticalGradient(listOf(Color(0xFF8A2440), Color(0xFF470818)))
                                        else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .border(
                                        width = if (selected) 0.9.dp else 0.dp,
                                        color = if (selected) LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.8f) else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Tab Content
            Box(modifier = Modifier.weight(1f)) {
                if (activeTicket != null) {
                    AdminTicketChatPane(
                        ticket = activeTicket,
                        messages = activeTicketMessages,
                        onRefreshMessages = onRefreshTicketMessages,
                        onReply = onReplyTicket,
                        onToggleStatus = { onToggleTicketStatus(activeTicket) }
                    )
                } else {
                    when (selectedTab) {
                        0 -> AdminUsersAndPaymentsTab(
                            profiles = profiles,
                            payments = payments,
                            onUpdateUser = onUpdateUser
                        )
                        1 -> AdminTicketsListTab(
                            tickets = tickets,
                            onOpenTicket = onOpenTicket
                        )
                        2 -> AdminNotificationsTab(
                            profiles = profiles,
                            onSendNotification = onSendNotification
                        )
                        3 -> AdminBrandingConfigTab(
                            appConfig = appConfig,
                            onUploadBrandingAsset = onUploadBrandingAsset,
                            onSavePricing = onSavePricing
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersAndPaymentsTab(
    profiles: List<AdminUserProfile>,
    payments: List<AdminPaymentRecord>,
    onUpdateUser: (userId: String, planTier: String, freeRemaining: Int) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    val plans = listOf("free", "weekly", "monthly", "yearly")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Text(
                text = "${strings.adminUsersSection} (${profiles.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        items(profiles, key = { it.id }) { profile ->
            var selectedPlan by remember(profile.id, profile.subscriptionPlan) { mutableStateOf(profile.subscriptionPlan) }
            var creditsText by remember(profile.id, profile.freeTryonRemaining) { mutableStateOf(profile.freeTryonRemaining.toString()) }

            AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.fullName,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryText
                            )
                            Text(
                                text = profile.email ?: profile.id.take(12),
                                fontSize = 12.sp,
                                color = colors.secondaryText
                            )
                        }
                        if (profile.isAdmin) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(LiquidGlassPalette.BurgundyPrimary)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("ADMIN", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    // Plan chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        plans.forEach { tier ->
                            val isSel = selectedPlan.equals(tier, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSel) LiquidGlassPalette.BurgundyPrimary
                                        else Color(0xFFF3E2E7).copy(alpha = 0.7f)
                                    )
                                    .clickable { selectedPlan = tier }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tier.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else LiquidGlassPalette.BurgundyPrimary
                                )
                            }
                        }
                    }

                    // Free credits + Save
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = creditsText,
                            onValueChange = { creditsText = it.filter { ch -> ch.isDigit() } },
                            label = { Text(strings.adminFreeCreditsLabel, fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        LiquidGlassSurface(
                            modifier = Modifier.clickable {
                                onUpdateUser(profile.id, selectedPlan, creditsText.toIntOrNull() ?: profile.freeTryonRemaining)
                            },
                            shape = CircleShape,
                            cornerRadiusForMeniscus = 16.dp,
                            elevation = 0.dp,
                            darkTinted = true
                        ) {
                            Text(
                                text = strings.adminSaveChanges,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        if (payments.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${strings.adminPaymentsSection} (${payments.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )
            }
            items(payments, key = { it.id }) { pay ->
                AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${pay.planTier.uppercase()} • ${pay.amountAzn} ${pay.currency}",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryText
                            )
                            Text(
                                text = "Order: ${pay.orderId}",
                                fontSize = 11.sp,
                                color = colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (pay.status == "paid") Color(0xFF10B981).copy(alpha = 0.16f)
                                    else Color(0xFFF59E0B).copy(alpha = 0.18f)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = pay.status.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (pay.status == "paid") Color(0xFF047857) else Color(0xFFB45309)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTicketsListTab(
    tickets: List<SupportTicket>,
    onOpenTicket: (SupportTicket) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        items(tickets, key = { it.id }) { ticket ->
            val isResolved = ticket.status.equals("resolved", ignoreCase = true)
            AtelierHairlineCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenTicket(ticket) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = ticket.subject,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText
                        )
                        Text(
                            text = "${ticket.userName ?: "User"} • ${ticket.userEmail ?: ""}",
                            fontSize = 12.sp,
                            color = colors.secondaryText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isResolved) Color(0xFF10B981).copy(alpha = 0.16f)
                                else LiquidGlassPalette.BurgundyPrimary.copy(alpha = 0.16f)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isResolved) strings.supportStatusResolved else strings.supportStatusOpen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isResolved) Color(0xFF047857) else LiquidGlassPalette.BurgundyPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTicketChatPane(
    ticket: SupportTicket,
    messages: List<SupportMessage>,
    onRefreshMessages: () -> Unit,
    onReply: (String) -> Unit,
    onToggleStatus: () -> Unit
) {
    val strings = LocalTryOnStrings.current
    var replyText by remember { mutableStateOf("") }
    val isResolved = ticket.status.equals("resolved", ignoreCase = true)

    LaunchedEffect(ticket.id) {
        while (true) {
            onRefreshMessages()
            delay(6_000L)
        }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            cornerRadiusForMeniscus = 18.dp,
            elevation = 0.dp,
            darkTinted = true
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(ticket.subject, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(ticket.userEmail ?: ticket.userName.orEmpty(), color = Color(0xFFFFD5E2), fontSize = 11.5.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onToggleStatus() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isResolved) strings.adminReopenTicket else strings.adminMarkResolved,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isAdmin = msg.senderRole.equals("admin", ignoreCase = true)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isAdmin) Alignment.End else Alignment.Start
                ) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(16.dp),
                        cornerRadiusForMeniscus = 16.dp,
                        elevation = 0.dp,
                        darkTinted = isAdmin
                    ) {
                        Text(
                            text = msg.body,
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            cornerRadiusForMeniscus = 26.dp,
            elevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text(strings.adminReplyPlaceholder, color = LiquidGlassPalette.RoseMutedText, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                IconButton(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onReply(replyText.trim())
                            replyText = ""
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun AdminNotificationsTab(
    profiles: List<AdminUserProfile>,
    onSendNotification: (targetUserId: String?, title: String, body: String) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    var isBroadcast by remember { mutableStateOf(true) }
    var selectedUserId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to strings.adminBroadcastAll, false to strings.adminSpecificUser).forEach { (bcast, label) ->
                        val sel = isBroadcast == bcast
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) LiquidGlassPalette.BurgundyPrimary else Color(0xFFF3E2E7))
                                .clickable {
                                    isBroadcast = bcast
                                    if (bcast) selectedUserId = null
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (sel) Color.White else LiquidGlassPalette.BurgundyPrimary
                            )
                        }
                    }
                }

                if (!isBroadcast && profiles.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        profiles.take(10).forEach { user ->
                            val sel = selectedUserId == user.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) LiquidGlassPalette.BurgundyPrimary.copy(alpha = 0.16f) else Color.Transparent)
                                    .clickable { selectedUserId = user.id }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(user.fullName, fontSize = 13.sp, color = colors.primaryText, fontWeight = FontWeight.Medium)
                                Text(user.email ?: "", fontSize = 11.5.sp, color = colors.secondaryText)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.adminNotifTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(strings.adminNotifBodyLabel) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                AtelierPrimaryButton(
                    text = strings.adminSendNotifCta,
                    enabled = title.isNotBlank() && body.isNotBlank() && (isBroadcast || selectedUserId != null),
                    onClick = {
                        onSendNotification(if (isBroadcast) null else selectedUserId, title.trim(), body.trim())
                        title = ""
                        body = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun AdminBrandingConfigTab(
    appConfig: AppConfig,
    onUploadBrandingAsset: (assetType: String, uriString: String) -> Unit,
    onSavePricing: (weeklyAzn: Double, monthlyAzn: Double, yearlyAzn: Double) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current

    var activeUploadType by remember { mutableStateOf("logo") }
    var weeklyStr by remember(appConfig.weeklyPriceAzn) { mutableStateOf(appConfig.weeklyPriceAzn.toString()) }
    var monthlyStr by remember(appConfig.monthlyPriceAzn) { mutableStateOf(appConfig.monthlyPriceAzn.toString()) }
    var yearlyStr by remember(appConfig.yearlyPriceAzn) { mutableStateOf(appConfig.yearlyPriceAzn.toString()) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadBrandingAsset(activeUploadType, uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Branding Assets: App Logo, Android Icon, iOS Icon
        val assets = listOf(
            Triple("logo", strings.adminLogoTitle, appConfig.logoUrl),
            Triple("android_icon", strings.adminAndroidIconTitle, appConfig.androidIconUrl),
            Triple("ios_icon", strings.adminIosIconTitle, appConfig.iosIconUrl)
        )
        assets.forEach { (assetKey, title, currentUrl) ->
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
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LiquidGlassPalette.BurgundyDeep)
                                .border(1.dp, LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!currentUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = currentUrl,
                                    contentDescription = title,
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Icon(Icons.Outlined.CloudUpload, contentDescription = null, tint = Color(0xFFFFD5E2))
                            }
                        }
                        Column {
                            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                            Text(
                                text = currentUrl?.substringAfterLast("/") ?: "Default",
                                fontSize = 11.5.sp,
                                color = colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LiquidGlassSurface(
                        modifier = Modifier.clickable {
                            activeUploadType = assetKey
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 16.dp,
                        elevation = 0.dp,
                        darkTinted = true
                    ) {
                        Text(
                            text = strings.adminUploadImageCta,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Dynamic Pricing Card
        AtelierHairlineCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.adminPricingTitle,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weeklyStr,
                        onValueChange = { weeklyStr = it },
                        label = { Text(strings.adminWeeklyPriceLabel, fontSize = 10.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = monthlyStr,
                        onValueChange = { monthlyStr = it },
                        label = { Text(strings.adminMonthlyPriceLabel, fontSize = 10.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = yearlyStr,
                        onValueChange = { yearlyStr = it },
                        label = { Text(strings.adminYearlyPriceLabel, fontSize = 10.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                AtelierPrimaryButton(
                    text = strings.adminSaveConfigCta,
                    onClick = {
                        onSavePricing(
                            weeklyStr.toDoubleOrNull() ?: appConfig.weeklyPriceAzn,
                            monthlyStr.toDoubleOrNull() ?: appConfig.monthlyPriceAzn,
                            yearlyStr.toDoubleOrNull() ?: appConfig.yearlyPriceAzn
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
