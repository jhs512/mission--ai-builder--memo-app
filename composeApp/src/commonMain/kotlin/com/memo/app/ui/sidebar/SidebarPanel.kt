package com.memo.app.ui.sidebar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.memo.app.domain.FileNode
import com.memo.app.domain.SearchResult
import com.memo.app.domain.ThemeMode

@Composable
fun SidebarPanel(
    fileTree: FileNode?,
    tagIndex: Map<String, List<String>>,
    searchQuery: String,
    searchResults: List<SearchResult>,
    isSearching: Boolean,
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onSelectVault: () -> Unit,
    onNewFile: () -> Unit,
    onNewFolder: () -> Unit,
    onNewFileInDir: (String) -> Unit,
    onNewFolderInDir: (String) -> Unit,
    themeMode: ThemeMode,
    onCycleTheme: () -> Unit,
    onFileClick: (String) -> Unit,
    onDeleteFile: (String) -> Unit,
    onRenameFile: (String, String) -> Unit,
    onCopyFile: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = fileTree?.name ?: "저장소 없음",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCycleTheme, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = when (themeMode) {
                            ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                            ThemeMode.LIGHT -> Icons.Default.BrightnessHigh
                            ThemeMode.DARK -> Icons.Default.Brightness4
                        },
                        contentDescription = "테마 전환",
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(
                    onClick = onNewFolder,
                    modifier = Modifier.size(28.dp),
                    enabled = fileTree != null,
                ) {
                    Icon(
                        imageVector = Icons.Default.CreateNewFolder,
                        contentDescription = "새 폴더",
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(
                    onClick = onNewFile,
                    modifier = Modifier.size(28.dp),
                    enabled = fileTree != null,
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "새 파일",
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(onClick = onSelectVault, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "저장소 선택",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { onTabChange(0) },
                    text = { Text("파일", style = MaterialTheme.typography.labelSmall) },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { onTabChange(1) },
                    text = {
                        Text(
                            text = if (tagIndex.isEmpty()) "태그" else "태그 (${tagIndex.size})",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { onTabChange(2) },
                    text = { Text("검색", style = MaterialTheme.typography.labelSmall) },
                )
            }
            HorizontalDivider()

            when (selectedTab) {
                0 -> if (fileTree == null) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Button(onClick = onSelectVault) {
                            Text("저장소 선택")
                        }
                    }
                } else {
                    FileTreePanel(
                        nodes = fileTree.children,
                        onFileClick = onFileClick,
                        onDeleteFile = onDeleteFile,
                        onRenameFile = onRenameFile,
                        onCopyFile = onCopyFile,
                        onNewFileInDir = onNewFileInDir,
                        onNewFolderInDir = onNewFolderInDir,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                1 -> TagPanel(
                    tagIndex = tagIndex,
                    onFileClick = { path ->
                        onFileClick(path)
                        onTabChange(0)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                2 -> SearchPanel(
                    query = searchQuery,
                    results = searchResults,
                    isSearching = isSearching,
                    onQueryChange = onSearch,
                    onResultClick = { path ->
                        onFileClick(path)
                        onTabChange(0)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
