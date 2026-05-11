package com.memo.app.ui.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memo.app.domain.AiModel
import com.memo.app.domain.AppSettings
import com.memo.app.domain.ChatMessage

@Composable
fun ChatPanel(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    injectContext: Boolean,
    activeNoteName: String?,
    appSettings: AppSettings,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onToggleContext: () -> Unit,
    onApplyToNote: (String) -> Unit,
    onUpdateSettings: (AiModel, String, String, String?, String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var settingsVisible by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }

    var editedModel by remember(appSettings.aiModel) { mutableStateOf(appSettings.aiModel) }
    var editedOllamaUrl by remember(appSettings.ollamaBaseUrl) { mutableStateOf(appSettings.ollamaBaseUrl) }
    var editedOllamaModel by remember(appSettings.ollamaModel) { mutableStateOf(appSettings.ollamaModel) }
    var editedClaudeKey by remember(appSettings.claudeApiKey) { mutableStateOf(appSettings.claudeApiKey ?: "") }
    var editedClaudeModel by remember(appSettings.claudeModel) { mutableStateOf(appSettings.claudeModel) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.size - 1)
        }
    }

    val sendMessage = {
        if (inputText.isNotBlank() && !isLoading) {
            onSendMessage(inputText.trim())
            inputText = ""
        }
    }

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AI 채팅",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = { settingsVisible = !settingsVisible },
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "설정",
                        modifier = Modifier.size(16.dp),
                        tint = if (settingsVisible) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onClearChat, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "대화 초기화",
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "닫기",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                HorizontalDivider()
            }

            // Settings panel
            AnimatedVisibility(visible = settingsVisible) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "LLM 모델",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        AiModel.entries.filter { it != AiModel.CLAUDE_OAUTH }.forEach { model ->
                            val selected = editedModel == model
                            if (selected) {
                                Button(
                                    onClick = { editedModel = model },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = model.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { editedModel = model },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = model.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    when (editedModel) {
                        AiModel.OLLAMA_LOCAL -> {
                            OutlinedTextField(
                                value = editedOllamaUrl,
                                onValueChange = { editedOllamaUrl = it },
                                label = { Text("Base URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodySmall,
                            )
                            OutlinedTextField(
                                value = editedOllamaModel,
                                onValueChange = { editedOllamaModel = it },
                                label = { Text("모델명") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodySmall,
                            )
                        }
                        AiModel.CLAUDE_API -> {
                            OutlinedTextField(
                                value = editedClaudeKey,
                                onValueChange = { editedClaudeKey = it },
                                label = { Text("API Key") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodySmall,
                            )
                            OutlinedTextField(
                                value = editedClaudeModel,
                                onValueChange = { editedClaudeModel = it },
                                label = { Text("모델") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodySmall,
                            )
                        }
                        AiModel.CLAUDE_OAUTH -> {
                            Text(
                                text = "Claude OAuth는 아직 지원되지 않습니다.\nClaude API Key를 사용해주세요.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onUpdateSettings(
                                editedModel,
                                editedOllamaUrl,
                                editedOllamaModel,
                                editedClaudeKey.takeIf { it.isNotBlank() },
                                editedClaudeModel,
                            )
                            settingsVisible = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("저장")
                    }
                    HorizontalDivider()
                }
            }

            // Message list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 8.dp,
                    vertical = 8.dp,
                ),
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatMessageBubble(msg, onApplyToNote)
                }
            }

            HorizontalDivider()

            // Context inject toggle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                FilterChip(
                    selected = injectContext,
                    onClick = onToggleContext,
                    label = {
                        Text(
                            text = "노트 컨텍스트",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
                if (injectContext) {
                    Text(
                        text = if (activeNoteName != null) "📄 $activeNoteName" else "열린 노트 없음",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeNoteName != null)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                    )
                }
            }

            // Input area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Default,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent { event ->
                                if (event.type == KeyEventType.KeyDown &&
                                    event.key == Key.Enter &&
                                    !event.isShiftPressed
                                ) {
                                    sendMessage()
                                    true
                                } else {
                                    false
                                }
                            },
                        decorationBox = { inner ->
                            if (inputText.isEmpty()) {
                                Text(
                                    text = "메시지 입력... (Enter 전송)",
                                    style = TextStyle(
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    ),
                                )
                            }
                            inner()
                        },
                    )
                }
                Spacer(modifier = Modifier.size(4.dp))
                IconButton(
                    onClick = { sendMessage() },
                    enabled = inputText.isNotBlank() && !isLoading,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "전송",
                        modifier = Modifier.size(18.dp),
                        tint = if (inputText.isNotBlank() && !isLoading)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

private val codeBlockRegex = Regex("```(?:\\w*\\n)?([\\s\\S]*?)```")

@Composable
private fun ChatMessageBubble(message: ChatMessage, onApplyToNote: (String) -> Unit) {
    val isUser = message.role == ChatMessage.Role.USER
    val codeBlock = remember(message.content) {
        if (isUser) null else codeBlockRegex.find(message.content)?.groupValues?.get(1)?.trim()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        ) {
            if (isUser) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 4.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                    modifier = Modifier.widthIn(max = 260.dp),
                ) {
                    SelectionContainer {
                        Text(
                            text = message.content,
                            style = TextStyle(
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(0.95f),
                ) {
                    SelectionContainer {
                        if (message.content.isEmpty()) {
                            Text(
                                text = "...",
                                style = TextStyle(fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        } else {
                            com.mikepenz.markdown.m3.Markdown(
                                content = message.content,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
        if (codeBlock != null && codeBlock.isNotBlank()) {
            OutlinedButton(
                onClick = { onApplyToNote(codeBlock) },
                modifier = Modifier.padding(top = 4.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text("노트에 적용", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
