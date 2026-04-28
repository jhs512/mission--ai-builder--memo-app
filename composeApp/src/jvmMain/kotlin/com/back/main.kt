package com.back

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import javax.swing.JFileChooser
import javax.swing.JOptionPane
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

fun main() {
    System.setProperty("apple.awt.application.name", "memo")

    application {
        val documents = remember { mutableStateListOf(MemoDocument()) }
        var selectedIndex by remember { mutableStateOf(0) }

        // 인덱스 안전 보장
        if (selectedIndex >= documents.size && documents.isNotEmpty()) {
            selectedIndex = documents.size - 1
        }
        if (documents.isEmpty()) {
            documents.add(MemoDocument())
            selectedIndex = 0
        }

        val activeDoc = documents[selectedIndex]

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

        fun closeTab(index: Int) {
            if (confirmDiscard(documents[index])) {
                if (documents.size > 1) {
                    documents.removeAt(index)
                    if (selectedIndex >= documents.size) {
                        selectedIndex = documents.size - 1
                    }
                } else {
                    documents[0] = MemoDocument()
                }
            }
        }

        Window(
            onCloseRequest = {
                if (documents.all { confirmDiscard(it) }) exitApplication()
            },
            title = if (activeDoc.textFieldValue.text != activeDoc.savedText) "${activeDoc.fileName} *" else activeDoc.fileName,
        ) {
            MaterialTheme {
                Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    // 탭 바 영역 (스크롤 가능 + 우측 끝에 추가 버튼)
                    Row(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScrollableTabRow(
                            selectedTabIndex = selectedIndex,
                            modifier = Modifier.weight(1f),
                            edgePadding = 0.dp,
                            containerColor = Color.Transparent,
                            divider = {},
                            indicator = {}
                        ) {
                            documents.forEachIndexed { index, doc ->
                                val isSelected = selectedIndex == index
                                Tab(
                                    selected = isSelected,
                                    onClick = { selectedIndex = index },
                                    modifier = Modifier
                                        .height(40.dp)
                                        .background(if (isSelected) MaterialTheme.colorScheme.background else Color.Transparent)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (doc.textFieldValue.text != doc.savedText) "${doc.fileName}*" else doc.fileName,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 120.dp),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close",
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { closeTab(index) }
                                                .padding(2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 탭 리스트 맨 오른쪽에 새 탭 버튼
                        IconButton(
                            onClick = {
                                documents.add(MemoDocument())
                                selectedIndex = documents.size - 1
                            },
                            modifier = Modifier.padding(horizontal = 4.dp).size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Tab",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // main.kt의 MenuBar 부분 수정
                    // main.kt의 MenuBar 부분만 업데이트
                    MenuBar {
                        Menu("File") {
                            Item("New Tab", shortcut = KeyShortcut(Key.N, meta = true), onClick = {
                                documents.add(MemoDocument())
                                selectedIndex = documents.size - 1
                            })
                            Item("Open File...", shortcut = KeyShortcut(Key.O, meta = true), onClick = {
                                val fileChooser = JFileChooser()
                                if (fileChooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                                    val file = fileChooser.selectedFile
                                    try {
                                        val content = file.readText()
                                        documents.add(MemoDocument(content, file.name, file))
                                        selectedIndex = documents.size - 1
                                    } catch (e: Exception) { e.printStackTrace() }
                                }
                            })
                            // documents[selectedIndex]를 직접 사용하여 항상 현재 탭을 대상으로 동작하게 함
                            Item("Save", shortcut = KeyShortcut(Key.S, meta = true), onClick = {
                                if (selectedIndex in documents.indices) save(documents[selectedIndex])
                            })
                            Item("Save As...", shortcut = KeyShortcut(Key.S, meta = true, shift = true), onClick = {
                                if (selectedIndex in documents.indices) saveAs(documents[selectedIndex])
                            })
                            Item("Close Tab", shortcut = KeyShortcut(Key.W, meta = true), onClick = {
                                closeTab(selectedIndex)
                            })
                        }
                        Menu("Edit") {
                            Item("Undo", shortcut = KeyShortcut(Key.Z, meta = true), onClick = { /* 시스템 처리 */ })
                            Item("Redo", shortcut = KeyShortcut(Key.Z, meta = true, shift = true), onClick = { /* 시스템 처리 */ })
                        }
                    }


                    key(activeDoc.id) {
                        App(
                            value = activeDoc.textFieldValue,
                            onValueChange = { activeDoc.textFieldValue = it }
                        )
                    }
                }
            }
        }
    }
}
