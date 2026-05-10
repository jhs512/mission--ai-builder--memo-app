package com.memo.app.ui.editor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.verticalScroll
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memo.app.ui.model.EditorMode

@Composable
fun EditorPane(
    filePath: String?,
    content: String,
    mode: EditorMode,
    onToggleEdit: () -> Unit,
    onContentChange: (String) -> Unit = {},
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (filePath == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "파일을 선택하세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    var localContent by remember(filePath) { mutableStateOf(content) }

    // 외부에서 content가 변경된 경우(AI 적용 등)에만 localContent를 갱신
    LaunchedEffect(content) {
        if (content != localContent) localContent = content
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = filePath.substringAfterLast("/"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = when (mode) {
                    EditorMode.PREVIEW -> "미리보기"
                    EditorMode.EDIT -> "편집"
                    EditorMode.SPLIT -> "분할"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            )
            IconButton(
                onClick = {
                    if (mode == EditorMode.EDIT || mode == EditorMode.SPLIT) onSave(localContent)
                    onToggleEdit()
                },
            ) {
                Icon(
                    imageVector = when (mode) {
                        EditorMode.PREVIEW -> Icons.Default.Edit
                        EditorMode.EDIT -> Icons.Default.VerticalSplit
                        EditorMode.SPLIT -> Icons.Default.Visibility
                    },
                    contentDescription = when (mode) {
                        EditorMode.PREVIEW -> "편집 모드로 전환"
                        EditorMode.EDIT -> "분할 보기로 전환"
                        EditorMode.SPLIT -> "미리보기로 전환"
                    },
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider()
        val editorTextStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
        val editPadding = Modifier.padding(horizontal = 32.dp, vertical = 24.dp)
        when (mode) {
            EditorMode.PREVIEW -> MarkdownPreview(
                content = localContent,
                modifier = Modifier.fillMaxSize(),
            )
            EditorMode.EDIT -> BasicTextField(
                value = localContent,
                onValueChange = {
                    localContent = it
                    onContentChange(it)
                },
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .then(editPadding),
                textStyle = editorTextStyle,
            )
            EditorMode.SPLIT -> {
                val editScrollState = rememberScrollState()
                val previewScrollState = rememberScrollState()
                LaunchedEffect(editScrollState.value) {
                    if (editScrollState.maxValue > 0 && previewScrollState.maxValue > 0) {
                        val fraction = editScrollState.value.toFloat() / editScrollState.maxValue
                        previewScrollState.scrollTo((fraction * previewScrollState.maxValue).roundToInt())
                    }
                }
                Row(modifier = Modifier.fillMaxSize()) {
                    BasicTextField(
                        value = localContent,
                        onValueChange = {
                            localContent = it
                            onContentChange(it)
                        },
                        modifier = Modifier.weight(1f).fillMaxSize()
                            .verticalScroll(editScrollState)
                            .then(editPadding),
                        textStyle = editorTextStyle,
                    )
                    VerticalDivider()
                    MarkdownPreview(
                        content = localContent,
                        scrollState = previewScrollState,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
            }
        }
    }
}
