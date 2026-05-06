package com.memo.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.memo.app.data.FileSystemManager
import com.memo.app.data.SettingsRepository
import com.memo.app.ui.sidebar.SidebarPanel

@Composable
fun App(
    fileSystemManager: FileSystemManager,
    settingsRepository: SettingsRepository,
    onPickDirectory: (() -> String?)? = null,
) {
    val scope = rememberCoroutineScope()
    val appState = remember { AppState(scope, fileSystemManager, settingsRepository) }
    val fileTree by appState.fileTree.collectAsState()
    val vaultPath by appState.vaultPath.collectAsState()

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarPanel(
                    fileTree = fileTree,
                    onSelectVault = {
                        onPickDirectory?.invoke()?.let { appState.setVaultPath(it) }
                    },
                    onFileClick = {},
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight(),
                )
                VerticalDivider()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (vaultPath == null) {
                        Text(
                            text = "저장소를 선택하세요",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
