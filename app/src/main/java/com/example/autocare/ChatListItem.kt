package com.example.autocare.models

data class ChatListItem(
    val chatId: String = "",
    val otherId: String = "",
    val name: String = "",
    val lastMessage: String = "",
    val time: String = "",
    val profileUrl: String? = null
)
