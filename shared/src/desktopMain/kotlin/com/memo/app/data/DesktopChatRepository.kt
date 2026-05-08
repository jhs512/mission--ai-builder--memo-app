package com.memo.app.data

import com.memo.app.domain.ChatMessage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okio.FileSystem
import okio.Path.Companion.toPath

class DesktopChatRepository : ChatRepository {
    private val fs = FileSystem.SYSTEM
    private val configDir = "${System.getProperty("user.home")}/.config/mymemoapp".toPath()
    private val chatFile = configDir / "chat_history.json"
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun loadMessages(): List<ChatMessage> {
        if (!fs.exists(chatFile)) return emptyList()
        return try {
            val content = fs.read(chatFile) { readUtf8() }
            json.decodeFromString(content)
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun saveMessages(messages: List<ChatMessage>) {
        fs.createDirectories(configDir)
        fs.write(chatFile) { writeUtf8(json.encodeToString(messages)) }
    }

    override suspend fun clearMessages() {
        if (fs.exists(chatFile)) fs.delete(chatFile)
    }
}
