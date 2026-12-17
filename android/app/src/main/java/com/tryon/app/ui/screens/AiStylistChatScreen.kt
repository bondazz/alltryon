package com.tryon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.SupportMessage
import com.tryon.app.domain.model.SupportTicket
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors
import kotlinx.coroutines.delay

@Composable
fun AiStylistChatScreen(
    tickets: List<SupportTicket>,
    activeTicket: SupportTicket?,
    messages: List<SupportMessage>,
    isLoading: Boolean,
    onSelectTicket: (SupportTicket) -> Unit,
    onCreateTicket: (subject: String, initialMessage: String) -> Unit,
    onSendMessage: (String) -> Unit,
    onRefreshMessages: () -> Unit,
    onBackToTickets: () -> Unit
) {
    if (activeTicket == null) {
        SupportTicketsListView(
            tickets = tickets,
            isLoading = isLoading,
            onSelectTicket = onSelectTicket,
            onCreateTicket = onCreateTicket
        )
    } else {
        ActiveSupportTicketView(
            ticket = activeTicket,
            messages = messages,
            onSendMessage = onSendMessage,
            onRefreshMessages = onRefreshMessages,
            onBack = onBackToTickets
        )
    }
}

@Composable
private fun SupportTicketsListView(
    tickets: List<SupportTicket>,
    isLoading: Boolean,
    onSelectTicket: (SupportTicket) -> Unit,
    onCreateTicket: (subject: String, initialMessage: String) -> Unit
) {
    val colors = LocalTryOnColors.current
    val strings = LocalTryOnStrings.current
    var showCreateForm by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = strings.supportTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = strings.supportSubtitle,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.82f),
                    fontFamily = FontFamily.SansSerif
                )
            }

            LiquidGlassSurface(
                modifier = Modifier.clickable { showCreateForm = !showCreateForm },
                shape = CircleShape,
                cornerRadiusForMeniscus = 18.dp,
                elevation = 0.dp,
                darkTinted = true
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (showCreateForm) Icons.Outlined.Close else Icons.Outlined.Add,
                        contentDescription = null,
                        tint = Color(0xFFFFD5E2),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.supportNewTicket,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Inline New Support Ticket Form
        if (showCreateForm) {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                cornerRadiusForMeniscus = 22.dp,
                elevation = 0.dp,
                darkTinted = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.supportSubjectLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFD5E2)
                    )
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        placeholder = {
                            Text(
                                text = strings.supportSubjectPlaceholder,
                                color = LiquidGlassPalette.RoseMutedText,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFFD5E2),
                            unfocusedBorderColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.4f),
                            cursorColor = Color(0xFFFFD5E2)
                        )
                    )

                    Text(
                        text = strings.supportMessageLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFFD5E2)
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        placeholder = {
                            Text(
                                text = strings.supportMessagePlaceholder,
                                color = LiquidGlassPalette.RoseMutedText,
                                fontSize = 13.sp
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFFD5E2),
                            unfocusedBorderColor = LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.4f),
                            cursorColor = Color(0xFFFFD5E2)
                        )
                    )

                    AtelierPrimaryButton(
                        text = strings.supportCreateCta,
                        enabled = subject.isNotBlank() && message.isNotBlank() && !isLoading,
                        onClick = {
                            onCreateTicket(subject.trim(), message.trim())
                            subject = ""
                            message = ""
                            showCreateForm = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (isLoading && tickets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFFD5E2), strokeWidth = 2.5.dp)
            }
        } else if (tickets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = colors.secondaryText,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = strings.supportEmptyTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.primaryText
                    )
                    Text(
                        text = strings.supportEmptyBody,
                        fontSize = 13.sp,
                        color = colors.secondaryText
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tickets, key = { it.id }) { ticket ->
                    val isResolved = ticket.status.equals("resolved", ignoreCase = true)
                    AtelierHairlineCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        onClick = { onSelectTicket(ticket) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LiquidGlassSurface(
                                modifier = Modifier.size(42.dp),
                                shape = CircleShape,
                                cornerRadiusForMeniscus = 21.dp,
                                elevation = 0.dp,
                                darkTinted = true
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.SupportAgent,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD5E2),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = ticket.subject,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ticket.updatedAt.take(16).replace("T", " "),
                                    fontSize = 12.sp,
                                    color = colors.secondaryText
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (isResolved) Color(0xFF10B981).copy(alpha = 0.16f)
                                        else LiquidGlassPalette.BurgundyPrimary.copy(alpha = 0.18f)
                                    )
                                    .border(
                                        width = 0.8.dp,
                                        color = if (isResolved) Color(0xFF10B981).copy(alpha = 0.55f)
                                        else LiquidGlassPalette.BurgundyPrimary.copy(alpha = 0.5f),
                                        shape = CircleShape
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
    }
}

@Composable
private fun ActiveSupportTicketView(
    ticket: SupportTicket,
    messages: List<SupportMessage>,
    onSendMessage: (String) -> Unit,
    onRefreshMessages: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalTryOnStrings.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto-refresh ticket messages every 6 seconds for live Admin replies
    LaunchedEffect(ticket.id) {
        while (true) {
            onRefreshMessages()
            delay(6_000L)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Ticket Header (shadow-free refined Burgundy Liquid Glass)
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            cornerRadiusForMeniscus = 22.dp,
            elevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(LiquidGlassPalette.BurgundyDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SupportAgent,
                        contentDescription = null,
                        tint = Color(0xFFFFD5E2),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ticket.subject,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.supportTeamLabel,
                        fontSize = 11.sp,
                        color = Color(0xFFFFD5E2)
                    )
                }
            }
        }

        // Messages List (swipe down dismisses keyboard so bottom Liquid Glass navbar reappears!)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount > 14f) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    }
                }
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = !msg.senderRole.equals("admin", ignoreCase = true)
                val bubbleShape = RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomStart = if (isUser) 20.dp else 6.dp,
                    bottomEnd = if (isUser) 6.dp else 20.dp
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    if (isUser) {
                        LiquidGlassSurface(
                            shape = bubbleShape,
                            cornerRadiusForMeniscus = 20.dp,
                            elevation = 0.dp,
                            darkTinted = true
                        ) {
                            Text(
                                text = msg.body,
                                color = Color.White,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(bubbleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFFFCF5F7).copy(alpha = 0.92f),
                                            Color(0xFFF5E6EB).copy(alpha = 0.82f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.94f),
                                            LiquidGlassPalette.BurgundyRimBright.copy(alpha = 0.45f)
                                        )
                                    ),
                                    shape = bubbleShape
                                )
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)) {
                                Text(
                                    text = strings.supportTeamLabel,
                                    color = LiquidGlassPalette.BurgundyPrimary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = msg.body,
                                    color = Color(0xFF28050E),
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Liquid Glass Input Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount > 12f) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }
                    }
                }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                cornerRadiusForMeniscus = 28.dp,
                elevation = 0.dp,
                translucentBodyAlpha = 1.05f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = strings.supportInputPlaceholder,
                                fontSize = 13.5.sp,
                                color = LiquidGlassPalette.RoseMutedText
                            )
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = LiquidGlassPalette.BurgundyRimBright
                        )
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank()) {
                                    Brush.verticalGradient(listOf(Color(0xFF8A2440), Color(0xFF470818)))
                                } else {
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f))
                                    )
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = LiquidGlassPalette.BurgundyRimBright.copy(
                                    alpha = if (inputText.isNotBlank()) 0.85f else 0.35f
                                ),
                                shape = CircleShape
                            )
                            .clickable(enabled = inputText.isNotBlank()) {
                                onSendMessage(inputText.trim())
                                inputText = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
