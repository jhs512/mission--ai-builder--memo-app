package com.back.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.back.data.Category
import com.back.data.Note
import com.back.data.NoteRepository
import com.back.ui.components.EditorPane
import com.back.ui.components.MinimapPane
import com.back.ui.components.NoteList
import com.back.ui.components.OGData
import com.back.ui.components.PasswordDialog
import com.back.ui.components.PasswordDialogMode
import com.back.ui.components.Sidebar
import com.back.ui.components.TopBar
import com.back.ui.theme.LocalMemoPalette
import com.back.ui.theme.RichTextState
import com.back.ui.theme.ThemeState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private val URL_REGEX = Regex("""https?://\S{5,}""")

@OptIn(FlowPreview::class)
@Composable
fun MainScreen(
    themeState: ThemeState,
    repository: NoteRepository,
    isRecording: Boolean = false,
    onToggleRecording: () -> Unit = {},
    onAttachFile: () -> Unit = {},
    insertTextFlow: SharedFlow<String>? = null,
    attachmentFlow: SharedFlow<String>? = null,
    renderAttachment: @Composable (filename: String, onRemove: () -> Unit) -> Unit = { _, _ -> },
    onInsertLocation: () -> Unit = {},
    fetchOGData: (suspend (String) -> OGData?)? = null,
    onOpenUrl: (String) -> Unit = {},
    onPrint: (content: String, title: String) -> Unit = { _, _ -> },
) {
    val palette = LocalMemoPalette.current
    val scope = rememberCoroutineScope()
    val richState = remember { RichTextState() }

    var folderOpen by remember { mutableStateOf(true) }
    var noteListOpen by remember { mutableStateOf(true) }
    var minimapOpen by remember { mutableStateOf(true) }
    var categories by remember { mutableStateOf(listOf<Category>()) }
    var notes by remember { mutableStateOf(listOf<Note>()) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedNoteId by remember { mutableStateOf<Long?>(null) }
    var selectedNoteCategoryId by remember { mutableStateOf<Long?>(null) }

    // Dirty tracking — true once user actually edits (skip first emission)
    var noteIsDirty by remember { mutableStateOf(false) }

    // Trash view
    var viewTrash by remember { mutableStateOf(false) }
    var trashedNotes by remember { mutableStateOf(listOf<Note>()) }
    var trashCount by remember { mutableStateOf(0) }

    // URL preview state
    val urlPreviews = remember { mutableStateMapOf<String, OGData>() }
    val dismissedUrls = remember { mutableSetOf<String>() }

    // Lock dialog state
    var lockDialogNote by remember { mutableStateOf<Note?>(null) }
    var lockDialogMode by remember { mutableStateOf(PasswordDialogMode.LOCK) }
    var lockDialogError by remember { mutableStateOf<String?>(null) }

    fun currentNote() = notes.find { it.id == selectedNoteId }

    suspend fun refreshNotes() {
        notes = if (selectedCategoryId == null) repository.getAllNotes()
        else repository.getNotesByCategory(selectedCategoryId!!)
    }

    suspend fun refreshTrash() {
        trashedNotes = repository.getTrashedNotes()
        trashCount = trashedNotes.size
    }

    // ── Sync theme ────────────────────────────────────────────────────────
    LaunchedEffect(themeState.isDark) { richState.updateTheme(themeState.isDark) }

    // ── Insert text (recording) ───────────────────────────────────────────
    LaunchedEffect(insertTextFlow) {
        insertTextFlow?.collect { richState.insertAtCursor(it) }
    }

    // ── Collect attachments ───────────────────────────────────────────────
    LaunchedEffect(attachmentFlow) {
        attachmentFlow?.collect { richState.addAttachment(it) }
    }

    // ── Initial load ──────────────────────────────────────────────────────
    LaunchedEffect(Unit) {
        repository.purgeExpiredTrash()
        categories = repository.getAllCategories()
        refreshNotes()
        refreshTrash()
        notes.firstOrNull()?.let { note ->
            selectedNoteId = note.id
            selectedNoteCategoryId = note.categoryId
            if (!note.isLocked) richState.load(note.content, note.richData)
        }
    }

    // ── Dirty flag + Auto-save (debounced) ───────────────────────────────
    LaunchedEffect(selectedNoteId) {
        noteIsDirty = false
        val id = selectedNoteId ?: return@LaunchedEffect

        // Set dirty immediately on any text change (before debounce)
        // so saveCurrentNote() works even if user switches notes within 600ms
        launch {
            snapshotFlow { richState.text }
                .drop(1)
                .collect { noteIsDirty = true }
        }

        // Auto-save after user pauses typing
        snapshotFlow {
            Triple(richState.text, richState.colorSpans.toList(), richState.highlightSpans.toList())
        }
            .drop(1)
            .debounce(600L)
            .collectLatest { (text, _, _) ->
                if (currentNote()?.isLocked == true) return@collectLatest
                repository.updateNote(id, text, richState.serializeSpans())
                refreshNotes()
                refreshTrash()
            }
    }

    // ── URL preview detection (debounced) ─────────────────────────────────
    if (fetchOGData != null) {
        LaunchedEffect(Unit) {
            snapshotFlow { richState.text }
                .debounce(1_500L)
                .collectLatest { text ->
                    val urls = URL_REGEX.findAll(text)
                        .map { it.value.trimEnd('.', ',', ')', ']', '"') }
                        .filter { it !in dismissedUrls && it !in urlPreviews }
                        .take(3)
                        .toList()
                    for (url in urls) {
                        val data = fetchOGData(url)
                        if (data != null) urlPreviews[url] = data
                    }
                }
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────

    fun onInsertTimestamp() {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        richState.insertAtCursor(
            "%d-%02d-%02d %02d:%02d".format(now.year, now.monthNumber, now.dayOfMonth, now.hour, now.minute)
        )
    }

    fun saveCurrentNote() {
        if (!noteIsDirty) return
        val id = selectedNoteId ?: return
        if (currentNote()?.isLocked == true) return
        // Capture text/spans NOW before any coroutine suspension or richState.load()
        // can overwrite richState with another note's content.
        val text = richState.text
        val spans = richState.serializeSpans()
        scope.launch {
            repository.updateNote(id, text, spans)
            noteIsDirty = false
        }
    }

    fun onSelectNote(note: Note) {
        if (note.isLocked) {
            lockDialogNote = note
            lockDialogMode = PasswordDialogMode.UNLOCK
            lockDialogError = null
            return
        }
        scope.launch {
            saveCurrentNote()
            selectedNoteId = note.id
            selectedNoteCategoryId = note.categoryId
            richState.load(note.content, note.richData)
            urlPreviews.clear()
            refreshNotes()
        }
    }

    fun onNewNote() {
        scope.launch {
            saveCurrentNote()
            val created = repository.createNote(categoryId = selectedCategoryId)
            viewTrash = false
            refreshNotes()
            refreshTrash()
            selectedNoteId = created.id
            selectedNoteCategoryId = created.categoryId
            richState.load("", null)
            urlPreviews.clear()
            noteIsDirty = false
        }
    }

    fun onDeleteNote(noteId: Long) {
        scope.launch {
            repository.moveToTrash(noteId)
            refreshNotes()
            refreshTrash()
            if (selectedNoteId == noteId) {
                val next = notes.firstOrNull()
                selectedNoteId = next?.id
                selectedNoteCategoryId = next?.categoryId
                if (next?.isLocked == false) richState.load(next.content, next.richData)
                else richState.load("", null)
                urlPreviews.clear()
                noteIsDirty = false
            }
        }
    }

    fun onViewTrash() {
        viewTrash = true
        selectedCategoryId = null
        selectedNoteId = null
        richState.load("", null)
        urlPreviews.clear()
        noteIsDirty = false
    }

    fun onRestoreNote(noteId: Long) {
        scope.launch {
            repository.restoreNote(noteId)
            refreshNotes()
            refreshTrash()
            if (viewTrash) {
                trashedNotes = trashedNotes.filter { it.id != noteId }
                trashCount = trashedNotes.size
            }
        }
    }

    fun onEmptyTrash() {
        scope.launch {
            repository.emptyTrash()
            refreshTrash()
            if (viewTrash) {
                richState.load("", null)
                urlPreviews.clear()
            }
        }
    }

    fun onPermanentlyDeleteFromTrash(noteId: Long) {
        scope.launch {
            repository.deleteNote(noteId)
            refreshTrash()
        }
    }

    fun onSelectCategory(categoryId: Long?) {
        scope.launch {
            viewTrash = false
            selectedCategoryId = categoryId
            refreshNotes()
            val first = notes.firstOrNull()
            if (selectedNoteId != first?.id) {
                saveCurrentNote()
                selectedNoteId = first?.id
                selectedNoteCategoryId = first?.categoryId
                if (first?.isLocked == false) richState.load(first.content, first.richData)
                else richState.load("", null)
                urlPreviews.clear()
                noteIsDirty = false
            }
        }
    }

    fun onAddCategory(name: String) {
        scope.launch { repository.createCategory(name); categories = repository.getAllCategories() }
    }

    fun onDeleteCategory(id: Long) {
        scope.launch {
            repository.deleteCategory(id)
            categories = repository.getAllCategories()
            if (selectedCategoryId == id) onSelectCategory(null)
            else refreshNotes()
        }
    }

    fun onNoteCategoryChange(categoryId: Long?) {
        scope.launch {
            selectedNoteId?.let { id ->
                repository.updateNoteCategory(id, categoryId)
                selectedNoteCategoryId = categoryId
                refreshNotes()
            }
        }
    }

    fun onToggleLock() {
        val note = currentNote() ?: return
        lockDialogError = null
        if (note.isLocked) {
            lockDialogNote = note
            lockDialogMode = PasswordDialogMode.UNLOCK
        } else {
            lockDialogNote = note
            lockDialogMode = PasswordDialogMode.LOCK
        }
    }

    fun onPasswordConfirm(password: String) {
        val note = lockDialogNote ?: return
        scope.launch {
            when (lockDialogMode) {
                PasswordDialogMode.LOCK -> {
                    repository.lockNote(note.id, richState.text, richState.serializeSpans(), password)
                    lockDialogNote = null
                    refreshNotes()
                    richState.load("", null)
                    noteIsDirty = false
                }
                PasswordDialogMode.UNLOCK -> {
                    val result = repository.unlockNote(note.id, password)
                    if (result != null) {
                        val (content, richData) = result
                        selectedNoteId = note.id
                        selectedNoteCategoryId = note.categoryId
                        richState.load(content, richData)
                        lockDialogNote = null
                        urlPreviews.clear()
                        noteIsDirty = false
                        refreshNotes()
                    } else {
                        lockDialogError = "비밀번호가 틀렸습니다"
                    }
                }
            }
        }
    }

    fun onPrintNote() {
        val title = currentNote()?.title ?: "메모"
        onPrint(richState.text, title)
    }

    // ── UI ────────────────────────────────────────────────────────────────
    Column(Modifier.fillMaxSize().background(palette.editor)) {
        TopBar(
            themeState = themeState,
            folderOpen = folderOpen,
            onToggleFolder = { folderOpen = !folderOpen },
            noteListOpen = noteListOpen,
            onToggleNoteList = { noteListOpen = !noteListOpen },
            onNewNote = ::onNewNote,
            pendingColor = richState.pendingColor,
            onApplyColor = { richState.applyColor(it) },
            pendingHighlight = richState.pendingHighlight,
            onApplyHighlight = { richState.applyHighlight(it) },
            isBoldActive = richState.isBoldActive,
            onApplyBold = { richState.applyBold() },
            isItalicActive = richState.isItalicActive,
            onApplyItalic = { richState.applyItalic() },
            isUnderlineActive = richState.isUnderlineActive,
            onApplyUnderline = { richState.applyUnderline() },
            isStrikethroughActive = richState.isStrikethroughActive,
            onApplyStrikethrough = { richState.applyStrikethrough() },
            isRecording = isRecording,
            onToggleRecording = onToggleRecording,
            onAttachFile = onAttachFile,
            onInsertTimestamp = ::onInsertTimestamp,
            onInsertLocation = onInsertLocation,
            isCurrentNoteLocked = currentNote()?.isLocked == true,
            onToggleLock = ::onToggleLock,
            onPrint = ::onPrintNote,
            minimapOpen = minimapOpen,
            onToggleMinimap = { minimapOpen = !minimapOpen },
        )
        HorizontalBorder()
        Row(Modifier.fillMaxSize()) {
            CollapsiblePanel(folderOpen) {
                Sidebar(
                    categories = categories,
                    selectedCategoryId = if (viewTrash) -1L else selectedCategoryId,
                    onSelectCategory = ::onSelectCategory,
                    onAddCategory = ::onAddCategory,
                    onDeleteCategory = ::onDeleteCategory,
                    viewTrash = viewTrash,
                    trashCount = trashCount,
                    onViewTrash = ::onViewTrash,
                    onEmptyTrash = ::onEmptyTrash,
                )
                VerticalBorder()
            }
            CollapsiblePanel(noteListOpen) {
                if (viewTrash) {
                    NoteList(
                        notes = trashedNotes,
                        selectedId = selectedNoteId,
                        onSelect = { note ->
                            selectedNoteId = note.id
                            selectedNoteCategoryId = note.categoryId
                            if (!note.isLocked) richState.load(note.content, note.richData)
                        },
                        onDelete = ::onPermanentlyDeleteFromTrash,
                        isTrashView = true,
                        onRestore = ::onRestoreNote,
                        onEmptyTrash = ::onEmptyTrash,
                    )
                } else {
                    NoteList(
                        notes = notes,
                        selectedId = selectedNoteId,
                        onSelect = ::onSelectNote,
                        onDelete = ::onDeleteNote,
                    )
                }
                VerticalBorder()
            }
            EditorPane(
                richState = richState,
                categories = categories,
                noteCategoryId = selectedNoteCategoryId,
                onCategoryChange = ::onNoteCategoryChange,
                noteId = selectedNoteId,
                onToggleRecording = onToggleRecording,
                onInsertTimestamp = ::onInsertTimestamp,
                onInsertLocation = onInsertLocation,
                renderAttachment = renderAttachment,
                urlPreviews = urlPreviews.values.toList(),
                onDismissUrlPreview = { url -> dismissedUrls.add(url); urlPreviews.remove(url) },
                onOpenUrl = onOpenUrl,
                modifier = Modifier.weight(1f),
            )
            CollapsiblePanel(minimapOpen) {
                VerticalBorder()
                MinimapPane(
                    text = richState.text,
                    colorSpans = richState.colorSpans.toList(),
                    highlightSpans = richState.highlightSpans.toList(),
                )
            }
        }
    }

    // ── Password dialog ───────────────────────────────────────────────────
    lockDialogNote?.let {
        PasswordDialog(
            mode = lockDialogMode,
            externalError = lockDialogError,
            onConfirm = ::onPasswordConfirm,
            onDismiss = { lockDialogNote = null; lockDialogError = null },
        )
    }
}

@Composable
private fun CollapsiblePanel(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = expandHorizontally(tween(220)) + fadeIn(tween(220)),
        exit = shrinkHorizontally(tween(180)) + fadeOut(tween(180)),
    ) {
        Row { content() }
    }
}

@Composable
private fun VerticalBorder() {
    val palette = LocalMemoPalette.current
    Box(Modifier.width(1.dp).fillMaxHeight().background(palette.border))
}

@Composable
private fun HorizontalBorder() {
    val palette = LocalMemoPalette.current
    Box(Modifier.height(1.dp).fillMaxWidth().background(palette.border))
}
