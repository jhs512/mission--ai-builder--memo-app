package com.memo.app.domain

import kotlinx.serialization.Serializable

@Serializable
enum class AiModel(val displayName: String) {
    OLLAMA_LOCAL("Ollama (로컬)"),
    CLAUDE_API("Claude API Key"),
    CLAUDE_OAUTH("Claude OAuth"),
}
