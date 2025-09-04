package com.example.minichatgpt
data class ChatMessage(val id: Long? = null,
                       val content: String,
                       val isUser: Boolean,
                       val timestamp: Long = System.currentTimeMillis()
)
