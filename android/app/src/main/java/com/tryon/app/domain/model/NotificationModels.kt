package com.tryon.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class NotificationType {
    COLLECTION,
    TRY_ON_READY,
    STYLIST,
    SYSTEM
}

@Serializable
data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val type: NotificationType,
    val isRead: Boolean = false,
    val targetTab: String? = null
)

