@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.back

import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.back.data.NoteRepositoryImpl
import com.back.ui.components.AttachmentCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.io.File
import java.net.URI

fun main() = application {
    val repository = NoteRepositoryImpl()

    Window(
        onCloseRequest = ::exitApplication,
        title = "Memo",
        state = rememberWindowState(size = DpSize(1280.dp, 800.dp)),
    ) {
        val scope = rememberCoroutineScope()
        val insertFlow = remember { MutableSharedFlow<String>(extraBufferCapacity = 16) }
        val attachmentFlow = remember { MutableSharedFlow<String>(extraBufferCapacity = 16) }
        val recorder = remember { AudioRecorder() }
        var isRecording by remember { mutableStateOf(false) }
        var isDraggingFile by remember { mutableStateOf(false) }

        val dropTarget = remember {
            object : DragAndDropTarget {
                override fun onEntered(event: DragAndDropEvent) { isDraggingFile = true }
                override fun onExited(event: DragAndDropEvent) { isDraggingFile = false }
                override fun onEnded(event: DragAndDropEvent) { isDraggingFile = false }

                override fun onDrop(event: DragAndDropEvent): Boolean {
                    isDraggingFile = false
                    val data = runCatching { event.dragData() }.getOrNull()
                    if (data !is DragData.FilesList) return false
                    val files = data.readFiles().mapNotNull { uri ->
                        runCatching {
                            if (uri.startsWith("file:")) File(URI(uri)) else File(uri)
                        }.getOrNull()
                    }
                    if (files.isEmpty()) return false
                    files.forEach { file ->
                        scope.launch {
                            val name = withContext(Dispatchers.IO) { copyFileToAttachments(file) }
                            if (name != null) attachmentFlow.emit(name)
                        }
                    }
                    return true
                }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .dragAndDropTarget(
                    shouldStartDragAndDrop = { event ->
                        runCatching { event.dragData() is DragData.FilesList }.getOrDefault(true)
                    },
                    target = dropTarget,
                ),
        ) {
            App(
                repository = repository,
                isRecording = isRecording,
                onToggleRecording = {
                    scope.launch {
                        if (isRecording) {
                            val filename = withContext(Dispatchers.IO) { recorder.stop() }
                            isRecording = false
                            if (filename.isNotEmpty()) attachmentFlow.emit(filename)
                        } else {
                            val started = withContext(Dispatchers.IO) { recorder.start() }
                            if (started) isRecording = true
                        }
                    }
                },
                onAttachFile = {
                    scope.launch {
                        val name = withContext(Dispatchers.IO) { pickAndCopyFile() } ?: return@launch
                        attachmentFlow.emit(name)
                    }
                },
                insertTextFlow = insertFlow,
                attachmentFlow = attachmentFlow,
                renderAttachment = { filename, onRemove -> AttachmentCard(filename, onRemove) },
                onInsertLocation = {
                    scope.launch {
                        val loc = withContext(Dispatchers.IO) { fetchLocation() } ?: return@launch
                        insertFlow.emit(loc)
                    }
                },
                fetchOGData = { url -> fetchOGData(url) },
                onOpenUrl = { url ->
                    runCatching { Desktop.getDesktop().browse(URI(url)) }
                },
                onPrint = { content, title ->
                    scope.launch(Dispatchers.IO) { printNote(content, title) }
                },
            )

            if (isDraggingFile) {
                Box(Modifier.fillMaxSize().background(Color(0xFF2196F3).copy(alpha = 0.12f)))
            }
        }
    }
}
