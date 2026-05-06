package com.memo.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.memo.app.data.DesktopFileSystemManager
import com.memo.app.data.DesktopSearchIndex
import com.memo.app.data.DesktopSettingsRepository
import com.memo.app.data.DesktopTerminalSession
import com.memo.app.ui.App
import com.memo.app.ui.pickDirectory

fun main() {
    val fileSystemManager = DesktopFileSystemManager()
    val settingsRepository = DesktopSettingsRepository()
    val searchIndex = DesktopSearchIndex()
    val terminalSession = DesktopTerminalSession()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "MyMemoApp",
        ) {
            App(
                fileSystemManager = fileSystemManager,
                settingsRepository = settingsRepository,
                searchIndex = searchIndex,
                terminalSession = terminalSession,
                onPickDirectory = { pickDirectory() },
            )
        }
    }
}
