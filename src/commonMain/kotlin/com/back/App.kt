package com.back

import androidx.compose.runtime.Composable
import com.back.data.NoteRepository
import com.back.ui.MainScreen
import com.back.ui.theme.MemoTheme
import com.back.ui.theme.rememberThemeState
import com.back.ui.components.OGData
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun App(
    repository: NoteRepository,
    isRecording: Boolean = false,
    onToggleRecording: () -> Unit = {},
    onAttachFile: () -> Unit = {},
    insertTextFlow: SharedFlow<String>? = null,
    attachmentFlow: SharedFlow<String>? = null,
    renderAttachment: @Composable (filename: String, onRemove: () -> Unit) -> Unit = { _, _ -> },
    onInsertLocation: () -> Unit = {},
    fetchOGData: (suspend (String) -> OGData?)? = null,
    onOpenUrl: (String) -> Unit = {},
    onPrint: (content: String, title: String) -> Unit = { _, _ -> },
) {
    val themeState = rememberThemeState()
    MemoTheme(darkTheme = themeState.isDark) {
        MainScreen(
            themeState = themeState,
            repository = repository,
            isRecording = isRecording,
            onToggleRecording = onToggleRecording,
            onAttachFile = onAttachFile,
            insertTextFlow = insertTextFlow,
            attachmentFlow = attachmentFlow,
            renderAttachment = renderAttachment,
            onInsertLocation = onInsertLocation,
            fetchOGData = fetchOGData,
            onOpenUrl = onOpenUrl,
            onPrint = onPrint,
        )
    }
}
