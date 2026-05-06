package com.memo.app.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.memo.app.ui.model.EditorTab
import com.memo.app.ui.model.SplitDirection
import kotlin.math.roundToInt

@Composable
fun TabBar(
    tabs: List<EditorTab>,
    activeTabId: String?,
    onTabSelect: (String) -> Unit,
    onTabClose: (String) -> Unit,
    onTabReorder: (fromIndex: Int, toIndex: Int) -> Unit,
    onSplit: (SplitDirection) -> Unit,
    onCloseSplit: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .height(36.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .horizontalScroll(rememberScrollState()),
        ) {
            tabs.forEachIndexed { index, tab ->
                DraggableTabItem(
                    tab = tab,
                    index = index,
                    tabCount = tabs.size,
                    isActive = tab.id == activeTabId,
                    onSelect = { onTabSelect(tab.id) },
                    onClose = { onTabClose(tab.id) },
                    onReorder = { from, to -> onTabReorder(from, to) },
                )
            }
        }
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "패널 옵션",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("좌우 분할") },
                    onClick = {
                        menuExpanded = false
                        onSplit(SplitDirection.HORIZONTAL)
                    },
                )
                DropdownMenuItem(
                    text = { Text("상하 분할") },
                    onClick = {
                        menuExpanded = false
                        onSplit(SplitDirection.VERTICAL)
                    },
                )
                if (onCloseSplit != null) {
                    DropdownMenuItem(
                        text = { Text("분할 닫기") },
                        onClick = {
                            menuExpanded = false
                            onCloseSplit()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableTabItem(
    tab: EditorTab,
    index: Int,
    tabCount: Int,
    isActive: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onReorder: (Int, Int) -> Unit,
) {
    var dragOffsetX by remember { mutableStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val estimatedTabWidthPx = 140f

    val activeIndicatorColor = MaterialTheme.colorScheme.primary
    val bgColor = if (isActive) MaterialTheme.colorScheme.surface
                  else MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = Modifier
            .fillMaxHeight()
            .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
            .zIndex(if (isDragging) 1f else 0f)
            .background(bgColor)
            .drawBehind {
                if (isActive) {
                    drawLine(
                        color = activeIndicatorColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
            .pointerInput(tab.id, index, tabCount) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDragEnd = {
                        val steps = (dragOffsetX / estimatedTabWidthPx).roundToInt()
                        if (steps != 0) {
                            val newIndex = (index + steps).coerceIn(0, tabCount - 1)
                            onReorder(index, newIndex)
                        }
                        dragOffsetX = 0f
                        isDragging = false
                    },
                    onDragCancel = {
                        dragOffsetX = 0f
                        isDragging = false
                    },
                    onDrag = { _, dragAmount ->
                        dragOffsetX += dragAmount.x
                    },
                )
            }
            .clickable { if (!isDragging) onSelect() }
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (tab.isDirty) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
        Text(
            text = tab.title,
            style = MaterialTheme.typography.bodySmall,
            color = if (isActive) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(2.dp))
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(18.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "탭 닫기",
                modifier = Modifier.size(10.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
