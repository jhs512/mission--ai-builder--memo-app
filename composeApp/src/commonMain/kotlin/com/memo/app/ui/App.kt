package com.memo.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.memo.app.data.FileSystemManager
import com.memo.app.data.SearchIndex
import com.memo.app.data.SettingsRepository
import com.memo.app.ui.editor.PanelCallbacks
import com.memo.app.ui.editor.SplitEditor
import com.memo.app.ui.sidebar.SidebarPanel

@Composable
fun App(
    fileSystemManager: FileSystemManager,
    settingsRepository: SettingsRepository,
    searchIndex: SearchIndex,
    onPickDirectory: (() -> String?)? = null,
) {
    val scope = rememberCoroutineScope()
    val appState = remember { AppState(scope, fileSystemManager, settingsRepository, searchIndex) }

    val fileTree by appState.fileTree.collectAsState()
    val tagIndex by appState.tagIndex.collectAsState()
    val searchQuery by appState.searchQuery.collectAsState()
    val searchResults by appState.searchResults.collectAsState()
    val isSearching by appState.isSearching.collectAsState()
    val primaryPanel by appState.primaryPanel.collectAsState()
    val secondaryPanel by appState.secondaryPanel.collectAsState()
    val splitDirection by appState.splitDirection.collectAsState()
    val primaryContent by appState.primaryContent.collectAsState()
    val secondaryContent by appState.secondaryContent.collectAsState()

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarPanel(
                    fileTree = fileTree,
                    tagIndex = tagIndex,
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    isSearching = isSearching,
                    onSelectVault = {
                        onPickDirectory?.invoke()?.let { appState.setVaultPath(it) }
                    },
                    onFileClick = { path -> appState.openFile(path) },
                    onSearch = { appState.search(it) },
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight(),
                )
                VerticalDivider()
                SplitEditor(
                    primaryPanel = primaryPanel,
                    secondaryPanel = secondaryPanel,
                    splitDirection = splitDirection,
                    primaryContent = primaryContent,
                    secondaryContent = secondaryContent,
                    onPrimary = PanelCallbacks(
                        onTabSelect = { appState.selectTab(it, "primary") },
                        onTabClose = { appState.closeTab(it, "primary") },
                        onTabReorder = { from, to -> appState.reorderTabs("primary", from, to) },
                        onContentChange = { appState.markDirty("primary") },
                        onSave = { appState.saveContent("primary", it) },
                    ),
                    onSecondary = PanelCallbacks(
                        onTabSelect = { appState.selectTab(it, "secondary") },
                        onTabClose = { appState.closeTab(it, "secondary") },
                        onTabReorder = { from, to -> appState.reorderTabs("secondary", from, to) },
                        onContentChange = { appState.markDirty("secondary") },
                        onSave = { appState.saveContent("secondary", it) },
                    ),
                    onSplit = { appState.splitPanel(it) },
                    onCloseSplit = { appState.closeSplit() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}
