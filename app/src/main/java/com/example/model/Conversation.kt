package com.example.model

data class Conversation(
    val id: String,
    val participant: User,
    val lastMessage: Message? = null,
    val unreadCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
