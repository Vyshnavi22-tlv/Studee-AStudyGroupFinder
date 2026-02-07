package com.example.studee

data class ChatMessage(
    val id: String,
    val groupId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)