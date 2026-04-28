package com.back

import javax.swing.JFileChooser
import javax.swing.JOptionPane
import java.io.File

object FileOperations {
    fun saveAs(doc: MemoDocument): Boolean {
        val fileChooser = JFileChooser()
        if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            val file = fileChooser.selectedFile
            return try {
                file.writeText(doc.textFieldValue.text)
                doc.savedText = doc.textFieldValue.text
                doc.fileName = file.name
                doc.currentFile = file
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
        return false
    }

    fun save(doc: MemoDocument): Boolean {
        return if (doc.currentFile == null) saveAs(doc)
        else {
            try {
                doc.currentFile?.writeText(doc.textFieldValue.text)
                doc.savedText = doc.textFieldValue.text
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }
    }

    fun confirmDiscard(doc: MemoDocument): Boolean {
        if (doc.textFieldValue.text == doc.savedText) return true
        val options = arrayOf("저장", "저장 안 함", "취소")
        val n = JOptionPane.showOptionDialog(
            null, "${doc.fileName}의 변경 내용을 저장하시겠습니까?", "memo",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]
        )
        return when (n) {
            JOptionPane.YES_OPTION -> save(doc)
            JOptionPane.NO_OPTION -> true
            else -> false
        }
    }
}
