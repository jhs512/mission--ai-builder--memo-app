package com.memo.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import com.memo.app.data.AiChatService
import com.memo.app.data.ChatRepository
import com.memo.app.data.FileSystemManager
import com.memo.app.data.SearchIndex
import com.memo.app.data.SettingsRepository
import com.memo.app.data.TerminalSession
import com.memo.app.ui.chat.ChatPanel
import androidx.compose.foundation.isSystemInDarkTheme
import com.memo.app.domain.ThemeMode
import com.memo.app.ui.editor.LocalWikiLinkHandler
import com.memo.app.ui.editor.PanelCallbacks
import com.memo.app.ui.editor.SplitEditor
import com.memo.app.ui.model.EditorMode
import com.memo.app.ui.model.SplitDirection
import com.memo.app.ui.sidebar.SidebarPanel
import com.memo.app.ui.terminal.TerminalPanel

@Composable
fun App(
    fileSystemManager: FileSystemManager,
    settingsRepository: SettingsRepository,
    searchIndex: SearchIndex,
    terminalSession: TerminalSession,
    aiChatService: AiChatService,
    chatRepository: ChatRepository,
    onPickDirectory: (() -> String?)? = null,
) {
    val scope = rememberCoroutineScope()
    val appState = remember {
        AppState(scope, fileSystemManager, settingsRepository, searchIndex, aiChatService, chatRepository)
    }

    val fileTree by appState.fileTree.collectAsState()
    val vaultPath by appState.vaultPath.collectAsState()
    val tagIndex by appState.tagIndex.collectAsState()
    val searchQuery by appState.searchQuery.collectAsState()
    val searchResults by appState.searchResults.collectAsState()
    val isSearching by appState.isSearching.collectAsState()
    val primaryPanel by appState.primaryPanel.collectAsState()
    val secondaryPanel by appState.secondaryPanel.collectAsState()
    val splitDirection by appState.splitDirection.collectAsState()
    val primaryContent by appState.primaryContent.collectAsState()
    val secondaryContent by appState.secondaryContent.collectAsState()
    val activePanelId by appState.activePanelId.collectAsState()
    val terminalLines by terminalSession.lines.collectAsState()
    val terminalWorkingDir by terminalSession.workingDirectory.collectAsState()
    val errorMessage by appState.errorMessage.collectAsState()
    val chatMessages by appState.chatMessages.collectAsState()
    val isChatLoading by appState.isChatLoading.collectAsState()
    val chatInjectContext by appState.chatInjectContext.collectAsState()
    val appSettings by appState.appSettings.collectAsState()

    LaunchedEffect(vaultPath) {
        vaultPath?.let { terminalSession.setInitialDirectory(it) }
    }

    val activeNoteName = remember(primaryPanel, secondaryPanel, activePanelId) {
        val panel = if (activePanelId == PANEL_PRIMARY) primaryPanel else secondaryPanel
        panel?.activeTab?.filePath?.substringAfterLast("/")?.removeSuffix(".md")
    }

    var sidebarTab by remember { mutableIntStateOf(0) }
    var primaryMode by remember { mutableStateOf(EditorMode.PREVIEW) }
    var secondaryMode by remember { mutableStateOf(EditorMode.PREVIEW) }
    var terminalVisible by remember { mutableStateOf(false) }
    var chatPanelVisible by remember { mutableStateOf(false) }
    var chatPanelWidth by remember { mutableStateOf(320.dp) }
    val density = LocalDensity.current
    var showNewNoteDialog by remember { mutableStateOf(false) }
    var newNoteName by remember { mutableStateOf("") }
    var newNoteParent by remember { mutableStateOf<String?>(null) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var newFolderParent by remember { mutableStateOf<String?>(null) }
    var deleteConfirmPath by remember { mutableStateOf<String?>(null) }

    val focusRequester = remember { FocusRequester() }

    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (appSettings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    MaterialTheme(colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme) {
        CompositionLocalProvider(LocalWikiLinkHandler provides { name -> appState.openFileByName(name) }) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when {
                        event.isCtrlPressed && !event.isShiftPressed && event.key == Key.S -> {
                            appState.saveActiveContent(); true
                        }
                        event.isCtrlPressed && !event.isShiftPressed && event.key == Key.W -> {
                            appState.closeActiveTab(); true
                        }
                        event.isCtrlPressed && !event.isShiftPressed && event.key == Key.Tab -> {
                            appState.cycleTab(forward = true); true
                        }
                        event.isCtrlPressed && event.isShiftPressed && event.key == Key.Tab -> {
                            appState.cycleTab(forward = false); true
                        }
                        event.isCtrlPressed && !event.isShiftPressed && event.key == Key.Backslash -> {
                            appState.splitPanel(SplitDirection.HORIZONTAL); true
                        }
                        event.isCtrlPressed && event.isShiftPressed && event.key == Key.Backslash -> {
                            appState.splitPanel(SplitDirection.VERTICAL); true
                        }
                        event.isCtrlPressed && !event.isShiftPressed && event.key == Key.E -> {
                            if (activePanelId == PANEL_PRIMARY) primaryMode = primaryMode.next()
                            else secondaryMode = secondaryMode.next()
                            true
                        }
                        event.isCtrlPressed && !event.isShiftPressed && event.key == Key.N -> {
                            newNoteName = ""; showNewNoteDialog = true; true
                        }
                        event.isCtrlPressed && event.isShiftPressed && event.key == Key.F -> {
                            sidebarTab = 2; true
                        }
                        event.isCtrlPressed && event.key == Key.Grave -> {
                            terminalVisible = !terminalVisible; true
                        }
                        event.isCtrlPressed && event.isShiftPressed && event.key == Key.A -> {
                            chatPanelVisible = !chatPanelVisible; true
                        }
                        else -> false
                    }
                },
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarPanel(
                    fileTree = fileTree,
                    tagIndex = tagIndex,
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    isSearching = isSearching,
                    selectedTab = sidebarTab,
                    onTabChange = { sidebarTab = it },
                    onSelectVault = {
                        onPickDirectory?.invoke()?.let { appState.setVaultPath(it) }
                    },
                    onNewFile = { newNoteName = ""; newNoteParent = null; showNewNoteDialog = true },
                    onNewFolder = { newFolderName = ""; newFolderParent = null; showNewFolderDialog = true },
                    onNewFileInDir = { dir -> newNoteName = ""; newNoteParent = dir; showNewNoteDialog = true },
                    onNewFolderInDir = { dir -> newFolderName = ""; newFolderParent = dir; showNewFolderDialog = true },
                    themeMode = appSettings.themeMode,
                    onCycleTheme = { appState.cycleThemeMode() },
                    onFileClick = { path -> appState.openFile(path) },
                    onDeleteFile = { path -> deleteConfirmPath = path },
                    onRenameFile = { path, newName -> appState.renameFile(path, newName) },
                    onCopyFile = { path -> appState.copyFile(path) },
                    onSearch = { appState.search(it) },
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight(),
                )
                VerticalDivider()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    if (vaultPath == null) {
                        WelcomePane(
                            onSelectVault = {
                                onPickDirectory?.invoke()?.let { appState.setVaultPath(it) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                        )
                    } else SplitEditor(
                        primaryPanel = primaryPanel,
                        secondaryPanel = secondaryPanel,
                        splitDirection = splitDirection,
                        primaryContent = primaryContent,
                        secondaryContent = secondaryContent,
                        onPrimary = PanelCallbacks(
                            onTabSelect = { appState.selectTab(it, PANEL_PRIMARY) },
                            onTabClose = { appState.closeTab(it, PANEL_PRIMARY) },
                            onTabReorder = { from, to -> appState.reorderTabs(PANEL_PRIMARY, from, to) },
                            onContentChange = { appState.markDirty(PANEL_PRIMARY, it) },
                            onSave = { appState.saveContent(PANEL_PRIMARY, it) },
                            mode = primaryMode,
                            onToggleEdit = { primaryMode = primaryMode.next() },
                        ),
                        onSecondary = PanelCallbacks(
                            onTabSelect = { appState.selectTab(it, PANEL_SECONDARY) },
                            onTabClose = { appState.closeTab(it, PANEL_SECONDARY) },
                            onTabReorder = { from, to -> appState.reorderTabs(PANEL_SECONDARY, from, to) },
                            onContentChange = { appState.markDirty(PANEL_SECONDARY, it) },
                            onSave = { appState.saveContent(PANEL_SECONDARY, it) },
                            mode = secondaryMode,
                            onToggleEdit = { secondaryMode = secondaryMode.next() },
                        ),
                        onSplit = { appState.splitPanel(it) },
                        onCloseSplit = { appState.closeSplit() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    )
                    if (terminalVisible) {
                        HorizontalDivider()
                        TerminalPanel(
                            lines = terminalLines,
                            workingDirectory = terminalWorkingDir,
                            onCommand = { terminalSession.sendCommand(it) },
                            onComplete = { terminalSession.complete(it) },
                            onShowCompletions = { terminalSession.showCompletions(it) },
                            onClose = { terminalVisible = false },
                            modifier = Modifier
                                .fillMaxSize()
                                .height(220.dp),
                        )
                    }
                }
                if (chatPanelVisible) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outlineVariant)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { _, dragAmount ->
                                    with(density) {
                                        chatPanelWidth = (chatPanelWidth - dragAmount.toDp())
                                            .coerceIn(200.dp, 600.dp)
                                    }
                                }
                            }
                    )
                    ChatPanel(
                        messages = chatMessages,
                        isLoading = isChatLoading,
                        injectContext = chatInjectContext,
                        activeNoteName = activeNoteName,
                        appSettings = appSettings,
                        onSendMessage = { appState.sendChatMessage(it) },
                        onClearChat = { appState.clearChat() },
                        onToggleContext = { appState.toggleChatContext() },
                        onApplyToNote = { appState.applyToNote(it) },
                        onUpdateSettings = { model, ollamaUrl, ollamaModel, claudeKey, claudeModel ->
                            appState.updateAiSettings(model, ollamaUrl, ollamaModel, claudeKey, claudeModel)
                        },
                        onClose = { chatPanelVisible = false },
                        modifier = Modifier
                            .width(chatPanelWidth)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { appState.clearError() },
            title = { Text("오류") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { appState.clearError() }) { Text("확인") }
            },
        )
    }

    deleteConfirmPath?.let { path ->
        AlertDialog(
            onDismissRequest = { deleteConfirmPath = null },
            title = { Text("파일 삭제") },
            text = { Text("'${path.substringAfterLast("/")}' 을(를) 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        appState.deleteFile(path)
                        deleteConfirmPath = null
                    },
                ) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmPath = null }) { Text("취소") }
            },
        )
    }

    if (showNewNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNewNoteDialog = false },
            title = { Text("새 노트") },
            text = {
                OutlinedTextField(
                    value = newNoteName,
                    onValueChange = { newNoteName = it },
                    singleLine = true,
                    placeholder = { Text("파일 이름 (예: my-note)") },
                    label = { Text("파일 이름") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newNoteName.isNotBlank()) appState.createNote(newNoteName.trim(), newNoteParent)
                        showNewNoteDialog = false
                    },
                ) { Text("만들기") }
            },
            dismissButton = {
                TextButton(onClick = { showNewNoteDialog = false }) { Text("취소") }
            },
        )
    }
    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("새 폴더") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    singleLine = true,
                    placeholder = { Text("폴더 이름") },
                    label = { Text("폴더 이름") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newFolderName.isNotBlank()) appState.createFolder(newFolderName.trim(), newFolderParent)
                        showNewFolderDialog = false
                    },
                ) { Text("만들기") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("취소") }
            },
        )
    }
    } // CompositionLocalProvider
}
