package com.tryon.app.domain.model

data class ChatMessage(
    val id: String,
    val sender: ChatSender,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val suggestedGarmentIds: List<String> = emptyList()
)

enum class ChatSender {
    USER,
    AI_STYLIST
}

data class ChatSession(
    val id: String,
    val title: String,
    val lastMessagePreview: String,
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val messages: List<ChatMessage> = emptyList()
)

