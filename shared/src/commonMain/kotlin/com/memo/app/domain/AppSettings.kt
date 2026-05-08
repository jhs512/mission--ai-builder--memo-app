package com.memo.app.domain

import kotlinx.serialization.Serializable

@Serializable
data class AppSettings(
    val vaultPath: String? = null,
    val aiModel: AiModel = AiModel.OLLAMA_LOCAL,
    val ollamaBaseUrl: String = "http://localhost:11434",
    val ollamaModel: String = "llama3.2",
    val claudeApiKey: String? = null,
    val claudeModel: String = "claude-sonnet-4-6",
)
