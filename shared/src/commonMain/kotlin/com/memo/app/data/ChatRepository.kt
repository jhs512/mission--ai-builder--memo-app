package com.memo.app.data

import com.memo.app.domain.ChatMessage

interface ChatRepository {
    suspend fun loadMessages(): List<ChatMessage>
    suspend fun saveMessages(messages: List<ChatMessage>)
    suspend fun clearMessages()
}
