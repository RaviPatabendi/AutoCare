package com.example.autocare

data class ChatHistoryItem(
    val chatId: String = "",
    val lastMessage: String = "",
    val lastSenderRole: String = "",
    val timestamp: Long = 0L
)
