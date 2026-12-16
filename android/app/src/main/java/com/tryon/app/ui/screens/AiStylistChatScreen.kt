package com.tryon.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.ChatMessage
import com.tryon.app.domain.model.ChatSender
import com.tryon.app.domain.model.ChatSession
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.ui.components.AtelierHairlineCard
import com.tryon.app.ui.components.GarmentEditorialThumbnail
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import com.tryon.app.ui.theme.LocalTryOnColors

/**
 * Screen: AI Stylist & Fashion Chat
 * Features:
 * - List of previous chat conversations or active conversation
 * - New chat session button
 * - Real-time conversational fashion search and outfit recommendations
 * - Suggested garment cards directly inside chat bubbles that can be selected for Try-On
 */
@Composable
fun AiStylistChatScreen(
    chatSessions: List<ChatSession>,
    activeSession: ChatSession?,
    garments: List<GarmentItem>,
    onSelectSession: (ChatSession) -> Unit,
    onStartNewSession: () -> Unit,
    onSendMessage: (String) -> Unit,
    onBackToSessions: () -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit
) {
    val colors = LocalTryOnColors.current

    if (activeSession == null) {
        // Sessions List View
        ChatSessionsListView(
            sessions = chatSessions,
            onSelectSession = onSelectSession,
            onStartNewSession = onStartNewSession
        )
    } else {
        // Active Chat Conversation View
        ActiveChatConversationView(
            session = activeSession,
            allGarments = garments,
            onSendMessage = onSendMessage,
            onBack = onBackToSessions,
            onSelectGarmentForStudio = onSelectGarmentForStudio
        )
    }
}

@Composable
private fun ChatSessionsListView(
    sessions: List<ChatSession>,
    onSelectSession: (ChatSession) -> Unit,
    onStartNewSession: () -> Unit
) {
    val colors = LocalTryOnColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "AI Stylist Chat",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "Ask anything about styling, cuts & trends",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.82f),
                    fontFamily = FontFamily.SansSerif
                )
            }

            // New Chat Button (Burgundy Liquid Glass Capsule)
            LiquidGlassSurface(
                modifier = Modifier.clickable { onStartNewSession() },
                shape = CircleShape,
                cornerRadiusForMeniscus = 18.dp,
                elevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "New",
                        tint = Color(0xFFFFD5E2),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "New Chat",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Quick Suggestion Chips (Burgundy Liquid Glass Pills)
        Text(
            text = "Suggested Questions",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.85f)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val suggestions = listOf(
                "Find an elegant black dress for an evening gala",
                "What jacket matches white trousers?",
                "Minimalist capsule wardrobe for autumn"
            )
            items(suggestions) { prompt ->
                LiquidGlassSurface(
                    modifier = Modifier.clickable { onStartNewSession() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 18.dp,
                    elevation = 4.dp
                ) {
                    Text(
                        text = prompt,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Recent Conversations",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )

        if (sessions.isEmpty()) {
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
                        text = "No chats yet",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.primaryText
                    )
                    Text(
                        text = "Start a chat to discover matching outfits with AI",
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
                items(sessions, key = { it.id }) { session ->
                    AtelierHairlineCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        onClick = { onSelectSession(session) }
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
                                elevation = 4.dp,
                                darkTinted = true
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD5E2),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = session.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = session.lastMessagePreview,
                                    fontSize = 13.sp,
                                    color = colors.secondaryText,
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
}

@Composable
private fun ActiveChatConversationView(
    session: ChatSession,
    allGarments: List<GarmentItem>,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit,
    onSelectGarmentForStudio: (GarmentItem) -> Unit
) {
    val colors = LocalTryOnColors.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(session.messages.size) {
        if (session.messages.isNotEmpty()) {
            listState.animateScrollToItem(session.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Chat Header (Burgundy Liquid Glass)
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            cornerRadiusForMeniscus = 22.dp,
            elevation = 6.dp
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
                        contentDescription = "Back",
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
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFFD5E2),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "alltryon AI Stylist",
                        fontSize = 11.sp,
                        color = Color(0xFF2E6F4E)
                    )
                }
            }
        }

        // Messages List (swipe down dismisses keyboard so bottom Liquid Glass navbar reappears!)
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current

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
            items(session.messages, key = { it.id }) { msg ->
                val isUser = msg.sender == ChatSender.USER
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
                        // User Message: Deep Burgundy Liquid Glass Bubble
                        LiquidGlassSurface(
                            shape = bubbleShape,
                            cornerRadiusForMeniscus = 20.dp,
                            elevation = 6.dp,
                            darkTinted = true
                        ) {
                            Text(
                                text = msg.text,
                                color = Color.White,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                            )
                        }
                    } else {
                        // AI Stylist Message: Frosted Rose-Pearl Liquid Glass Bubble
                        Box(
                            modifier = Modifier
                                .clip(bubbleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFFFCF5F7).copy(alpha = 0.90f),
                                            Color(0xFFF5E6EB).copy(alpha = 0.78f)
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
                            Text(
                                text = msg.text,
                                color = Color(0xFF28050E),
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                            )
                        }
                    }

                    // Suggested Garments Carousel inside chat message
                    if (msg.suggestedGarmentIds.isNotEmpty()) {
                        val matchingGarments = allGarments.filter { it.id in msg.suggestedGarmentIds }
                        if (matchingGarments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(matchingGarments) { g ->
                                    AtelierHairlineCard(
                                        modifier = Modifier.width(134.dp),
                                        cornerRadius = 16.dp,
                                        onClick = { onSelectGarmentForStudio(g) }
                                    ) {
                                        Column {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(100.dp)
                                            ) {
                                                GarmentEditorialThumbnail(
                                                    garment = g,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = g.titleEn,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.primaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Tap to Try-On →",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = LiquidGlassPalette.BurgundyPrimary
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
        }

        // Bottom Liquid Glass Message Input Bar (swipe down on bar also dismisses keyboard!)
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
                elevation = 10.dp,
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
                                text = "Ask AI stylist for outfits, cuts, styles...",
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
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF8A2440), Color(0xFF470818))
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.16f),
                                            Color.White.copy(alpha = 0.10f)
                                        )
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
                                onSendMessage(inputText)
                                inputText = ""
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

