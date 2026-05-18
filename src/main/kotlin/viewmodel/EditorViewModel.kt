package viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import model.DocumentState
import service.LocalizationService
import service.SearchResult
import service.SearchService
import service.SettingsService
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class UnsavedDialogTrigger { New, Open, Exit }

class EditorViewModel {
    // ── 문서 상태 ─────────────────────────────────────────────────────────────
    var textValue by mutableStateOf(TextFieldValue(""))
        private set
    var doc by mutableStateOf(DocumentState())
        private set

    // ── UI 상태 ───────────────────────────────────────────────────────────────
    var wordWrap by mutableStateOf(SettingsService.wordWrap)
    var zoomLevel by mutableStateOf(SettingsService.zoomLevel)
    var showStatusBar by mutableStateOf(SettingsService.showStatusBar)
    var showSidebar by mutableStateOf(SettingsService.showSidebar)
    var showMinimap by mutableStateOf(SettingsService.showMinimap)
    var fontFamily by mutableStateOf(SettingsService.fontFamily)
    var baseFontSize by mutableStateOf(SettingsService.fontSize)
    val effectiveFontSize get() = baseFontSize * zoomLevel

    // ── 사이드바 상태 ─────────────────────────────────────────────────────────
    var memoDirectory by mutableStateOf(SettingsService.memoDirectory)
    val memoFiles = mutableStateListOf<File>()

    // ── 검색 패널 상태 ────────────────────────────────────────────────────────
    var showFindPanel by mutableStateOf(false)
    var showReplaceRow by mutableStateOf(false)
    var findQuery by mutableStateOf("")
    var replaceText by mutableStateOf("")
    var noMatch by mutableStateOf(false)
    var lastSearchIndex by mutableStateOf(0)
    // 현재 선택된 매칭 위치 (-1 = 없음) — VisualTransformation 에서 다른 매칭과 구분에 사용
    var currentMatchStart by mutableStateOf(-1)
        private set

    // ── 미저장 변경 다이얼로그 상태 ───────────────────────────────────────────
    var showUnsavedDialog by mutableStateOf(false)
    var unsavedDialogTrigger: UnsavedDialogTrigger? = null
    private var pendingOpenFile: File? = null

    // ── 오류 다이얼로그 상태 ──────────────────────────────────────────────────
    var errorMessage by mutableStateOf<String?>(null)

    // ── Undo / Redo ───────────────────────────────────────────────────────────
    private val undoStack = ArrayDeque<TextFieldValue>()
    private val redoStack = ArrayDeque<TextFieldValue>()
    private var isUndoRedo = false
    private var loadedContent = ""

    // ── 사이드바 파일 관리 ────────────────────────────────────────────────────
    // init 보다 먼저 선언해야 refreshFiles() 호출 시 NPE 방지
    private val previewCache = mutableMapOf<String, String>()

    init {
        LocalizationService.language = SettingsService.language
        doc = doc.copy(fileName = LocalizationService.get("untitled"))
        ensureMemoDirectory()
        refreshFiles()
    }

    fun ensureMemoDirectory() {
        File(memoDirectory).mkdirs()
    }

