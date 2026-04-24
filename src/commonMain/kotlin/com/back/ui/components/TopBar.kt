package com.back.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BorderColor
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatStrikethrough
import androidx.compose.material.icons.outlined.FormatUnderlined
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.back.ui.theme.LocalMemoPalette
import com.back.ui.theme.ThemeState

private val textColors = listOf(
    Color(0xFF1D1D1F) to "검정",
    Color(0xFFFF3B30) to "빨강",
    Color(0xFF007AFF) to "파랑",
    Color(0xFF34C759) to "초록",
    Color(0xFFFFD60A) to "노랑",
)

private val highlightColors = listOf(
    Color(0xFFFFFF00).copy(alpha = 0.65f) to "노랑",
    Color(0xFF90EE90).copy(alpha = 0.65f) to "연두",
    Color(0xFFFF69B4).copy(alpha = 0.55f) to "분홍",
)

@Composable
fun TopBar(
    themeState: ThemeState,
    folderOpen: Boolean,
    onToggleFolder: () -> Unit,
    noteListOpen: Boolean,
    onToggleNoteList: () -> Unit,
    onNewNote: () -> Unit,
    // Text color / highlight
    pendingColor: Color?,
    onApplyColor: (Color?) -> Unit,
    pendingHighlight: Color?,
    onApplyHighlight: (Color?) -> Unit,
    // Format toggles
    isBoldActive: Boolean,
    onApplyBold: () -> Unit,
    isItalicActive: Boolean,
    onApplyItalic: () -> Unit,
    isUnderlineActive: Boolean,
    onApplyUnderline: () -> Unit,
    isStrikethroughActive: Boolean,
    onApplyStrikethrough: () -> Unit,
    // Recording & attachment
    isRecording: Boolean = false,
    onToggleRecording: () -> Unit = {},
    onAttachFile: () -> Unit = {},
    // Insert helpers
    onInsertTimestamp: () -> Unit = {},
    onInsertLocation: () -> Unit = {},
    // Note lock
    isCurrentNoteLocked: Boolean = false,
    onToggleLock: () -> Unit = {},
    // Print
    onPrint: () -> Unit = {},
    // Minimap
    minimapOpen: Boolean = true,
    onToggleMinimap: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalMemoPalette.current
    var showColorPicker by remember { mutableStateOf(false) }
    var showHighlightPicker by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(palette.statusBar)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // ── Panel toggles ──────────────────────────────────────────────
        ToolIconButton(Icons.Outlined.FolderOpen, folderOpen, onToggleFolder, "카테고리 패널")
        Spacer(Modifier.width(2.dp))
        ToolIconButton(Icons.AutoMirrored.Outlined.StickyNote2, noteListOpen, onToggleNoteList, "메모 목록")
        Spacer(Modifier.width(12.dp))
        Text(
            "Memo",
            color = palette.onSurface,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        )

        Spacer(Modifier.weight(1f))

        // ── Format buttons: B I U S ────────────────────────────────────
        FormatIconButton(Icons.Outlined.FormatBold,          isBoldActive,          onApplyBold,          "굵게 (⌘B)")
        Spacer(Modifier.width(1.dp))
        FormatIconButton(Icons.Outlined.FormatItalic,        isItalicActive,        onApplyItalic,        "이탤릭 (⌘I)")
        Spacer(Modifier.width(1.dp))
        FormatIconButton(Icons.Outlined.FormatUnderlined,    isUnderlineActive,     onApplyUnderline,     "밑줄 (⌘U)")
        Spacer(Modifier.width(1.dp))
        FormatIconButton(Icons.Outlined.FormatStrikethrough, isStrikethroughActive, onApplyStrikethrough, "취소선 (⇧⌘S)")
        Spacer(Modifier.width(6.dp))

        // ── Text color picker ──────────────────────────────────────────
        Box {
            Box(
                Modifier
                    .size(32.dp)
                    .focusProperties { canFocus = false }
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showColorPicker = !showColorPicker; showHighlightPicker = false }
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Edit, "글자색", Modifier.size(18.dp),
                    tint = pendingColor ?: palette.onSurface,
                )
            }
            DropdownMenu(
                expanded = showColorPicker,
                onDismissRequest = { showColorPicker = false },
                modifier = Modifier.focusProperties { canFocus = false },
            ) {
                ColorPickerRow(
                    colors = textColors,
                    activeColor = pendingColor,
                    onSelect = { onApplyColor(it); showColorPicker = false },
                )
            }
        }

        Spacer(Modifier.width(2.dp))

        // ── Highlight picker ───────────────────────────────────────────
        Box {
            Box(
                Modifier
                    .size(32.dp)
                    .focusProperties { canFocus = false }
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showHighlightPicker = !showHighlightPicker; showColorPicker = false }
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.BorderColor, "하이라이트", Modifier.size(18.dp),
                    tint = pendingHighlight?.copy(alpha = 1f) ?: palette.onSurface,
                )
            }
            DropdownMenu(
                expanded = showHighlightPicker,
                onDismissRequest = { showHighlightPicker = false },
                modifier = Modifier.focusProperties { canFocus = false },
            ) {
                ColorPickerRow(
                    colors = highlightColors,
                    activeColor = pendingHighlight,
                    onSelect = { onApplyHighlight(it); showHighlightPicker = false },
                    showBackground = true,
                )
            }
        }

        Spacer(Modifier.width(4.dp))
        // ── Attach file ────────────────────────────────────────────────
        ToolIconButton(Icons.Outlined.AttachFile, true, onAttachFile, "파일 첨부")
        Spacer(Modifier.width(2.dp))
        // ── Record toggle ─────────────────────────────────────────────
        RecordButton(isRecording, onToggleRecording)
        Spacer(Modifier.width(6.dp))
        // ── Timestamp & location ───────────────────────────────────────
        ToolIconButton(Icons.Outlined.Schedule,   true, onInsertTimestamp, "타임스탬프 삽입 (⌘T)")
        Spacer(Modifier.width(2.dp))
        ToolIconButton(Icons.Outlined.LocationOn, true, onInsertLocation,  "현재 위치 삽입 (⌘P)")
        Spacer(Modifier.width(6.dp))
        // ── Lock / Print / Minimap ─────────────────────────────────────
        ToolIconButton(
            if (isCurrentNoteLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
            true, onToggleLock,
            if (isCurrentNoteLocked) "잠금 해제" else "메모 잠금",
        )
        Spacer(Modifier.width(2.dp))
        ToolIconButton(Icons.Outlined.Print, true, onPrint, "프린트")
        Spacer(Modifier.width(2.dp))
        ToolIconButton(Icons.Outlined.Map, minimapOpen, onToggleMinimap, "미니맵 토글")
        Spacer(Modifier.width(4.dp))
        ToolIconButton(Icons.Outlined.Add, true, onNewNote, "새 메모")
        Spacer(Modifier.width(2.dp))
        ToolIconButton(
            if (themeState.isDark) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
            true,
            { themeState.toggle() },
            "테마 전환",
        )
    }
}

