package com.bum

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import javax.swing.JFrame

fun main() = application {
    val windowState = rememberWindowState(size = DpSize(900.dp, 650.dp))

    Window(
        onCloseRequest = {},
        state = windowState,
        title = "메모장",
    ) {
        val prefs = remember { DesktopPreferencesManager() }
        val fileOps = remember { DesktopFileOperations(window) }
        val state = remember { AppState(fileOps, prefs) }

        SideEffect {
            window.title = state.windowTitle
        }

        DisposableEffect(Unit) {
            window.defaultCloseOperation = JFrame.DO_NOTHING_ON_CLOSE
            val adapter = object : WindowAdapter() {
                override fun windowClosing(e: WindowEvent) = handleClose(state) { exitApplication() }
            }
            window.addWindowListener(adapter)
            onDispose { window.removeWindowListener(adapter) }
        }

        MenuBar {
            Menu("파일", mnemonic = 'F') {
                Item("새 파일", shortcut = KeyShortcut(Key.N, ctrl = true)) {
                    handleNew(state)
                }
                Item("열기...", shortcut = KeyShortcut(Key.O, ctrl = true)) {
                    handleOpen(state)
                }
                Menu("최근 파일") {
                    if (state.recentFiles.isEmpty()) {
                        Item("(없음)", enabled = false) {}
                    } else {
                        state.recentFiles.forEach { (path, name) ->
                            Item(name) { handleOpenPath(state, path, name) }
                        }
                    }
                }
                Separator()
                Item("저장", shortcut = KeyShortcut(Key.S, ctrl = true)) {
                    performSave(state)
                }
                Item("다른 이름으로 저장...", shortcut = KeyShortcut(Key.S, ctrl = true, shift = true)) {
                    performSaveAs(state)
                }
                Separator()
                Item("종료") { handleClose(state) { exitApplication() } }
            }
            Menu("편집", mnemonic = 'E') {
                Item(
                    "실행 취소",
                    shortcut = KeyShortcut(Key.Z, ctrl = true),
                    enabled = state.textState.undoState.canUndo,
                ) { state.textState.undoState.undo() }
                Item(
                    "다시 실행",
                    shortcut = KeyShortcut(Key.Y, ctrl = true),
                    enabled = state.textState.undoState.canRedo,
                ) { state.textState.undoState.redo() }
                Separator()
                Item("찾기...", shortcut = KeyShortcut(Key.F, ctrl = true)) {
                    state.isFindMode = true
                    state.showFindReplace = true
                }
                Item("바꾸기...", shortcut = KeyShortcut(Key.H, ctrl = true)) {
                    state.isFindMode = false
                    state.showFindReplace = true
                }
            }
            Menu("보기", mnemonic = 'V') {
                CheckboxItem(
                    text = "줄 바꿈",
                    checked = state.wordWrap,
                    onCheckedChange = { state.toggleWordWrap() },
                )
                CheckboxItem(
                    text = "다크 테마",
                    checked = state.isDarkTheme,
                    onCheckedChange = { state.toggleDarkTheme() },
                )
                CheckboxItem(
                    text = "미니맵",
                    checked = state.showMinimap,
                    onCheckedChange = { state.toggleMinimap() },
                )
                Separator()
                Item(
                    "글꼴 크게",
                    shortcut = KeyShortcut(Key.Equals, ctrl = true),
                ) { state.increaseFontSize() }
                Item(
                    "글꼴 작게",
                    shortcut = KeyShortcut(Key.Minus, ctrl = true),
                ) { state.decreaseFontSize() }
                Item(
                    "글꼴 크기 초기화",
                    shortcut = KeyShortcut(Key.Zero, ctrl = true),
                ) { state.resetFontSize() }
            }
        }

        App(state = state)
    }
}

fun handleClose(state: AppState, exit: () -> Unit) {
    if (!state.isModified) { exit(); return }
    state.pendingConfirm = PendingConfirm(state.currentFileName) { result ->
        state.pendingConfirm = null
        when (result) {
            ConfirmResult.SAVE -> { performSave(state); exit() }
            ConfirmResult.DISCARD -> exit()
            ConfirmResult.CANCEL -> {}
        }
    }
}
