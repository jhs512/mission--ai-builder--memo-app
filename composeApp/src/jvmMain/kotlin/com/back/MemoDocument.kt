package com.back

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import java.io.File

// 상태 관리를 위해 class로 변경하고 내부 속성을 mutableStateOf로 관리
class MemoDocument(
    initialText: String = "",
    initialFileName: String = "untitled",
    initialFile: File? = null
) {
    var textFieldValue by mutableStateOf(TextFieldValue(initialText))
    var savedText by mutableStateOf(initialText)
    var fileName by mutableStateOf(initialFileName)
    var currentFile by mutableStateOf(initialFile)
    val id: Long = System.nanoTime()
}
