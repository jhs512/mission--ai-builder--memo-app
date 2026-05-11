package com.memo.app.ui

import java.io.File
import javax.swing.JFileChooser

fun pickDirectory(initialPath: String? = null): String? {
    val chooser = JFileChooser().apply {
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        dialogTitle = "저장소 폴더 선택"
        isAcceptAllFileFilterUsed = false
        initialPath?.let { currentDirectory = File(it) }
    }
    return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
        chooser.selectedFile.absolutePath
    } else null
}
