package com.back.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.back.model.Memo
import com.back.viewmodel.MemoViewModel
import com.back.viewmodel.SortOrder
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun Sidebar(vm: MemoViewModel, onCollapse: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    var filterExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxHeight().background(colors.surfaceVariant)) {

        // 헤더
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("메모", style = MaterialTheme.typography.titleMedium, color = colors.onBackground, modifier = Modifier.weight(1f))
            SideBtn("+", tooltip = "새 메모") { vm.createMemo() }
            SideBtn("‹", tooltip = "접기")    { onCollapse() }
        }

        // 검색창
        BasicTextField(
            value = vm.searchQuery,
            onValueChange = { vm.searchQuery = it },
            singleLine = true,
            textStyle = TextStyle(fontSize = 13.sp, color = colors.onSurface),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            decorationBox = @Composable { inner ->
                Box(
                    Modifier.fillMaxWidth()
                        .background(colors.surface, RoundedCornerShape(8.dp))
                        .border(1.dp, colors.outline.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    if (vm.searchQuery.isEmpty()) {
                        Text("검색...", style = TextStyle(fontSize = 13.sp, color = colors.onSurfaceVariant))
                    }
                    inner()
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        // 정렬 + 필터 토글
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SortOrder.entries.forEach { order ->
                val sel = vm.sortOrder == order
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (sel) colors.primary else Color.Transparent,
                    modifier = Modifier.height(22.dp).clickable { vm.sortOrder = order }
                ) {
                    Box(Modifier.padding(horizontal = 7.dp), contentAlignment = Alignment.Center) {
                        Text(order.label,
                            style = TextStyle(fontSize = 11.sp, fontWeight = if (sel) FontWeight.Medium else FontWeight.Normal),
                            color = if (sel) Color.White else colors.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            // 필터 토글 ">" 버튼
            if (vm.allTags.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (filterExpanded) colors.primary.copy(alpha = 0.15f) else Color.Transparent,
                    modifier = Modifier.size(22.dp).clickable { filterExpanded = !filterExpanded }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            if (filterExpanded) "▾" else "›",
                            style = TextStyle(fontSize = 13.sp),
                            color = if (filterExpanded) colors.primary else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 태그 필터 칩 (토글)
        if (filterExpanded && vm.allTags.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TagFilterChip("전체", vm.selectedTag == null) { vm.selectedTag = null }
                vm.allTags.forEach { tag ->
                    TagFilterChip(tag, vm.selectedTag == tag) {
                        vm.selectedTag = if (vm.selectedTag == tag) null else tag
                    }
                }
            }
        }

        HorizontalDivider(color = colors.outline.copy(alpha = 0.4f), modifier = Modifier.padding(top = 6.dp))

        Text(
            "${vm.filteredMemos.size}개의 메모",
            style = TextStyle(fontSize = 11.sp),
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(vm.filteredMemos, key = { it.id }) { memo ->
                MemoListItem(
                    memo = memo,
                    isSelected = memo.id == vm.selectedMemoId,
                    onClick = { vm.selectMemo(memo.id) },
                    onDeleteConfirmed = { vm.deleteMemo(memo.id) }
                )
            }
        }
    }
}

@Composable
private fun MemoListItem(
    memo: Memo,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDeleteConfirmed: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var hovered by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    isSelected -> colors.secondaryContainer
                    hovered -> colors.secondaryContainer.copy(alpha = 0.45f)
                    else -> Color.Transparent
                }
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        hovered = when (ev.type) {
                            PointerEventType.Enter -> true
                            PointerEventType.Exit -> false
                            else -> hovered
                        }
                    }
                }
            }
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(end = if (hovered) 22.dp else 0.dp)) {

            // 제목
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier.size(8.dp)
                        .background(Color(memo.backgroundColor), CircleShape)
                        .border(0.5.dp, colors.outline.copy(alpha = 0.5f), CircleShape)
                )
                Text(
                    memo.title.ifEmpty { "제목 없음" },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 미리보기
            val preview = memo.content.lines().firstOrNull { it.isNotBlank() }?.trim()?.take(60) ?: ""
            if (preview.isNotEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(preview, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            // 태그 칩 + 날짜
            Spacer(Modifier.height(5.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // 태그 — 완전 둥근 pill 형태
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    memo.tags.take(3).forEach { tag ->
                        val tagColor = Color(memo.tagColors[tag] ?: 0xFF007AFF)
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = tagColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "#$tag",
                                style = TextStyle(fontSize = 10.sp),
                                color = tagColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(formatDate(memo.updatedAt), style = TextStyle(fontSize = 10.sp), color = colors.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }

        // 삭제 버튼
        if (hovered) {
            Box(
                modifier = Modifier.align(Alignment.CenterEnd).size(20.dp)
                    .background(colors.error.copy(alpha = 0.12f), CircleShape)
                    .clip(CircleShape)
                    .clickable { showDeleteDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Text("×", style = TextStyle(fontSize = 13.sp), color = colors.error)
            }
        }
    }

    // 삭제 확인 다이얼로그
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("메모 삭제") },
            text = {
                Text(
                    "\"${memo.title.ifEmpty { "제목 없음" }}\" 메모를 삭제하시겠습니까?\n삭제한 메모는 복구할 수 없습니다.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = { showDeleteDialog = false; onDeleteConfirmed() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("삭제") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("취소") }
            },
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@Composable
private fun TagFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = if (selected) colors.primary else colors.secondaryContainer,
        border = if (!selected) BorderStroke(0.5.dp, colors.outline.copy(alpha = 0.5f)) else null,
        modifier = Modifier.height(24.dp).clickable { onClick() }
    ) {
        Box(Modifier.padding(horizontal = 9.dp), contentAlignment = Alignment.Center) {
            Text(
                if (label == "전체") label else "#$label",
                style = TextStyle(fontSize = 11.sp, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
                color = if (selected) Color.White else colors.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun SideBtn(label: String, tooltip: String = "", onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Light), color = MaterialTheme.colorScheme.primary)
    }
}

private fun formatDate(ts: Long): String {
    if (ts == 0L) return ""
    val diff = System.currentTimeMillis() - ts
    return when {
        diff < 60_000 -> "방금 전"
        diff < 3_600_000 -> "${diff / 60_000}분 전"
        diff < 86_400_000 -> "${diff / 3_600_000}시간 전"
        diff < 604_800_000 -> "${diff / 86_400_000}일 전"
        else -> SimpleDateFormat("MM.dd", Locale.KOREAN).format(Date(ts))
    }
}
