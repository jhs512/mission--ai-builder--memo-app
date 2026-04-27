package com.bum

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop

@Composable
fun App(state: AppState, modifier: Modifier = Modifier) {
    LaunchedEffect(state.textState) {
        snapshotFlow { state.textState.text.toString() }
            .drop(1)
            .collectLatest {
                if (!state.suppressModified) state.isModified = true
            }
    }

    val colorScheme = if (state.isDarkTheme) darkColorScheme() else lightColorScheme()
    val verticalScrollState = rememberScrollState()

    MaterialTheme(colorScheme = colorScheme, typography = pretendardTypography()) {
        Column(modifier.fillMaxSize()) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    EditorPanel(
                        state = state,
                        scrollState = verticalScrollState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                    if (state.showFindReplace) {
                        FindReplacePanel(state = state, modifier = Modifier.fillMaxWidth())
                    }
                }
                if (state.showMinimap) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    Minimap(
                        text = state.textState.text.toString(),
                        scrollState = verticalScrollState,
                        viewportHeightPx = state.editorViewportHeight,
                        modifier = Modifier.width(100.dp).fillMaxHeight(),
                    )
                }
            }
            StatusBar(state = state, modifier = Modifier.fillMaxWidth())
        }

        state.pendingConfirm?.let { confirm ->
            Dialog(onDismissRequest = { confirm.onResult(ConfirmResult.CANCEL) }) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "메모장",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "\"${confirm.filename}\"의 변경 내용을 저장하시겠습니까?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(onClick = { confirm.onResult(ConfirmResult.SAVE) }) {
                                Text("저장")
                            }
                            OutlinedButton(onClick = { confirm.onResult(ConfirmResult.DISCARD) }) {
                                Text("저장 안 함")
                            }
                            TextButton(onClick = { confirm.onResult(ConfirmResult.CANCEL) }) {
                                Text("취소")
                            }
                        }
                    }
                }
            }
        }
    }
}

fun handleNew(state: AppState) {
    if (!state.isModified) { doNew(state); return }
    state.pendingConfirm = PendingConfirm(state.currentFileName) { result ->
        state.pendingConfirm = null
        when (result) {
            ConfirmResult.SAVE -> { performSave(state); doNew(state) }
            ConfirmResult.DISCARD -> doNew(state)
            ConfirmResult.CANCEL -> {}
        }
    }
}

private fun doNew(state: AppState) {
    state.suppressModified = true
    state.textState.setTextAndPlaceCursorAtEnd("")
    state.currentFilePath = null
    state.currentFileName = "제목 없음"
    state.isModified = false
    state.suppressModified = false
    state.showFindReplace = false
}

fun handleOpen(state: AppState) {
    if (!state.isModified) { doOpen(state); return }
    state.pendingConfirm = PendingConfirm(state.currentFileName) { result ->
        state.pendingConfirm = null
        when (result) {
            ConfirmResult.SAVE -> { performSave(state); doOpen(state) }
            ConfirmResult.DISCARD -> doOpen(state)
            ConfirmResult.CANCEL -> {}
        }
    }
}

private fun doOpen(state: AppState) {
    val (path, name, content) = state.fileOps.openFile() ?: return
    loadContent(state, path, name, content)
}

fun handleOpenPath(state: AppState, path: String, name: String) {
    if (!state.isModified) { doOpenPath(state, path, name); return }
    state.pendingConfirm = PendingConfirm(state.currentFileName) { result ->
        state.pendingConfirm = null
        when (result) {
            ConfirmResult.SAVE -> { performSave(state); doOpenPath(state, path, name) }
            ConfirmResult.DISCARD -> doOpenPath(state, path, name)
            ConfirmResult.CANCEL -> {}
        }
    }
}

private fun doOpenPath(state: AppState, path: String, name: String) {
    val content = state.fileOps.readFile(path) ?: run {
        state.recentFiles.removeAll { it.first == path }
        state.prefs.saveRecentFiles(state.recentFiles.toList())
        return
    }
    loadContent(state, path, name, content)
}

private fun loadContent(state: AppState, path: String, name: String, content: String) {
    state.suppressModified = true
    state.textState.setTextAndPlaceCursorAtEnd(content)
    state.currentFilePath = path
    state.currentFileName = name
    state.isModified = false
    state.suppressModified = false
    state.addRecentFile(path, name)
}

fun performSave(state: AppState) {
    val path = state.currentFilePath
    if (path == null) {
        performSaveAs(state)
    } else {
        if (state.fileOps.saveFile(path, state.textState.text.toString())) {
            state.isModified = false
        }
    }
}

fun performSaveAs(state: AppState) {
    val (newPath, name) = state.fileOps.saveFileAs(state.textState.text.toString()) ?: return
    state.currentFilePath = newPath
    state.currentFileName = name
    state.isModified = false
    state.addRecentFile(newPath, name)
}