package com.back.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.back.data.Category
import com.back.ui.theme.LocalMemoPalette

@Composable
fun Sidebar(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    viewTrash: Boolean = false,
    trashCount: Int = 0,
    onViewTrash: () -> Unit = {},
    onEmptyTrash: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalMemoPalette.current
    var addingCategory by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    Column(
        modifier = modifier
            .width(200.dp)
            .fillMaxHeight()
            .background(palette.sidebar),
    ) {
        // ── Header ────────────────────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "카테고리",
                color = palette.mutedText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp,
                ),
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { addingCategory = true; newCategoryName = "" },
                modifier = Modifier.size(24.dp),
            ) {
                Icon(Icons.Outlined.Add, "카테고리 추가", Modifier.size(14.dp), tint = palette.mutedText)
            }
        }
        Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))

        // ── "모든 메모" item ──────────────────────────────────────────
        CategoryItem(
            label = "모든 메모",
            selected = selectedCategoryId == null,
            onClick = { onSelectCategory(null) },
        )

        // ── Category list ─────────────────────────────────────────────
        categories.forEach { cat ->
            CategoryItemWithDelete(
                label = cat.name,
                selected = selectedCategoryId == cat.id,
                onClick = { onSelectCategory(cat.id) },
                onDelete = { onDeleteCategory(cat.id) },
            )
        }

        // ── Inline add category input ─────────────────────────────────
        if (addingCategory) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            when {
                                event.key == Key.Enter && event.type == KeyEventType.KeyDown -> {
                                    if (newCategoryName.isNotBlank()) onAddCategory(newCategoryName.trim())
                                    addingCategory = false
                                    true
                                }
                                event.key == Key.Escape && event.type == KeyEventType.KeyDown -> {
                                    addingCategory = false
                                    true
                                }
                                else -> false
                            }
                        },
                    textStyle = TextStyle(
                        color = palette.onSurface,
                        fontSize = 13.sp,
                    ),
                    cursorBrush = SolidColor(palette.onSurface),
                    singleLine = true,
                    decorationBox = { inner ->
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(palette.editor)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            if (newCategoryName.isEmpty()) {
                                Text("카테고리 이름", color = palette.mutedText, fontSize = 13.sp)
                            }
                            inner()
                        }
                    },
                )
            }
            androidx.compose.runtime.LaunchedEffect(Unit) { focusRequester.requestFocus() }
        }

        Spacer(Modifier.weight(1f))

        // ── Trash ─────────────────────────────────────────────────────
        Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (viewTrash) palette.accent.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
                .clickable { onViewTrash() }
                .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BadgedBox(
                badge = {
                    if (trashCount > 0) {
                        Badge(
                            containerColor = palette.mutedText.copy(alpha = 0.4f),
                        ) {
                            Text(
                                trashCount.toString(),
                                color = palette.onSurface,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Delete, "휴지통",
                        Modifier.size(14.dp),
                        tint = if (viewTrash) palette.accent else palette.mutedText,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "휴지통",
                        color = if (viewTrash) palette.accent else palette.onSurface,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (viewTrash) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }

    }
}

@Composable
private fun CategoryItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalMemoPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) palette.accent.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            label,
            color = if (selected) palette.accent else palette.onSurface,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
        )
    }
}

@Composable
private fun CategoryItemWithDelete(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalMemoPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) palette.accent.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent)
            .clickable { onClick() }
            .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = if (selected) palette.accent else palette.onSurface,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDelete, modifier = Modifier.size(20.dp)) {
            Icon(Icons.Outlined.DeleteOutline, "삭제", Modifier.size(13.dp), tint = palette.mutedText)
        }
    }
}
