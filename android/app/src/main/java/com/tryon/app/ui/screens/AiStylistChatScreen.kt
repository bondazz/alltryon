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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.domain.model.ChatMessage
import com.tryon.app.domain.model.ChatSender
import com.tryon.app.domain.model.ChatSession
import com.tryon.app.domain.model.GarmentItem
import com.tryon.app.ui.components.GarmentEditorialThumbnail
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
            .background(colors.primaryCanvas)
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryText,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = "Ask anything about styling, cuts & trends",
                    fontSize = 13.sp,
                    color = colors.secondaryText,
                    fontFamily = FontFamily.SansSerif
                )
            }

            // New Chat Button (#1F2926 with Lime icon)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onStartNewSession() },
                color = colors.primaryCtaBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "New",
                        tint = Color(0xFFD7F17A), // Lime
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

        // Quick Suggestion Chips
        Text(
            text = "Suggested Questions",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = colors.secondaryText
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
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(12.dp))
                        .clickable { onStartNewSession() },
                    color = colors.elevatedSurface
                ) {
                    Text(
                        text = prompt,
                        fontSize = 12.5.sp,
                        color = colors.primaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Recent Conversations",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.primaryText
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
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, colors.hairlineBorder, RoundedCornerShape(16.dp))
                            .clickable { onSelectSession(session) },
                        color = colors.elevatedSurface
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryCtaBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFD7F17A),
                                    modifier = Modifier.size(20.dp)
                                )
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
            .background(colors.primaryCanvas)
    ) {
        // Chat Header
        Surface(
            color = colors.primaryCanvas,
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 0.5.dp, color = colors.hairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.primaryText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.primaryCtaBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFD7F17A),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primaryText,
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

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(session.messages, key = { it.id }) { msg ->
                val isUser = msg.sender == ChatSender.USER

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                )
                            )
                            .border(
                                width = if (isUser) 0.dp else 1.dp,
                                color = colors.hairlineBorder,
                                shape = RoundedCornerShape(16.dp)
                            ),
                        color = if (isUser) colors.primaryCtaBg else colors.elevatedSurface
                    ) {
                        Text(
                            text = msg.text,
                            color = if (isUser) Color.White else colors.primaryText,
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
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
                                    Surface(
                                        modifier = Modifier
                                            .width(130.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, colors.hairlineBorder, RoundedCornerShape(12.dp))
                                            .clickable { onSelectGarmentForStudio(g) },
                                        color = colors.elevatedSurface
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
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.primaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Tap to Try-On →",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF2E6F4E)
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

        // Bottom Input Row
        Surface(
            color = colors.primaryCanvas,
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 0.5.dp, color = colors.hairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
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
                            color = colors.secondaryText
                        )
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.elevatedSurface,
                        unfocusedContainerColor = colors.elevatedSurface,
                        focusedBorderColor = colors.primaryCtaBg,
                        unfocusedBorderColor = colors.hairlineBorder,
                        focusedTextColor = colors.primaryText,
                        unfocusedTextColor = colors.primaryText
                    )
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isNotBlank()) Color(0xFFD7F17A) else colors.hairlineBorder)
                        .clickable(enabled = inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Send",
                        tint = if (inputText.isNotBlank()) Color(0xFF171B1A) else colors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

