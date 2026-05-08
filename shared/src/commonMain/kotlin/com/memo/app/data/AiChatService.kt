package com.memo.app.data

import com.memo.app.domain.AppSettings
import com.memo.app.domain.ChatMessage
import kotlinx.coroutines.flow.Flow

interface AiChatService {
    fun sendMessage(
        messages: List<ChatMessage>,
        systemPrompt: String?,
        settings: AppSettings,
    ): Flow<String>
}
