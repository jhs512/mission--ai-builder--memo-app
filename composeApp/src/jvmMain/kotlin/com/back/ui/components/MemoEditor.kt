package com.back.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.back.ui.theme.AppColors
import com.back.viewmodel.MemoViewModel

@Composable
fun MemoEditor(vm: MemoViewModel, modifier: Modifier = Modifier) {
    val memo = vm.selectedMemo
    val colors = MaterialTheme.colorScheme

    if (memo == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("✏️", fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text("메모를 선택하거나 새로 만드세요",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant)
            }
        }
        return
    }

    var titleValue by remember(memo.id) { mutableStateOf(memo.title) }
    var contentValue by remember(memo.id) { mutableStateOf(TextFieldValue(memo.content)) }
    var showTagModal by remember { mutableStateOf(false) }
    var showBgPicker by remember { mutableStateOf(false) }

    val bgColor = Color(memo.backgroundColor)
    val textColor = adaptTextColor(bgColor, colors.onSurface)
    val mutedColor = textColor.copy(alpha = 0.3f)

    // 라이브 마크다운 변환
    val mdTransform = remember(textColor, colors.primary, memo.fontSize) {
        MarkdownTransformation(textColor, colors.primary, memo.fontSize.toFloat())
    }

    fun save(t: String = titleValue, c: String = contentValue.text) {
        vm.updateMemo(memo.copy(title = t, content = c))
    }

    Column(modifier = modifier.fillMaxSize().background(bgColor)) {

        // 포매팅 툴바
        FormattingToolbar(
            textValue = contentValue,
            onTextChange = { contentValue = it; save(c = it.text) },
            fontSize = memo.fontSize,
            onFontSizeChange = { vm.updateMemo(memo.copy(fontSize = it)) }
        )

        HorizontalDivider(color = colors.outline.copy(alpha = 0.22f))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 36.dp, vertical = 24.dp)
        ) {

            // ① 제목 + 태그 버튼 + 배경색
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 제목 입력
                BasicTextField(
                    value = titleValue,
                    onValueChange = { titleValue = it; save(t = it) },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = (memo.fontSize + 10).sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    ),
                    cursorBrush = SolidColor(colors.primary),
                    modifier = Modifier.weight(1f),
                    decorationBox = @Composable { inner ->
                        Box {
                            if (titleValue.isEmpty()) Text("제목",
                                style = TextStyle(fontSize = (memo.fontSize + 10).sp, fontWeight = FontWeight.Bold, color = mutedColor))
                            inner()
                        }
                    }
                )

                Spacer(Modifier.width(10.dp))

                // 태그 버튼
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.secondaryContainer,
                    modifier = Modifier.clickable { showTagModal = true }.height(26.dp)
                ) {
                    Box(Modifier.padding(horizontal = 9.dp), contentAlignment = Alignment.Center) {
                        Text("태그", style = MaterialTheme.typography.labelSmall, color = colors.onSecondaryContainer)
                    }
                }

                Spacer(Modifier.width(6.dp))

                // 배경색 버튼
                Box {
                    Box(
                        modifier = Modifier.size(18.dp)
                            .background(bgColor, RoundedCornerShape(50.dp))
                            .border(1.5.dp, colors.outline.copy(alpha = 0.6f), RoundedCornerShape(50.dp))
                            .clickable { showBgPicker = !showBgPicker }
                    )
                    if (showBgPicker) {
                        BgColorPicker(
                            current = memo.backgroundColor,
                            onSelect = { vm.updateMemo(memo.copy(backgroundColor = it)); showBgPicker = false },
                            onDismiss = { showBgPicker = false }
                        )
                    }
                }
            }

            // ② 태그 칩 표시 (있을 때만)
            if (memo.tags.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    memo.tags.forEach { tag ->
                        val tagColor = Color(memo.tagColors[tag] ?: 0xFF007AFF)
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = tagColor.copy(alpha = 0.13f),
                            border = BorderStroke(1.dp, tagColor.copy(alpha = 0.35f))
                        ) {
                            Text(
                                "#$tag",
                                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
                                color = tagColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = textColor.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))

            // ③ 본문 — 라이브 마크다운
            BasicTextField(
                value = contentValue,
                onValueChange = { contentValue = it; save(c = it.text) },
                textStyle = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = memo.fontSize.sp,
                    color = textColor,
                    lineHeight = memo.fontSize.sp * 1.8f
                ),
                visualTransformation = mdTransform,
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 400.dp),
                decorationBox = @Composable { inner ->
                    Box {
                        if (contentValue.text.isEmpty()) {
                            Text(
                                "메모를 입력하세요...",
                                style = TextStyle(
                                    fontSize = memo.fontSize.sp,
                                    color = mutedColor,
                                    lineHeight = memo.fontSize.sp * 1.8f
                                )
                            )
                        }
                        inner()
                    }
                }
            )
        }
    }

    // 태그 모달
    if (showTagModal) {
        TagModal(
            memo = memo,
            onDismiss = { showTagModal = false },
            onUpdate = { vm.updateMemo(it) }
        )
    }
}

// 배경색 피커
@Composable
private fun BgColorPicker(current: Long, onSelect: (Long) -> Unit, onDismiss: () -> Unit) {
    Popup(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(12.dp), shadowElevation = 10.dp, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("배경색", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppColors.MemoBackgrounds.take(5).forEach { (v, _) -> ColorDot(v, v == current) { onSelect(v) } }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppColors.MemoBackgrounds.drop(5).forEach { (v, _) -> ColorDot(v, v == current) { onSelect(v) } }
                }
            }
        }
    }
}

@Composable
private fun ColorDot(colorVal: Long, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.size(24.dp)
            .background(Color(colorVal), RoundedCornerShape(50.dp))
            .border(if (selected) 2.dp else 1.dp,
                if (selected) colors.primary else colors.outline.copy(alpha = 0.4f),
                RoundedCornerShape(50.dp))
            .clickable { onClick() }
    )
}

private fun adaptTextColor(bg: Color, default: Color): Color {
    val lum = 0.299f * bg.red + 0.587f * bg.green + 0.114f * bg.blue
    return if (lum < 0.4f) Color(0xFFF2F2F7) else default
}
