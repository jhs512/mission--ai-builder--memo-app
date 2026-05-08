package com.memo.app.domain

import kotlin.random.Random

data class ChatMessage(
    val id: String = Random.nextLong().toString(16),
    val role: Role,
    val content: String,
) {
    enum class Role { USER, ASSISTANT }
}
