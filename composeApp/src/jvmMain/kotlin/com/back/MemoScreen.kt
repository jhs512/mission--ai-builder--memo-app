package com.back

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class Memo(
    val id: Int,
    val title: String,
    val content: String,
    val textColor: Color,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
)

data class MemoColor(
    val label: String,
    val value: Color,
)

val memoColors = listOf(
    MemoColor("Black", Color(0xFF111827)),
    MemoColor("Blue", Color(0xFF2563EB)),
    MemoColor("Green", Color(0xFF059669)),
    MemoColor("Orange", Color(0xFFEA580C)),
    MemoColor("Pink", Color(0xFFDB2777)),
)

private val memoDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
private val appBackground = Color(0xFFF3F7FC)
private val sidePanelColor = Color(0xFFD7E2F0)
private val sidePanelAccent = Color(0xFF6E84A3)
private val emptyPanelColor = Color(0xFFEAF0F7)
private val editorSurface = Color(0xFFFCFDFE)
private val rowSurface = Color(0xFFF8FAFD)
private val selectedRowSurface = Color(0xFFE7EEF8)
private val textPrimary = Color(0xFF223548)
private val textSecondary = Color(0xFF61758A)

@Composable
fun MemoScreen() {
    val memos = remember { mutableStateListOf<Memo>() }
    var isEditorOpen by remember { mutableStateOf(false) }
    var selectedMemoId by remember { mutableStateOf<Int?>(null) }
    var memoTitle by remember { mutableStateOf("") }
    var memoText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(memoColors.first()) }
    var nextMemoId by remember { mutableStateOf(1) }
    var memoPendingDelete by remember { mutableStateOf<Memo?>(null) }

    fun openNewMemo() {
        isEditorOpen = true
        selectedMemoId = null
        memoTitle = ""
        memoText = ""
        selectedColor = memoColors.first()
    }

    fun openExistingMemo(memo: Memo) {
        isEditorOpen = true
        selectedMemoId = memo.id
        memoTitle = memo.title
        memoText = memo.content
        selectedColor = memoColors.firstOrNull { it.value == memo.textColor } ?: memoColors.first()
    }

    fun saveMemo() {
        val trimmedTitle = memoTitle.trim()
        val trimmed = memoText.trim()
        if (trimmedTitle.isEmpty() && trimmed.isEmpty()) return

        val now = LocalDateTime.now()
        val existingIndex = memos.indexOfFirst { it.id == selectedMemoId }

        if (existingIndex >= 0) {
            val currentMemo = memos[existingIndex]
            val updatedMemo = currentMemo.copy(
                title = trimmedTitle.ifEmpty { "Untitled memo" },
                content = trimmed,
                textColor = selectedColor.value,
                updatedAt = now,
            )
            memos.removeAt(existingIndex)
            memos.add(0, updatedMemo)
            selectedMemoId = updatedMemo.id
            memoTitle = updatedMemo.title
            memoText = updatedMemo.content
        } else {
            val newMemo = Memo(
                id = nextMemoId++,
                title = trimmedTitle.ifEmpty { "Untitled memo" },
                content = trimmed,
                textColor = selectedColor.value,
                createdAt = now,
                updatedAt = now,
            )
            memos.add(0, newMemo)
            selectedMemoId = newMemo.id
            memoTitle = newMemo.title
            memoText = newMemo.content
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(appBackground)
            .safeContentPadding()
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Card(
            modifier = Modifier
                .width(340.dp)
                .fillMaxHeight(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = sidePanelColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Saved memos",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                )
                Text(
                    text = "${memos.size} memo${if (memos.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondary,
                )
                NewMemoCard(onClick = { openNewMemo() })

                if (memos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(emptyPanelColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Saved memos appear here.",
                            color = textSecondary,
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(memos, key = { it.id }) { memo ->
                            MemoListItem(
                                memo = memo,
                                selected = memo.id == selectedMemoId,
                                onOpenClick = { openExistingMemo(memo) },
                                onRequestDelete = { memoPendingDelete = memo },
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = editorSurface),
        ) {
            if (isEditorOpen) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    ) {
                        OutlinedButton(onClick = { isEditorOpen = false }) {
                            Text("Close")
                        }
                        OutlinedButton(
                            onClick = {
                                selectedMemoId = null
                                memoTitle = ""
                                memoText = ""
                                selectedColor = memoColors.first()
                            }
                        ) {
                            Text("Clear")
                        }
                    }

                    Text(
                        text = if (selectedMemoId == null) "Create Memo" else "Edit Memo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary,
                    )
                    EditorToolbar(
                        colors = memoColors,
                        selectedColor = selectedColor,
                        onColorSelected = { selectedColor = it },
                    )

                    MemoEditor(
                        memoTitle = memoTitle,
                        memoText = memoText,
                        textColor = selectedColor.value,
                        onTitleChange = { memoTitle = it },
                        onMemoChange = { memoText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(500.dp),
                    )

                    Button(
                        onClick = { saveMemo() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(if (selectedMemoId == null) "Save Memo" else "Update Memo")
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                }
            }
        }
    }

    memoPendingDelete?.let { memoToDelete ->
        AlertDialog(
            onDismissRequest = { memoPendingDelete = null },
            title = { Text("Delete Memo") },
            text = { Text("Delete \"${memoToDelete.title}\" from the saved memo list?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        memos.removeAll { it.id == memoToDelete.id }
                        if (selectedMemoId == memoToDelete.id) {
                            selectedMemoId = null
                            memoTitle = ""
                            memoText = ""
                            selectedColor = memoColors.first()
                            isEditorOpen = false
                        }
                        memoPendingDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { memoPendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun NewMemoCard(
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = sidePanelAccent),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "New Memo",
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun MemoListItem(
    memo: Memo,
    selected: Boolean,
    onOpenClick: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) sidePanelAccent else Color(0xFFBCC9DA),
                shape = RoundedCornerShape(18.dp),
            )
            .onPointerEvent(PointerEventType.Press) { event ->
                if (event.buttons.isSecondaryPressed) {
                    onRequestDelete()
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (selected) selectedRowSurface else rowSurface)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 14.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(memo.textColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = memo.title,
                    color = textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = memo.content,
                    color = memo.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                )
                Text(
                    text = "Created ${memo.createdAt.format(memoDateFormatter)} • Updated ${memo.updatedAt.format(memoDateFormatter)}",
                    color = textSecondary,
                    fontSize = 12.sp,
                )
            }
            OutlinedButton(
                onClick = onOpenClick,
                modifier = Modifier.padding(end = 14.dp),
            ) {
                Text("Open")
            }
        }
    }
}