@Composable
private fun ColorPickerRow(
    colors: List<Pair<Color, String>>,
    activeColor: Color?,
    onSelect: (Color?) -> Unit,
    showBackground: Boolean = false,
) {
    val palette = LocalMemoPalette.current
    Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { (color, _) ->
                val isActive = activeColor == color
                Box(
                    Modifier
                        .size(28.dp)
                        .focusProperties { canFocus = false }
                        .clip(CircleShape)
                        .background(if (showBackground) color else palette.editor)
                        .border(
                            width = if (isActive) 2.dp else 1.dp,
                            color = if (isActive) palette.accent else palette.border,
                            shape = CircleShape,
                        )
                        .clickable { onSelect(color) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (!showBackground) {
                        Box(Modifier.size(16.dp).clip(CircleShape).background(color))
                    }
                }
            }
            Box(
                Modifier
                    .size(28.dp)
                    .focusProperties { canFocus = false }
                    .clip(CircleShape)
                    .background(palette.editor)
                    .border(1.dp, palette.border, CircleShape)
                    .clickable { onSelect(null) },
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = palette.mutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun FormatIconButton(
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    description: String,
) {
    val palette = LocalMemoPalette.current
    Box(
        Modifier
            .size(30.dp)
            .focusProperties { canFocus = false }
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) palette.accent.copy(alpha = 0.15f) else Color.Transparent)
            .clickable { onClick() }
            .padding(5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon, description, Modifier.size(18.dp),
            tint = if (active) palette.accent else palette.onSurface,
        )
    }
}

@Composable
private fun RecordButton(isRecording: Boolean, onClick: () -> Unit) {
    val palette = LocalMemoPalette.current
    val recColor = Color(0xFFFF3B30)

    val pulse by rememberInfiniteTransition(label = "rec").animateFloat(
        initialValue = 1f, targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Box(
        Modifier
            .size(30.dp)
            .focusProperties { canFocus = false }
            .clip(RoundedCornerShape(6.dp))
            .background(if (isRecording) recColor.copy(alpha = pulse * 0.25f) else Color.Transparent)
            .clickable { onClick() }
            .padding(5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (isRecording) Icons.Outlined.Stop else Icons.Outlined.Mic,
            if (isRecording) "녹음 중지 (⌘R)" else "녹음 시작 (⌘R)",
            Modifier.size(18.dp),
            tint = if (isRecording) recColor else palette.onSurface,
        )
    }
}

@Composable
private fun ToolIconButton(
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    description: String,
) {
    val palette = LocalMemoPalette.current
    IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
        Icon(
            icon, description, Modifier.size(18.dp),
            tint = if (active) palette.onSurface else palette.mutedText,
        )
    }
}
