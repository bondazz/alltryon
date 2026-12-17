package com.tryon.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SupportTicket(
    val id: String,
    val userId: String,
    val userEmail: String? = null,
    val userName: String? = null,
    val subject: String,
    val status: String = "open", // "open" | "resolved"
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class SupportMessage(
    val id: String,
    val ticketId: String,
    val senderId: String,
    val senderRole: String = "user", // "user" | "admin"
    val body: String,
    val createdAt: String = ""
)
