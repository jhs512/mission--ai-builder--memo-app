import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.*
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.VisualTransformation
import kotlinx.coroutines.launch
import ui.SearchHighlightTransformation
import service.LocalizationService
import ui.*
import viewmodel.EditorViewModel
import viewmodel.UnsavedDialogTrigger
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

fun main() = application {
    val vm = remember { EditorViewModel() }

    Window(
        onCloseRequest = {
            if (vm.requestExit()) exitApplication()
        },
        state = rememberWindowState(width = 1100.dp, height = 700.dp),
        title = vm.windowTitle()
    ) {
        fun filePicker(title: String, mode: Int): File? {
            val dialog = FileDialog(null as Frame?, title, mode)
            dialog.isVisible = true
            return if (dialog.file != null) File(dialog.directory, dialog.file) else null
        }

        // ── 메뉴바 ────────────────────────────────────────────────────────────
        MenuBar {
            Menu(LocalizationService.get("menuFile"), mnemonic = 'F') {
                Item(LocalizationService.get("menuNew"), shortcut = KeyShortcut(Key.N, ctrl = true)) {
                    vm.requestNew()
                }
                Item(LocalizationService.get("menuOpen"), shortcut = KeyShortcut(Key.O, ctrl = true)) {
                    filePicker("열기", FileDialog.LOAD)?.let { vm.requestOpen(it) }
                }
                Separator()
                Item(LocalizationService.get("menuSave"), shortcut = KeyShortcut(Key.S, ctrl = true)) {
                    if (!vm.save()) filePicker("저장", FileDialog.SAVE)?.let { vm.saveToPath(it) }
                }
                Item(LocalizationService.get("menuSaveAs"), shortcut = KeyShortcut(Key.S, ctrl = true, shift = true)) {
                    filePicker("다른 이름으로 저장", FileDialog.SAVE)?.let { vm.saveToPath(it) }
                }
                Separator()
                Item(LocalizationService.get("menuExit"), shortcut = KeyShortcut(Key.Q, ctrl = true)) {
                    if (vm.requestExit()) exitApplication()
                }
            }

            Menu(LocalizationService.get("menuEdit"), mnemonic = 'E') {
                Item(LocalizationService.get("menuUndo"), shortcut = KeyShortcut(Key.Z, ctrl = true)) { vm.undo() }
                Item(LocalizationService.get("menuRedo"), shortcut = KeyShortcut(Key.Y, ctrl = true)) { vm.redo() }
                Separator()
                Item(LocalizationService.get("menuInsertDateTime"), shortcut = KeyShortcut(Key.D, ctrl = true)) {
                    vm.insertDateTime()
                }
            }

            Menu(LocalizationService.get("menuSearch"), mnemonic = 'S') {
                Item(LocalizationService.get("menuFind"), shortcut = KeyShortcut(Key.F, ctrl = true)) {
                    vm.showFindPanel = true; vm.showReplaceRow = false
                }
                Item(LocalizationService.get("menuReplace"), shortcut = KeyShortcut(Key.H, ctrl = true)) {
                    vm.showFindPanel = true; vm.showReplaceRow = true
                }
            }

            Menu(LocalizationService.get("menuFormat"), mnemonic = 'O') {
                CheckboxItem(LocalizationService.get("menuWordWrap"), checked = vm.wordWrap) {
                    vm.wordWrap = !vm.wordWrap; vm.persistSettings()
                }
            }

            Menu(LocalizationService.get("menuView"), mnemonic = 'V') {
                Item(LocalizationService.get("menuZoomIn"), shortcut = KeyShortcut(Key.Equals, ctrl = true)) {
                    vm.zoomLevel = (vm.zoomLevel + 0.1f).coerceAtMost(5.0f); vm.persistSettings()
                }
                Item(LocalizationService.get("menuZoomOut"), shortcut = KeyShortcut(Key.Minus, ctrl = true)) {
                    vm.zoomLevel = (vm.zoomLevel - 0.1f).coerceAtLeast(0.2f); vm.persistSettings()
                }
                Item(LocalizationService.get("menuResetZoom"), shortcut = KeyShortcut(Key.Zero, ctrl = true)) {
                    vm.zoomLevel = 1.0f; vm.persistSettings()
                }
                Separator()
                CheckboxItem(LocalizationService.get("menuStatusBar"), checked = vm.showStatusBar) {
                    vm.showStatusBar = !vm.showStatusBar; vm.persistSettings()
                }
                CheckboxItem("사이드바", checked = vm.showSidebar) {
                    vm.showSidebar = !vm.showSidebar; vm.persistSettings()
                }
                CheckboxItem("미니맵", checked = vm.showMinimap) {
                    vm.showMinimap = !vm.showMinimap; vm.persistSettings()
                }
            }

            Menu(LocalizationService.get("menuLanguage"), mnemonic = 'L') {
                Item(LocalizationService.get("menuKorean")) { vm.setLanguage("ko-KR") }
                Item(LocalizationService.get("menuEnglish")) { vm.setLanguage("en-US") }
            }
        }

        MaterialTheme(colors = lightColors(primary = Color(0xFF5B8DEF))) {
            Surface(color = Color(0xFFFFFFFF), modifier = Modifier.fillMaxSize()) {

                // 검색어 또는 패널 표시 상태가 바뀌면 즉시 첫 번째 결과로 이동 (실시간 반영)
                LaunchedEffect(vm.findQuery, vm.showFindPanel) {
                    if (vm.showFindPanel && vm.findQuery.isNotEmpty()) {
                        vm.findFirst()
                    } else {
                        vm.clearSearch()
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {

                    // ── 찾기/바꾸기 패널 ──────────────────────────────────────
                    if (vm.showFindPanel) {
                        FindReplacePanel(
                            query = vm.findQuery,
                            onQueryChange = { vm.findQuery = it },
                            replaceText = vm.replaceText,
                            onReplaceTextChange = { vm.replaceText = it },
                            showReplace = vm.showReplaceRow,
                            noMatch = vm.noMatch,
                            onFindNext = { vm.findNext() },
                            onFindPrev = { vm.findPrevious() },
                            onReplaceOne = { vm.replaceOne() },
                            onReplaceAll = { vm.replaceAll() },
                            onClose = { vm.showFindPanel = false; vm.noMatch = false }
                        )
                        Divider(color = Color(0xFFDDDDDD))
                    }

                    // ── 메인 컨텐츠 (사이드바 + 에디터 + 미니맵) ─────────────
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {

                        // 사이드바
                        if (vm.showSidebar) {
                            MemoSidebar(
                                files = vm.memoFiles,
                                currentFilePath = vm.doc.filePath,
                                preview = { vm.filePreview(it) },
                                onFileClick = { vm.requestOpen(it) },
                                onNewMemo = {
                                    vm.requestNew()
                                    // 새 메모를 메모 폴더에 자동 저장 경로 유도
                                },
                                onRefresh = { vm.refreshFiles() },
                                modifier = Modifier.width(220.dp)
                            )
                            Divider(
                                modifier = Modifier.fillMaxHeight().width(0.5.dp),
                                color = Color(0xFFD0D0D0)
                            )
                        }

                        // 에디터 영역 (스크롤 상태 공유)
                        val scrollState = rememberScrollState()
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            EditorArea(vm = vm, scrollState = scrollState)
                        }

                        // 미니맵
                        if (vm.showMinimap) {
                            Divider(
                                modifier = Modifier.fillMaxHeight().width(0.5.dp),
                                color = Color(0xFFD0D0D0)
                            )
                            Minimap(
                                text = vm.textValue.text,
                                scrollState = scrollState,
                                modifier = Modifier.width(110.dp)
                            )
                        }
                    }

                    // ── 상태 표시줄 ───────────────────────────────────────────
                    if (vm.showStatusBar) {
                        Divider(color = Color(0xFFDDDDDD))
                        StatusBar(line = vm.doc.cursorLine, column = vm.doc.cursorColumn)
                    }
                }

                // ── 미저장 다이얼로그 ─────────────────────────────────────────
                if (vm.showUnsavedDialog) {
                    UnsavedChangesDialog(
                        fileName = vm.doc.fileName,
                        onSave = {
                            val trigger = vm.unsavedDialogTrigger
                            if (vm.doc.filePath != null) {
                                vm.onUnsavedSave(null)
                            } else {
                                val file = filePicker("저장", FileDialog.SAVE)
                                if (file != null) vm.onUnsavedSave(file)
                                else { vm.onUnsavedCancel(); return@UnsavedChangesDialog }
                            }
                            if (trigger == UnsavedDialogTrigger.Exit) exitApplication()
                        },
                        onDontSave = {
                            val trigger = vm.unsavedDialogTrigger
                            vm.onUnsavedDontSave()
                            if (trigger == UnsavedDialogTrigger.Exit) exitApplication()
                        },
                        onCancel = { vm.onUnsavedCancel() }
                    )
                }

                // ── 오류 다이얼로그 ───────────────────────────────────────────
                vm.errorMessage?.let { msg ->
                    ErrorDialog(message = msg, onDismiss = { vm.errorMessage = null })
                }
            }
        }
    }
}

@Composable
private fun EditorArea(vm: EditorViewModel, scrollState: ScrollState) {
    val fontFamily = when (vm.fontFamily) {
        "SansSerif" -> FontFamily.SansSerif
        "Serif" -> FontFamily.Serif
        else -> FontFamily.Monospace
    }
    val hScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    // 파일이 바뀌면 스크롤 맨 위로 초기화
    LaunchedEffect(vm.doc.filePath) {
        scrollState.scrollTo(0)
        hScrollState.scrollTo(0)
    }

    // 검색으로 selection이 바뀌면 해당 위치로 자동 스크롤
    LaunchedEffect(vm.textValue.selection) {
        val layout = textLayoutResult ?: return@LaunchedEffect
        val sel = vm.textValue.selection
        if (sel.collapsed) return@LaunchedEffect      // 커서만 있을 땐 무시
        try {
            val rect = layout.getBoundingBox(sel.start)
            // 찾은 줄이 화면 중앙에 오도록 스크롤 (위 여백 150px)
            val target = (rect.top - 150f).coerceAtLeast(0f).toInt()
            scrollState.animateScrollTo(target)
        } catch (_: Exception) {}
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val containerModifier = if (vm.wordWrap) {
            Modifier.fillMaxSize().verticalScroll(scrollState).padding(12.dp)
        } else {
            Modifier.fillMaxSize()
                .horizontalScroll(hScrollState)
                .verticalScroll(scrollState)
                .padding(12.dp)
        }

        Column(modifier = containerModifier) {
            BasicTextField(
                value = vm.textValue,
                onValueChange = { vm.onTextChange(it) },
                onTextLayout = { textLayoutResult = it },
                // 검색 패널이 열려 있고 쿼리가 있을 때 전체 매칭 노란 하이라이트 적용
                // 현재 매칭(currentMatchStart)은 BasicTextField 의 selection 파란색이 표시
                visualTransformation = if (vm.showFindPanel && vm.findQuery.isNotEmpty()) {
                    SearchHighlightTransformation(vm.findQuery, vm.currentMatchStart)
                } else {
                    VisualTransformation.None
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onKeyEvent { e ->
                        if (e.type == KeyEventType.KeyDown) when {
                            e.isCtrlPressed && e.key == Key.Z -> { vm.undo(); true }
                            e.isCtrlPressed && e.key == Key.Y -> { vm.redo(); true }
                            e.isCtrlPressed && e.key == Key.F -> {
                                vm.showFindPanel = true; vm.showReplaceRow = false; true
                            }
                            e.isCtrlPressed && e.key == Key.H -> {
                                vm.showFindPanel = true; vm.showReplaceRow = true; true
                            }
                            e.key == Key.F3 && e.isShiftPressed -> { vm.findPrevious(); true }
                            e.key == Key.F3 -> { vm.findNext(); true }
                            else -> false
                        } else false
                    },
                textStyle = TextStyle(
                    fontSize = vm.effectiveFontSize.sp,
                    fontFamily = fontFamily,
                    color = Color(0xFF1A1A1A)
                ),
                cursorBrush = SolidColor(Color(0xFF5B8DEF)),
            )
        }

        VerticalScrollbar(
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
            adapter = rememberScrollbarAdapter(scrollState)
        )
    }
}

@Composable
private fun StatusBar(line: Int, column: Int) {
    Surface(color = Color(0xFFF5F5F5), elevation = 0.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = LocalizationService.format("statusLine", line, column),
                style = TextStyle(fontSize = 11.sp, color = Color(0xFF888888))
            )
        }
    }
}
