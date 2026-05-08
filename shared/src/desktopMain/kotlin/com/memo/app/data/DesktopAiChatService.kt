package com.memo.app.data

import com.memo.app.domain.AiModel
import com.memo.app.domain.AppSettings
import com.memo.app.domain.ChatMessage
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.*

class DesktopAiChatService : AiChatService {
    private val client = HttpClient(OkHttp)
    private val json = Json { ignoreUnknownKeys = true }

    override fun sendMessage(
        messages: List<ChatMessage>,
        systemPrompt: String?,
        settings: AppSettings,
    ): Flow<String> = flow {
        when (settings.aiModel) {
            AiModel.OLLAMA_LOCAL -> {
                val body = buildOllamaBody(messages, systemPrompt, settings)
                val response = client.post("${settings.ollamaBaseUrl}/api/chat") {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
                if (!response.status.isSuccess()) {
                    throw Exception("Ollama 오류 (${response.status.value}): 서버에 연결할 수 없습니다")
                }
                val channel = response.bodyAsChannel()
                while (!channel.isClosedForRead) {
                    val line = channel.readUTF8Line() ?: break
                    if (line.isBlank()) continue
                    try {
                        val obj = json.parseToJsonElement(line).jsonObject
                        val content = obj["message"]?.jsonObject?.get("content")?.jsonPrimitive?.content
                        if (!content.isNullOrEmpty()) emit(content)
                        if (obj["done"]?.jsonPrimitive?.boolean == true) break
                    } catch (_: Exception) {}
                }
            }

            AiModel.CLAUDE_API -> {
                val apiKey = settings.claudeApiKey?.takeIf { it.isNotBlank() }
                    ?: throw Exception("Claude API Key가 설정되지 않았습니다. 설정에서 API Key를 입력해주세요.")
                val body = buildClaudeBody(messages, systemPrompt, settings)
                val response = client.post("https://api.anthropic.com/v1/messages") {
                    header("x-api-key", apiKey)
                    header("anthropic-version", "2023-06-01")
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
                if (!response.status.isSuccess()) {
                    throw Exception("Claude API 오류 (${response.status.value}): API Key를 확인해주세요")
                }
                val channel = response.bodyAsChannel()
                while (!channel.isClosedForRead) {
                    val line = channel.readUTF8Line() ?: break
                    if (!line.startsWith("data: ")) continue
                    val data = line.removePrefix("data: ").trim()
                    if (data.isBlank()) continue
                    try {
                        val obj = json.parseToJsonElement(data).jsonObject
                        if (obj["type"]?.jsonPrimitive?.content == "content_block_delta") {
                            val text = obj["delta"]?.jsonObject?.get("text")?.jsonPrimitive?.content
                            if (!text.isNullOrEmpty()) emit(text)
                        }
                    } catch (_: Exception) {}
                }
            }

            AiModel.CLAUDE_OAUTH -> throw UnsupportedOperationException(
                "Claude OAuth는 아직 지원되지 않습니다. Claude API Key를 사용해주세요."
            )
        }
    }

    private fun buildOllamaBody(
        messages: List<ChatMessage>,
        systemPrompt: String?,
        settings: AppSettings,
    ): String = buildJsonObject {
        put("model", settings.ollamaModel)
        put("stream", true)
        putJsonArray("messages") {
            if (systemPrompt != null) {
                addJsonObject {
                    put("role", "system")
                    put("content", systemPrompt)
                }
            }
            messages.forEach { msg ->
                addJsonObject {
                    put("role", if (msg.role == ChatMessage.Role.USER) "user" else "assistant")
                    put("content", msg.content)
                }
            }
        }
    }.toString()

    private fun buildClaudeBody(
        messages: List<ChatMessage>,
        systemPrompt: String?,
        settings: AppSettings,
    ): String = buildJsonObject {
        put("model", settings.claudeModel)
        put("max_tokens", 8096)
        put("stream", true)
        if (systemPrompt != null) put("system", systemPrompt)
        putJsonArray("messages") {
            messages.forEach { msg ->
                addJsonObject {
                    put("role", if (msg.role == ChatMessage.Role.USER) "user" else "assistant")
                    put("content", msg.content)
                }
            }
        }
    }.toString()
}
