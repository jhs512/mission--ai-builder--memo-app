package ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date

private val sidebarBg = Color(0xFFF5F5F5)
private val selectedBg = Color(0xFFDDE3F0)
private val itemHoverBg = Color(0xFFEAEAEA)
private val headerBg = Color(0xFFECECEC)
private val dividerColor = Color(0xFFD0D0D0)
private val titleColor = Color(0xFF1A1A1A)
private val subtitleColor = Color(0xFF6B6B6B)
private val dateColor = Color(0xFF9E9E9E)

@Composable
fun MemoSidebar(
    files: List<File>,
    currentFilePath: String?,
    preview: (File) -> String,
    onFileClick: (File) -> Unit,
    onNewMemo: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(sidebarBg)
    ) {
        // ── 헤더 ─────────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "메모",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            Row {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "새로고침",
                        modifier = Modifier.size(16.dp),
                        tint = subtitleColor
                    )
                }
                IconButton(
                    onClick = onNewMemo,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "새 메모",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colors.primary
                    )
                }
            }
        }

        Divider(color = dividerColor, thickness = 0.5.dp)

        // ── 파일 목록 ─────────────────────────────────────────────────────────
        if (files.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "메모가 없습니다",
                        color = subtitleColor,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "+ 를 눌러 새 메모를 만드세요",
                        color = dateColor,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            val scrollState = rememberScrollState()
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(files, key = { it.absolutePath }) { file ->
                        MemoItem(
                            file = file,
                            preview = preview(file),
                            isSelected = file.absolutePath == currentFilePath,
                            onClick = { onFileClick(file) }
                        )
                        Divider(color = dividerColor, thickness = 0.5.dp)
                    }
                }
                VerticalScrollbar(
                    adapter = rememberScrollbarAdapter(scrollState),
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun MemoItem(
    file: File,
    preview: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val dateStr = SimpleDateFormat("M월 d일").format(Date(file.lastModified()))
    val bgColor = if (isSelected) selectedBg else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // 왼쪽 색상 표시줄 (선택된 항목)
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colors.primary)
                    .align(Alignment.CenterVertically)
            )
            Spacer(Modifier.width(8.dp))
        } else {
            Spacer(Modifier.width(11.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = file.nameWithoutExtension,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = dateStr,
                    fontSize = 10.sp,
                    color = dateColor
                )
            }
            if (preview.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = preview,
                    fontSize = 11.sp,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
