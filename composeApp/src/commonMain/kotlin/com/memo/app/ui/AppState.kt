package com.memo.app.ui

import com.memo.app.data.FileSystemManager
import com.memo.app.data.SettingsRepository
import com.memo.app.domain.AppSettings
import com.memo.app.domain.FileNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppState(
    private val scope: CoroutineScope,
    private val fileSystemManager: FileSystemManager,
    private val settingsRepository: SettingsRepository,
) {
    private val _fileTree = MutableStateFlow<FileNode?>(null)
    val fileTree: StateFlow<FileNode?> = _fileTree.asStateFlow()

    private val _vaultPath = MutableStateFlow<String?>(null)
    val vaultPath: StateFlow<String?> = _vaultPath.asStateFlow()

    private val _selectedFilePath = MutableStateFlow<String?>(null)
    val selectedFilePath: StateFlow<String?> = _selectedFilePath.asStateFlow()

    private val _editorContent = MutableStateFlow("")
    val editorContent: StateFlow<String> = _editorContent.asStateFlow()

    init {
        scope.launch {
            val settings = settingsRepository.getSettings()
            settings.vaultPath?.let { path -> setVaultPath(path) }
        }
    }

    fun setVaultPath(path: String) {
        scope.launch {
            _vaultPath.value = path
            settingsRepository.saveSettings(AppSettings(vaultPath = path))
            refreshFileTree()
        }
    }

    fun refreshFileTree() {
        val path = _vaultPath.value ?: return
        try {
            _fileTree.value = fileSystemManager.buildFileTree(path)
        } catch (_: Exception) {
            _fileTree.value = null
        }
    }

    fun openFile(path: String) {
        scope.launch {
            _selectedFilePath.value = path
            try {
                _editorContent.value = fileSystemManager.readFile(path)
            } catch (_: Exception) {
                _editorContent.value = ""
            }
        }
    }

    fun saveCurrentFile(content: String) {
        val path = _selectedFilePath.value ?: return
        scope.launch {
            try {
                fileSystemManager.writeFile(path, content)
                _editorContent.value = content
            } catch (_: Exception) {}
        }
    }
}
