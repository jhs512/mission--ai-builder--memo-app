package com.back.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RestoreFromTrash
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.back.data.Note
import com.back.data.formatTimestamp
import com.back.ui.theme.LocalMemoPalette

@Composable
fun NoteList(
    notes: List<Note>,
    selectedId: Long?,
    onSelect: (Note) -> Unit,
    onDelete: (Long) -> Unit,
    isTrashView: Boolean = false,
    onRestore: ((Long) -> Unit)? = null,
    onEmptyTrash: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalMemoPalette.current
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = modifier
            .width(260.dp)
            .fillMaxHeight()
            .background(palette.noteList),
    ) {
        // Header
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when {
                    isTrashView -> if (notes.isEmpty()) "휴지통" else "휴지통 ${notes.size}"
                    notes.isEmpty() -> "메모"
                    else -> "메모 ${notes.size}"
                },
                color = palette.mutedText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                ),
                modifier = Modifier.weight(1f),
            )
            if (isTrashView && notes.isNotEmpty() && onEmptyTrash != null) {
                androidx.compose.material3.TextButton(
                    onClick = onEmptyTrash,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        "비우기",
                        color = palette.mutedText,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
        Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))

        if (notes.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().weight(1f).padding(24.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                Text(
                    text = if (isTrashView) "휴지통이 비어 있습니다" else "아직 메모가 없습니다\n+ 버튼으로 새 메모를 만들어보세요",
                    color = palette.mutedText,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 20.sp,
                )
            }
        } else {
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown &&
                            (event.key == Key.Backspace || event.key == Key.Delete) &&
                            selectedId != null
                        ) {
                            onDelete(selectedId)
                            true
                        } else false
                    },
            ) {
                items(notes, key = { it.id }) { note ->
                    NoteItem(
                        note = note,
                        selected = note.id == selectedId,
                        isTrashView = isTrashView,
                        onClick = {
                            focusRequester.requestFocus()
                            onSelect(note)
                        },
                        onDelete = { onDelete(note.id) },
                        onRestore = onRestore?.let { { it(note.id) } },
                    )
                }
            }
        }
    }

}

@Composable
private fun NoteItem(
    note: Note,
    selected: Boolean,
    isTrashView: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRestore: (() -> Unit)?,
) {
    val palette = LocalMemoPalette.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    selected -> palette.accent.copy(alpha = 0.12f)
                    else -> androidx.compose.ui.graphics.Color.Transparent
                }
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isLocked) {
                        Icon(
                            Icons.Outlined.Lock, "잠금",
                            Modifier.size(10.dp), tint = palette.accent,
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        text = if (note.isLocked) "잠긴 메모" else note.title,
                        color = if (selected) palette.accent else palette.onSurface,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val preview = note.content.lines()
                    .firstOrNull { it.isNotBlank() && it != note.title }
                    ?.take(60) ?: ""
                if (preview.isNotEmpty()) {
                    Text(
                        text = preview,
                        color = palette.mutedText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = formatTimestamp(note.updatedAt),
                    color = palette.mutedText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                )
            }
            Spacer(Modifier.width(4.dp))
            if (isTrashView && onRestore != null) {
                IconButton(onClick = onRestore, modifier = Modifier.size(20.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.RestoreFromTrash,
                        contentDescription = "복원",
                        tint = palette.mutedText,
                        modifier = Modifier.size(14.dp),
                    )
                }
            } else {
                IconButton(onClick = onDelete, modifier = Modifier.size(20.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "삭제",
                        tint = palette.mutedText,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
