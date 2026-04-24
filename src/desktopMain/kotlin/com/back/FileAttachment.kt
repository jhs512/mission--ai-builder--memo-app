package com.back

import java.awt.FileDialog
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicReference

private val ATTACHMENTS_DIR = File(
    System.getProperty("user.home"),
    "Library/Application Support/Memo/attachments",
)

fun copyFileToAttachments(src: File): String? {
    val dest = File(ATTACHMENTS_DIR, src.name).also { it.parentFile?.mkdirs() }
    return runCatching { src.copyTo(dest, overwrite = true); src.name }.getOrNull()
}

fun pickAndCopyFile(): String? {
    val result = AtomicReference<String?>()
    val latch = CountDownLatch(1)

    java.awt.EventQueue.invokeLater {
        val dialog = FileDialog(null as java.awt.Frame?, "파일 선택", FileDialog.LOAD)
        dialog.isAlwaysOnTop = true
        dialog.isVisible = true
        if (dialog.file != null) {
            result.set(copyFileToAttachments(File(dialog.directory, dialog.file)))
        }
        latch.countDown()
    }

    latch.await()
    return result.get()
}
