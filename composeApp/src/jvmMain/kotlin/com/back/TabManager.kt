package com.back

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.ApplicationScope
import javax.swing.JFileChooser
import java.io.File

class TabManager(
    private val applicationScope: ApplicationScope,
    private val confirmDiscard: (MemoDocument) -> Boolean
) {
    val documents = mutableStateListOf(MemoDocument())
    var selectedIndex by mutableStateOf(0)

    init {
        // Ensure index safety
        if (selectedIndex >= documents.size && documents.isNotEmpty()) {
            selectedIndex = documents.size - 1
        }
        if (documents.isEmpty()) {
            documents.add(MemoDocument())
            selectedIndex = 0
        }
    }

    val activeDoc: MemoDocument
        get() = documents[selectedIndex]

    fun newTab() {
        documents.add(MemoDocument())
        selectedIndex = documents.size - 1
    }

    fun openFile() {
        val fileChooser = JFileChooser()
        if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            val file = fileChooser.selectedFile
            try {
                val content = file.readText()
                documents.add(MemoDocument(content, file.name, file))
                selectedIndex = documents.size - 1
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun closeTab(index: Int) {
        if (confirmDiscard(documents[index])) {
            if (documents.size > 1) {
                documents.removeAt(index)
                if (selectedIndex >= documents.size) {
                    selectedIndex = documents.size - 1
                }
            } else {
                documents[0] = MemoDocument() // Reset the single tab
            }
        }
    }

    fun exitApplication() {
        if (documents.all { confirmDiscard(it) }) {
            applicationScope.exitApplication()
        }
    }
}

@Composable
fun ApplicationScope.rememberTabManager(confirmDiscard: (MemoDocument) -> Boolean): TabManager {
    return remember {
        TabManager(this, confirmDiscard)
    }
}
