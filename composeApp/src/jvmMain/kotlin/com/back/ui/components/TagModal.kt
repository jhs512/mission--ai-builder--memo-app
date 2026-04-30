package com.back.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.back.model.Memo

val TAG_COLOR_OPTIONS = listOf(
    0xFF007AFF.toLong(),  // 파란색
    0xFF34C759.toLong(),  // 초록색
    0xFFFF3B30.toLong(),  // 빨간색
    0xFFFF9500.toLong(),  // 주황색
    0xFFAF52DE.toLong(),  // 보라색
    0xFFFF2D55.toLong(),  // 분홍색
    0xFF5AC8FA.toLong(),  // 하늘색
    0xFFFFCC00.toLong(),  // 노란색
    0xFF636366.toLong(),  // 회색
)

@Composable
fun TagModal(
    memo: Memo,
    onDismiss: () -> Unit,
    onUpdate: (Memo) -> Unit
) {
    var localTags by remember { mutableStateOf(memo.tags) }
    var localColors by remember { mutableStateOf(memo.tagColors) }
    var tagInput by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.width(340.dp)
        ) {
            Column(Modifier.padding(20.dp)) {

                // 헤더
                Text("태그 설정", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Spacer(Modifier.height(16.dp))

                // 태그 목록
                if (localTags.isEmpty()) {
                    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text("태그가 없습니다", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        localTags.forEach { tag ->
                            val tagColor = Color(localColors[tag] ?: TAG_COLOR_OPTIONS[0])
                            TagEditRow(
                                tag = tag,
                                tagColor = tagColor,
                                onRemove = {
                                    localTags = localTags - tag
                                    localColors = localColors - tag
                                },
                                onColorSelect = { newColor ->
                                    localColors = localColors.toMutableMap().also { it[tag] = newColor }
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = colors.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))

                // 새 태그 추가
                Text("새 태그 추가", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BasicTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = colors.onSurface),
                        cursorBrush = SolidColor(colors.primary),
                        modifier = Modifier.weight(1f),
                        decorationBox = @Composable { inner ->
                            Box(
                                Modifier
                                    .background(colors.surfaceVariant, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                if (tagInput.isEmpty()) Text("태그명 입력...", style = TextStyle(fontSize = 13.sp, color = colors.onSurfaceVariant))
                                inner()
                            }
                        }
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.primary,
                        modifier = Modifier.clickable {
                            val trimmed = tagInput.trim()
                            if (trimmed.isNotEmpty() && !localTags.contains(trimmed)) {
                                localTags = localTags + trimmed
                                if (!localColors.containsKey(trimmed)) {
                                    localColors = localColors.toMutableMap().also {
                                        it[trimmed] = TAG_COLOR_OPTIONS[localTags.size % TAG_COLOR_OPTIONS.size]
                                    }
                                }
                                tagInput = ""
                            }
                        }
                    ) {
                        Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Text("추가", style = TextStyle(fontSize = 13.sp, color = Color.White))
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // 버튼
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) {
                        Text("취소", color = colors.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onUpdate(memo.copy(tags = localTags, tagColors = localColors)); onDismiss() },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("확인")
                    }
                }
            }
        }
    }
}

@Composable
private fun TagEditRow(
    tag: String,
    tagColor: Color,
    onRemove: () -> Unit,
    onColorSelect: (Long) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 태그 칩 미리보기
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = tagColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, tagColor.copy(alpha = 0.4f))
            ) {
                Text(
                    "#$tag",
                    style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                    color = tagColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            // 삭제 버튼
            Box(
                Modifier.size(22.dp).clip(CircleShape).background(colors.error.copy(alpha = 0.1f)).clickable { onRemove() },
                contentAlignment = Alignment.Center
            ) {
                Text("×", style = TextStyle(fontSize = 14.sp), color = colors.error)
            }
        }
        // 색상 선택
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            TAG_COLOR_OPTIONS.forEach { colorVal ->
                val c = Color(colorVal)
                val isSelected = tagColor == c
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(c)
                        .border(if (isSelected) 2.dp else 0.dp, if (isSelected) colors.onSurface else Color.Transparent, CircleShape)
                        .clickable { onColorSelect(colorVal) }
                )
            }
        }
    }
}
