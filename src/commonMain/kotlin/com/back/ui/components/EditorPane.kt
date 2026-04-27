package com.back.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.back.data.Category
import com.back.ui.theme.LocalMemoPalette
import com.back.ui.theme.RichTextState

@Composable
fun EditorPane(
    richState: RichTextState,
    categories: List<Category>,
    noteCategoryId: Long?,
    onCategoryChange: (Long?) -> Unit,
    noteId: Long? = null,
    onToggleRecording: () -> Unit = {},
    onInsertTimestamp: () -> Unit = {},
    onInsertLocation: () -> Unit = {},
    renderAttachment: @Composable (filename: String, onRemove: () -> Unit) -> Unit = { _, _ -> },
    urlPreviews: List<OGData> = emptyList(),
    onDismissUrlPreview: (String) -> Unit = {},
    onOpenUrl: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalMemoPalette.current
    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()

    // Re-request focus whenever the selected note changes so editor shortcuts
    // work again after clicking a note in the list (which gives focus to NoteList).
    LaunchedEffect(noteId) { focusRequester.requestFocus() }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(palette.editor),
    ) {
        // ── Category selector ─────────────────────────────────────────
        CategorySelectorRow(
            categories = categories,
            selectedId = noteCategoryId,
            onSelect = onCategoryChange,
        )
        Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))

        // ── Attachment strip ──────────────────────────────────────────
        if (richState.attachments.isNotEmpty()) {
            val hScroll = rememberScrollState()
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScroll)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                richState.attachments.forEach { filename ->
                    renderAttachment(filename) { richState.removeAttachment(filename) }
                }
            }
            Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))
        }

        // ── URL preview strip ─────────────────────────────────────────
        if (urlPreviews.isNotEmpty()) {
            val hScroll2 = rememberScrollState()
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScroll2)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                urlPreviews.forEach { og ->
                    UrlPreviewCard(
                        data = og,
                        onDismiss = { onDismissUrlPreview(og.url) },
                        onOpen = { onOpenUrl(og.url) },
                    )
                }
            }
            Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))
        }

        // ── Text editor ───────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 28.dp),
        ) {
            BasicTextField(
                value = richState.fieldValue,
                onValueChange = { richState.onValueChange(it) },
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .focusRequester(focusRequester)
                    .onFocusChanged { richState.onEditorFocusChanged(it.isFocused) }
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.isMetaPressed) when {
                            event.key == Key.A && !event.isShiftPressed -> { richState.selectAll(); true }
                            event.key == Key.B && !event.isShiftPressed -> { richState.applyBold(); true }
                            event.key == Key.I && !event.isShiftPressed -> { richState.applyItalic(); true }
                            event.key == Key.U && !event.isShiftPressed -> { richState.applyUnderline(); true }
                            event.key == Key.S && event.isShiftPressed  -> { richState.applyStrikethrough(); true }
                            event.key == Key.R && !event.isShiftPressed -> { onToggleRecording(); true }
                            event.key == Key.T && !event.isShiftPressed -> { onInsertTimestamp(); true }
                            event.key == Key.P && !event.isShiftPressed -> { onInsertLocation(); true }
                            else -> false
                        } else false
                    },
                cursorBrush = SolidColor(palette.onSurface),
                textStyle = TextStyle(
                    color = palette.onSurface,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                ),
            )
        }
    }
}

@Composable
private fun CategorySelectorRow(
    categories: List<Category>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit,
) {
    val palette = LocalMemoPalette.current
    var expanded by remember { mutableStateOf(false) }
    val selectedCategory = categories.find { it.id == selectedId }

    Box {
        Row(
            Modifier
                .clickable { expanded = true }
                .padding(horizontal = 40.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Outlined.Label, null, Modifier.size(12.dp), tint = palette.mutedText)
            Spacer(Modifier.width(5.dp))
            Text(
                selectedCategory?.name ?: "카테고리 없음",
                color = palette.mutedText,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.width(2.dp))
            Icon(Icons.Outlined.KeyboardArrowDown, null, Modifier.size(12.dp), tint = palette.mutedText)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("카테고리 없음", style = MaterialTheme.typography.bodySmall) },
                onClick = { onSelect(null); expanded = false },
            )
            categories.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat.name, style = MaterialTheme.typography.bodySmall) },
                    onClick = { onSelect(cat.id); expanded = false },
                )
            }
        }
    }
}
