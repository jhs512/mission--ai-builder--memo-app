package com.back

import androidx.compose.ui.window.application
import androidx.compose.ui.window.ApplicationScope

fun main() {
    System.setProperty("apple.awt.application.name", "memo")

    application {
        val tabManager = rememberTabManager { doc -> FileOperations.confirmDiscard(doc) }

        MemoAppUI(
            documents = tabManager.documents,
            selectedIndex = tabManager.selectedIndex,
            onSelectedIndexChange = { tabManager.selectedIndex = it },
            onCloseTab = { index -> tabManager.closeTab(index) },
            onNewTab = { tabManager.newTab() },
            onOpenFile = { tabManager.openFile() },
            onSave = { doc -> FileOperations.save(doc) },
            onSaveAs = { doc -> FileOperations.saveAs(doc) },
            onExit = { tabManager.exitApplication() }
        )
    }
}
