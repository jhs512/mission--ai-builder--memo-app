package com.bum

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

interface FileOperations {
    fun openFile(): Triple<String, String, String>?
    fun readFile(path: String): String?
    fun saveFile(path: String, content: String): Boolean
    fun saveFileAs(content: String): Pair<String, String>?
}

interface PreferencesManager {
    fun loadRecentFiles(): List<Pair<String, String>>
    fun saveRecentFiles(files: List<Pair<String, String>>)
    fun loadFontSize(): Float
    fun saveFontSize(size: Float)
    fun loadWordWrap(): Boolean
    fun saveWordWrap(value: Boolean)
    fun loadDarkTheme(): Boolean
    fun saveDarkTheme(value: Boolean)
    fun loadMinimap(): Boolean
    fun saveMinimap(value: Boolean)
}

enum class ConfirmResult { SAVE, DISCARD, CANCEL }

data class PendingConfirm(val filename: String, val onResult: (ConfirmResult) -> Unit)

class AppState(val fileOps: FileOperations, val prefs: PreferencesManager) {
    val textState = TextFieldState()

    var currentFilePath: String? by mutableStateOf(null)
    var currentFileName: String by mutableStateOf("제목 없음")
    var isModified: Boolean by mutableStateOf(false)
    var suppressModified: Boolean = false
    var pendingConfirm: PendingConfirm? by mutableStateOf(null)

    var showFindReplace: Boolean by mutableStateOf(false)
    var isFindMode: Boolean by mutableStateOf(true)
    var findQuery: String by mutableStateOf("")
    var replaceQuery: String by mutableStateOf("")
    var matchCase: Boolean by mutableStateOf(false)
    var findScrollTrigger: Int by mutableStateOf(0)

    var fontSize: Float by mutableStateOf(prefs.loadFontSize())
    var wordWrap: Boolean by mutableStateOf(prefs.loadWordWrap())
    var isDarkTheme: Boolean by mutableStateOf(prefs.loadDarkTheme())
    var showMinimap: Boolean by mutableStateOf(prefs.loadMinimap())
    var editorViewportHeight: Float by mutableStateOf(0f)
    val recentFiles = mutableStateListOf<Pair<String, String>>().also {
        it.addAll(prefs.loadRecentFiles())
    }

    val windowTitle: String
        get() = "${if (isModified) "*" else ""}$currentFileName — 메모장"

    fun addRecentFile(path: String, name: String) {
        recentFiles.removeAll { it.first == path }
        recentFiles.add(0, Pair(path, name))
        while (recentFiles.size > 5) recentFiles.removeAt(recentFiles.lastIndex)
        prefs.saveRecentFiles(recentFiles.toList())
    }

    fun increaseFontSize() {
        fontSize = (fontSize + 2f).coerceAtMost(72f)
        prefs.saveFontSize(fontSize)
    }

    fun decreaseFontSize() {
        fontSize = (fontSize - 2f).coerceAtLeast(8f)
        prefs.saveFontSize(fontSize)
    }

    fun resetFontSize() {
        fontSize = 15f
        prefs.saveFontSize(fontSize)
    }

    fun toggleWordWrap() {
        wordWrap = !wordWrap
        prefs.saveWordWrap(wordWrap)
    }

    fun toggleDarkTheme() {
        isDarkTheme = !isDarkTheme
        prefs.saveDarkTheme(isDarkTheme)
    }

    fun toggleMinimap() {
        showMinimap = !showMinimap
        prefs.saveMinimap(showMinimap)
    }
}
