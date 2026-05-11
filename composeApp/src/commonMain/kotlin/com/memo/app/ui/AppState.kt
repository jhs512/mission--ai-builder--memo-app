package com.memo.app.ui

import com.memo.app.data.AiChatService
import com.memo.app.data.ChatRepository
import com.memo.app.data.FileSystemManager
import com.memo.app.data.SearchIndex
import com.memo.app.data.SettingsRepository
import com.memo.app.data.TagManager
import com.memo.app.domain.AiModel
import com.memo.app.domain.AppSettings
import com.memo.app.domain.ThemeMode
import com.memo.app.domain.ChatMessage
import com.memo.app.domain.FileNode
import com.memo.app.domain.FrontmatterParser
import com.memo.app.domain.SearchResult
import com.memo.app.ui.model.EditorTab
import com.memo.app.ui.model.Panel
import com.memo.app.ui.model.SplitDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class AppState(
    private val scope: CoroutineScope,
    private val fileSystemManager: FileSystemManager,
    private val settingsRepository: SettingsRepository,
    private val searchIndex: SearchIndex,
    private val aiChatService: AiChatService,
    private val chatRepository: ChatRepository,
) {
    private val _fileTree = MutableStateFlow<FileNode?>(null)
    val fileTree: StateFlow<FileNode?> = _fileTree.asStateFlow()

    private val _vaultPath = MutableStateFlow<String?>(null)
    val vaultPath: StateFlow<String?> = _vaultPath.asStateFlow()

    private val _primaryPanel = MutableStateFlow(Panel(id = PANEL_PRIMARY))
    val primaryPanel: StateFlow<Panel> = _primaryPanel.asStateFlow()

    private val _secondaryPanel = MutableStateFlow<Panel?>(null)
    val secondaryPanel: StateFlow<Panel?> = _secondaryPanel.asStateFlow()

    private val _splitDirection = MutableStateFlow(SplitDirection.HORIZONTAL)
    val splitDirection: StateFlow<SplitDirection> = _splitDirection.asStateFlow()

    private val _activePanelId = MutableStateFlow(PANEL_PRIMARY)
    val activePanelId: StateFlow<String> = _activePanelId.asStateFlow()

    private val _primaryContent = MutableStateFlow("")
    val primaryContent: StateFlow<String> = _primaryContent.asStateFlow()

    private val _secondaryContent = MutableStateFlow("")
    val secondaryContent: StateFlow<String> = _secondaryContent.asStateFlow()

    private val tagManager = TagManager(fileSystemManager)
    private val _tagIndex = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    val tagIndex: StateFlow<Map<String, List<String>>> = _tagIndex.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // AI settings & chat state
    private val _appSettings = MutableStateFlow(AppSettings())
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _chatInjectContext = MutableStateFlow(false)
    val chatInjectContext: StateFlow<Boolean> = _chatInjectContext.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() { _errorMessage.value = null }

    init {
        scope.launch {
            val settings = settingsRepository.getSettings()
            _appSettings.value = settings
            val vaultPath = settings.vaultPath
                ?: run {
                    val sampleVault = "${System.getProperty("user.dir")}/sample-vault"
                    sampleVault.takeIf { java.io.File(it).exists() }
                }
            vaultPath?.let { setVaultPath(it) }
            _chatMessages.value = chatRepository.loadMessages()
        }
    }

    fun setVaultPath(path: String) {
        scope.launch {
            _vaultPath.value = path
            val updated = _appSettings.value.copy(vaultPath = path)
            _appSettings.value = updated
            settingsRepository.saveSettings(updated)
            refreshFileTree()
            indexVault(path)
        }
    }

    fun refreshFileTree() {
        val path = _vaultPath.value ?: return
        try {
            _fileTree.value = fileSystemManager.buildFileTree(path)
        } catch (_: Exception) {
            _fileTree.value = null
        }
        rebuildTagIndex()
    }

    fun saveActiveContent() {
        val panelId = _activePanelId.value
        saveContent(panelId, getContent(panelId))
    }

    fun cycleTab(forward: Boolean) {
        val panelId = _activePanelId.value
        val panel = getPanel(panelId) ?: return
        if (panel.tabs.size < 2) return
        val currentIndex = panel.tabs.indexOfFirst { it.id == panel.activeTabId }
        val nextIndex = if (forward) (currentIndex + 1) % panel.tabs.size
                        else (currentIndex - 1 + panel.tabs.size) % panel.tabs.size
        selectTab(panel.tabs[nextIndex].id, panelId)
    }

    fun deleteFile(path: String) {
        scope.launch {
            try {
                listOf(PANEL_PRIMARY, PANEL_SECONDARY).forEach { panelId ->
                    val tab = getPanel(panelId)?.tabs?.find { it.filePath == path }
                    if (tab != null) closeTab(tab.id, panelId)
                }
                fileSystemManager.deleteFile(path)
                refreshFileTree()
            } catch (e: Exception) {
                _errorMessage.value = "파일 삭제 실패: ${e.message}"
            }
        }
    }

    fun openFileByName(name: String) {
        val vault = _vaultPath.value ?: return
        scope.launch {
            val match = fileSystemManager.listMarkdownFiles(vault).find { path ->
                path.substringAfterLast("/").removeSuffix(".md").equals(name, ignoreCase = true)
            }
            if (match != null) openFile(match)
            else _errorMessage.value = "노트를 찾을 수 없습니다: $name"
        }
    }

    fun renameFile(path: String, newName: String) {
        scope.launch {
            try {
                val finalName = if (newName.endsWith(".md")) newName else "$newName.md"
                val newPath = fileSystemManager.renameFile(path, finalName)
                listOf(PANEL_PRIMARY, PANEL_SECONDARY).forEach { panelId ->
                    val panel = getPanel(panelId) ?: return@forEach
                    val tab = panel.tabs.find { it.filePath == path } ?: return@forEach
                    updatePanel(panelId) { p ->
                        p.copy(tabs = p.tabs.map { if (it.id == tab.id) tab.copy(filePath = newPath) else it })
                    }
                }
                refreshFileTree()
            } catch (e: Exception) {
                _errorMessage.value = "이름 변경 실패: ${e.message}"
            }
        }
    }

    fun copyFile(path: String) {
        scope.launch {
            try {
                fileSystemManager.copyFile(path)
                refreshFileTree()
            } catch (e: Exception) {
                _errorMessage.value = "파일 복사 실패: ${e.message}"
            }
        }
    }

    fun createNote(name: String, parentPath: String? = null) {
        val basePath = parentPath ?: _vaultPath.value ?: run {
            _errorMessage.value = "저장소를 먼저 선택해주세요."
            return
        }
        scope.launch {
            val fileName = if (name.endsWith(".md")) name else "$name.md"
            val filePath = "$basePath/$fileName"
            try {
                fileSystemManager.writeFile(filePath, "")
                refreshFileTree()
                openFile(filePath)
            } catch (e: Exception) {
                _errorMessage.value = "파일 생성 실패: ${e.message}"
            }
        }
    }

    fun createFolder(name: String, parentPath: String? = null) {
        val basePath = parentPath ?: _vaultPath.value ?: run {
            _errorMessage.value = "저장소를 먼저 선택해주세요."
            return
        }
        scope.launch {
            try {
                fileSystemManager.createDirectory("$basePath/$name")
                refreshFileTree()
            } catch (e: Exception) {
                _errorMessage.value = "폴더 생성 실패: ${e.message}"
            }
        }
    }

    fun closeActiveTab() {
        val panelId = _activePanelId.value
        val tab = getPanel(panelId)?.activeTab ?: return
        closeTab(tab.id, panelId)
    }

    fun search(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        scope.launch {
            _isSearching.value = true
            _searchResults.value = searchIndex.search(query)
            _isSearching.value = false
        }
    }

    fun openFile(path: String, targetPanelId: String? = null) {
        val panelId = targetPanelId ?: _activePanelId.value
        scope.launch {
            val existing = getPanel(panelId)?.tabs?.find { it.filePath == path }
            if (existing != null) {
                selectTab(existing.id, panelId)
                return@launch
            }
            val tab = EditorTab(id = generateId(), filePath = path)
            updatePanel(panelId) { panel ->
                panel.copy(tabs = panel.tabs + tab, activeTabId = tab.id)
            }
            loadContent(path, panelId)
            _activePanelId.value = panelId
        }
    }

    fun selectTab(tabId: String, panelId: String) {
        val tab = getPanel(panelId)?.tabs?.find { it.id == tabId } ?: return
        updatePanel(panelId) { it.copy(activeTabId = tabId) }
        _activePanelId.value = panelId
        scope.launch { loadContent(tab.filePath, panelId) }
    }

    fun closeTab(tabId: String, panelId: String) {
        val panel = getPanel(panelId) ?: return
        val tab = panel.tabs.find { it.id == tabId }
        if (tab?.isDirty == true) saveContent(panelId, getContent(panelId))
        val newTabs = panel.tabs.filter { it.id != tabId }
        val newActiveId = if (panel.activeTabId == tabId) newTabs.lastOrNull()?.id
                          else panel.activeTabId
        updatePanel(panelId) { it.copy(tabs = newTabs, activeTabId = newActiveId) }
        if (newActiveId != null) {
            newTabs.find { it.id == newActiveId }?.let { t ->
                scope.launch { loadContent(t.filePath, panelId) }
            }
        } else {
            setContent("", panelId)
        }
    }

    fun saveContent(panelId: String, content: String) {
        val tab = getPanel(panelId)?.activeTab ?: return
        scope.launch {
            try {
                fileSystemManager.writeFile(tab.filePath, content)
                updatePanel(panelId) { panel ->
                    panel.copy(tabs = panel.tabs.map { t ->
                        if (t.id == tab.id) t.copy(isDirty = false) else t
                    })
                }
                val title = tab.filePath.substringAfterLast("/").removeSuffix(".md")
                val body = FrontmatterParser.stripFrontmatter(content)
                val tags = FrontmatterParser.extractTags(content).joinToString(",")
                searchIndex.indexNote(tab.filePath, title, body, tags)
                rebuildTagIndex()
            } catch (_: Exception) {}
        }
    }

    fun markDirty(panelId: String, content: String) {
        setContent(content, panelId)
        val tab = getPanel(panelId)?.activeTab ?: return
        updatePanel(panelId) { panel ->
            panel.copy(tabs = panel.tabs.map { t ->
                if (t.id == tab.id) t.copy(isDirty = true) else t
            })
        }
    }

    fun splitPanel(direction: SplitDirection) {
        if (_secondaryPanel.value != null) return
        _splitDirection.value = direction
        _secondaryPanel.value = Panel(id = PANEL_SECONDARY)
    }

    fun closeSplit() {
        _secondaryPanel.value = null
        _secondaryContent.value = ""
        if (_activePanelId.value == PANEL_SECONDARY) _activePanelId.value = PANEL_PRIMARY
    }

    fun reorderTabs(panelId: String, fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        updatePanel(panelId) { panel ->
            val tabs = panel.tabs.toMutableList()
            val tab = tabs.removeAt(fromIndex)
            tabs.add(toIndex.coerceIn(0, tabs.size), tab)
            panel.copy(tabs = tabs)
        }
    }

    fun moveTabToPanel(tabId: String, fromPanelId: String, toPanelId: String) {
        val tab = getPanel(fromPanelId)?.tabs?.find { it.id == tabId } ?: return
        val content = getContent(fromPanelId)
        closeTab(tabId, fromPanelId)
        val newTab = tab.copy(id = generateId())
        updatePanel(toPanelId) { panel ->
            panel.copy(tabs = panel.tabs + newTab, activeTabId = newTab.id)
        }
        setContent(content, toPanelId)
        _activePanelId.value = toPanelId
    }

    // AI Chat

    fun sendChatMessage(text: String) {
        if (text.isBlank() || _isChatLoading.value) return
        val userMsg = ChatMessage(role = ChatMessage.Role.USER, content = text)
        _chatMessages.value = _chatMessages.value + userMsg

        scope.launch {
            _isChatLoading.value = true
            val assistantId = generateId()
            _chatMessages.value = _chatMessages.value + ChatMessage(
                id = assistantId,
                role = ChatMessage.Role.ASSISTANT,
                content = "",
            )
            try {
                var accumulated = ""
                aiChatService.sendMessage(
                    messages = _chatMessages.value.dropLast(1),
                    systemPrompt = buildSystemPrompt(),
                    settings = _appSettings.value,
                ).collect { chunk ->
                    accumulated += chunk
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == assistantId) msg.copy(content = accumulated) else msg
                    }
                }
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == assistantId) msg.copy(content = "오류: ${e.message ?: "알 수 없는 오류"}") else msg
                }
            } finally {
                _isChatLoading.value = false
                chatRepository.saveMessages(_chatMessages.value)
            }
        }
    }

    fun applyToNote(content: String) {
        val panelId = _activePanelId.value
        val tab = getPanel(panelId)?.activeTab ?: run {
            _errorMessage.value = "적용할 노트가 열려 있지 않습니다."
            return
        }
        setContent(content, panelId)
        saveContent(panelId, content)
    }

    fun clearChat() {
        _chatMessages.value = emptyList()
        scope.launch { chatRepository.clearMessages() }
    }

    fun toggleChatContext() {
        _chatInjectContext.value = !_chatInjectContext.value
    }

    fun updateAiSettings(
        model: AiModel,
        ollamaBaseUrl: String,
        ollamaModel: String,
        claudeApiKey: String?,
        claudeModel: String,
    ) {
        val updated = _appSettings.value.copy(
            aiModel = model,
            ollamaBaseUrl = ollamaBaseUrl,
            ollamaModel = ollamaModel,
            claudeApiKey = claudeApiKey,
            claudeModel = claudeModel,
        )
        _appSettings.value = updated
        scope.launch { settingsRepository.saveSettings(updated) }
    }

    fun cycleThemeMode() {
        val next = when (_appSettings.value.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        val updated = _appSettings.value.copy(themeMode = next)
        _appSettings.value = updated
        scope.launch { settingsRepository.saveSettings(updated) }
    }

    private fun buildSystemPrompt(): String? {
        if (!_chatInjectContext.value) return null
        val content = if (_activePanelId.value == PANEL_PRIMARY) _primaryContent.value else _secondaryContent.value
        if (content.isBlank()) return null
        return """당신은 사용자의 노트를 기반으로 질문에 답하는 AI 어시스턴트입니다.

현재 노트 내용:

$content

문서를 수정하거나 새로 작성해야 할 때는 전체 내용을 마크다운 코드 블록(```)으로 감싸서 응답하세요. 사용자가 버튼을 눌러 노트에 바로 적용할 수 있습니다."""
    }

    private fun indexVault(rootPath: String) {
        scope.launch {
            try {
                searchIndex.clear()
                fileSystemManager.listMarkdownFiles(rootPath).forEach { filePath ->
                    try {
                        val content = fileSystemManager.readFile(filePath)
                        val title = filePath.substringAfterLast("/").removeSuffix(".md")
                        val body = FrontmatterParser.stripFrontmatter(content)
                        val tags = FrontmatterParser.extractTags(content).joinToString(",")
                        searchIndex.indexNote(filePath, title, body, tags)
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {}
        }
    }

    private fun rebuildTagIndex() {
        val path = _vaultPath.value ?: return
        scope.launch {
            try { _tagIndex.value = tagManager.buildTagIndex(path) } catch (_: Exception) {}
        }
    }

    private suspend fun loadContent(path: String, panelId: String) {
        val content = try { fileSystemManager.readFile(path) } catch (_: Exception) { "" }
        setContent(content, panelId)
    }

    private fun setContent(content: String, panelId: String) {
        if (panelId == PANEL_PRIMARY) _primaryContent.value = content
        else _secondaryContent.value = content
    }

    private fun getContent(panelId: String): String =
        if (panelId == PANEL_PRIMARY) _primaryContent.value else _secondaryContent.value

    private fun updatePanel(panelId: String, update: (Panel) -> Panel) {
        if (panelId == PANEL_PRIMARY) _primaryPanel.value = update(_primaryPanel.value)
        else _secondaryPanel.value = _secondaryPanel.value?.let { update(it) }
    }

    private fun getPanel(panelId: String): Panel? =
        if (panelId == PANEL_PRIMARY) _primaryPanel.value else _secondaryPanel.value
}

private fun generateId(): String = Random.nextLong().toString(16)

internal const val PANEL_PRIMARY = "primary"
internal const val PANEL_SECONDARY = "secondary"