    fun refreshFiles() {
        previewCache.clear()
        memoFiles.clear()
        File(memoDirectory)
            .listFiles { f -> f.isFile && f.extension.equals("txt", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.let { memoFiles.addAll(it) }
    }

    // 파일 미리보기: 디스크 I/O를 캐싱해서 매 리컴포지션마다 읽지 않도록
    fun filePreview(file: File): String {
        return previewCache.getOrPut(file.absolutePath) {
            try {
                file.bufferedReader(Charsets.UTF_8).use { it.readLine() ?: "" }.take(60)
            } catch (_: Exception) { "" }
        }
    }

    // ── 편집 반영 ─────────────────────────────────────────────────────────────
    fun onTextChange(new: TextFieldValue) {
        if (!isUndoRedo && new.text != textValue.text) {
            if (undoStack.size >= 500) undoStack.removeFirst()
            undoStack.addLast(textValue)
            redoStack.clear()
        }
        textValue = new
        doc = doc.copy(
            content = new.text,
            isDirty = new.text != (if (doc.filePath == null) "" else loadedContent)
        )
        updateCursorPosition()
    }

    fun updateCursorPosition() {
        val text = textValue.text
        val pos = textValue.selection.start.coerceIn(0, text.length)
        val before = text.substring(0, pos)
        val line = before.count { it == '\n' } + 1
        val col = pos - before.lastIndexOf('\n')
        doc = doc.copy(cursorLine = line, cursorColumn = col)
    }

    fun windowTitle(): String {
        val dirty = if (doc.isDirty) "* " else ""
        return "$dirty${doc.fileName} - ${LocalizationService.get("appTitle")}"
    }

    // ── Undo / Redo ───────────────────────────────────────────────────────────
    fun undo() {
        if (undoStack.isEmpty()) return
        isUndoRedo = true
        redoStack.addFirst(textValue)
        textValue = undoStack.removeLast()
        doc = doc.copy(content = textValue.text, isDirty = textValue.text != loadedContent)
        isUndoRedo = false
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        isUndoRedo = true
        undoStack.addLast(textValue)
        textValue = redoStack.removeFirst()
        doc = doc.copy(content = textValue.text, isDirty = textValue.text != loadedContent)
        isUndoRedo = false
    }

    // ── 파일 작업 ─────────────────────────────────────────────────────────────
    fun requestNew() {
        if (doc.isDirty) { unsavedDialogTrigger = UnsavedDialogTrigger.New; showUnsavedDialog = true }
        else doNew()
    }

    fun requestOpen(file: File? = null) {
        if (doc.isDirty) {
            pendingOpenFile = file
            unsavedDialogTrigger = UnsavedDialogTrigger.Open
            showUnsavedDialog = true
        } else doOpen(file)
    }

    fun requestExit(): Boolean {
        if (doc.isDirty) {
            unsavedDialogTrigger = UnsavedDialogTrigger.Exit
            showUnsavedDialog = true
            return false
        }
        return true
    }

    fun doNew() {
        loadedContent = ""
        textValue = TextFieldValue("")
        undoStack.clear(); redoStack.clear()
        doc = DocumentState(fileName = LocalizationService.get("untitled"))
    }

    fun doOpen(file: File? = null) {
        val target = file ?: return
        try {
            val text = target.readText(Charsets.UTF_8)
            loadedContent = text
            textValue = TextFieldValue(text)
            undoStack.clear(); redoStack.clear()
            doc = DocumentState(
                content = text,
                filePath = target.absolutePath,
                fileName = target.name,
                isDirty = false
            )
        } catch (e: Exception) {
            errorMessage = LocalizationService.format("openError", e.message ?: "")
        }
    }

    fun save(): Boolean {
        val path = doc.filePath ?: return false
        return saveToPath(File(path))
    }

    fun saveToPath(file: File): Boolean {
        val target = if (file.extension.equals("txt", ignoreCase = true)) file
                     else File("${file.path}.txt")
        return try {
            target.writeText(doc.content, Charsets.UTF_8)
            loadedContent = doc.content
            doc = doc.copy(filePath = target.absolutePath, fileName = target.name, isDirty = false)
            // 메모 폴더 내 저장이면 해당 파일 캐시 무효화 후 사이드바 새로고침
            if (target.parentFile?.absolutePath == File(memoDirectory).absolutePath) {
                previewCache.remove(target.absolutePath)
                refreshFiles()
            }
            true
        } catch (e: Exception) {
            errorMessage = LocalizationService.format("saveError", e.message ?: "")
            false
        }
    }

    // ── 미저장 다이얼로그 결과 처리 ───────────────────────────────────────────
    fun onUnsavedSave(saveFile: File?) {
        showUnsavedDialog = false
        if (saveFile != null) saveToPath(saveFile)
        else if (doc.filePath != null) save()
        else return
        proceedAfterUnsaved()
    }

    fun onUnsavedDontSave() {
        showUnsavedDialog = false
        proceedAfterUnsaved()
    }

    fun onUnsavedCancel() {
        showUnsavedDialog = false
        unsavedDialogTrigger = null
        pendingOpenFile = null
    }

    private fun proceedAfterUnsaved() {
        when (unsavedDialogTrigger) {
            UnsavedDialogTrigger.New -> doNew()
            UnsavedDialogTrigger.Open -> doOpen(pendingOpenFile)
            UnsavedDialogTrigger.Exit -> { /* 호출자가 처리 */ }
            null -> {}
        }
        unsavedDialogTrigger = null
        pendingOpenFile = null
    }

    // ── 날짜/시간 삽입 ────────────────────────────────────────────────────────
    fun insertDateTime() {
        val dt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        val pos = textValue.selection.start.coerceIn(0, textValue.text.length)
        val newText = textValue.text.substring(0, pos) + dt + textValue.text.substring(pos)
        onTextChange(textValue.copy(text = newText))
    }

    // ── 검색 / 바꾸기 ─────────────────────────────────────────────────────────

    // 검색어가 바뀔 때 처음부터 다시 검색 (실시간 반영용)
    fun findFirst() {
        if (findQuery.isEmpty()) { clearSearch(); return }
        val result = SearchService.findNext(doc.content, findQuery, 0)
        noMatch = result == null
        if (result != null) {
            lastSearchIndex = result.index
            applySelection(result)
        } else {
            currentMatchStart = -1
        }
    }

    fun clearSearch() {
        noMatch = false
        currentMatchStart = -1
    }

    fun findNext(): SearchResult? {
        // 현재 선택 끝에서 검색 시작 → 같은 결과 반복 방지
        val selEnd = textValue.selection.max.coerceIn(0, doc.content.length)
        val from = if (selEnd > 0) selEnd else 0
        val result = SearchService.findNext(doc.content, findQuery, from)
        noMatch = result == null && findQuery.isNotEmpty()
        if (result != null) {
            lastSearchIndex = result.index
            applySelection(result)
        }
        return result
    }

    fun findPrevious(): SearchResult? {
        val from = textValue.selection.start.coerceIn(0, doc.content.length)
        val result = SearchService.findPrevious(doc.content, findQuery, from)
        noMatch = result == null && findQuery.isNotEmpty()
        if (result != null) {
            lastSearchIndex = result.index
            applySelection(result)
        }
        return result
    }

    // selection 변경은 undo 스택/dirty 상태에 영향 없이 textValue만 업데이트
    private fun applySelection(result: SearchResult) {
        currentMatchStart = result.index
        textValue = textValue.copy(
            selection = TextRange(result.index, result.index + result.length)
        )
    }

    fun replaceOne(): SearchResult? {
        val result = SearchService.findNext(doc.content, findQuery, lastSearchIndex, wrapAround = false)
            ?: return null
        val newText = doc.content.substring(0, result.index) + replaceText +
                doc.content.substring(result.index + result.length)
        onTextChange(TextFieldValue(newText))
        lastSearchIndex = result.index + replaceText.length
        return result
    }

    fun replaceAll() {
        val (newText, _) = SearchService.replaceAll(doc.content, findQuery, replaceText)
        onTextChange(TextFieldValue(newText))
    }

    // ── 설정 저장 ─────────────────────────────────────────────────────────────
    fun persistSettings() {
        SettingsService.language = LocalizationService.language
        SettingsService.wordWrap = wordWrap
        SettingsService.zoomLevel = zoomLevel
        SettingsService.showStatusBar = showStatusBar
        SettingsService.showSidebar = showSidebar
        SettingsService.showMinimap = showMinimap
        SettingsService.fontFamily = fontFamily
        SettingsService.fontSize = baseFontSize
        SettingsService.memoDirectory = memoDirectory
    }

    fun setLanguage(lang: String) {
        LocalizationService.language = lang
        if (doc.filePath == null) doc = doc.copy(fileName = LocalizationService.get("untitled"))
        persistSettings()
    }
}
