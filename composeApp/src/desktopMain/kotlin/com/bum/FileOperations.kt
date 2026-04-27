package com.bum

import java.awt.FileDialog
import java.awt.Frame
import java.io.File

class DesktopFileOperations(private val frame: Frame) : FileOperations {

    override fun openFile(): Triple<String, String, String>? {
        val dialog = FileDialog(frame, "열기", FileDialog.LOAD).apply {
            isVisible = true
        }
        val dir = dialog.directory ?: return null
        val name = dialog.file ?: return null
        val file = File(dir, name)
        return try {
            Triple(file.absolutePath, file.name, file.readText(Charsets.UTF_8))
        } catch (_: Exception) {
            null
        }
    }

    override fun readFile(path: String): String? =
        runCatching { File(path).readText(Charsets.UTF_8) }.getOrNull()

    override fun saveFile(path: String, content: String): Boolean =
        runCatching { File(path).writeText(content, Charsets.UTF_8) }.isSuccess

    override fun saveFileAs(content: String): Pair<String, String>? {
        val dialog = FileDialog(frame, "다른 이름으로 저장", FileDialog.SAVE).apply {
            file = "Untitled.txt"
            isVisible = true
        }
        val dir = dialog.directory ?: return null
        val name = dialog.file ?: return null
        val file = File(dir, name)
        return if (runCatching { file.writeText(content, Charsets.UTF_8) }.isSuccess) {
            Pair(file.absolutePath, file.name)
        } else {
            null
        }
    }

}
