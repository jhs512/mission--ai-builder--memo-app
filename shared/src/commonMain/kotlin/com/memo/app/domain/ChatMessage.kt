package com.memo.app.domain

import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
data class ChatMessage(
    val id: String = Random.nextLong().toString(16),
    val role: Role,
    val content: String,
) {
    @Serializable
    enum class Role { USER, ASSISTANT }
}
