package com.back

import androidx.compose.runtime.remember
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import com.back.model.Memo
import com.back.ui.theme.AppTheme
import com.back.ui.screens.MainScreen
import com.back.util.PdfExporter
import com.back.viewmodel.MemoViewModel
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

fun main() = application {
    val vm = remember { MemoViewModel() }

    Window(
        onCloseRequest = ::exitApplication,
        title = "메모",
        state = rememberWindowState(width = 1100.dp, height = 720.dp)
    ) {
        MenuBar {
            Menu("파일") {
                Item("새 메모", shortcut = KeyShortcut(Key.N, meta = true)) { vm.createMemo() }
                Separator()
                Item("PDF로 내보내기") { vm.selectedMemo?.let { exportToPdf(it) } }
                Separator()
                Item("종료") { exitApplication() }
            }
            Menu("보기") {
                Item(if (vm.isDarkMode) "라이트 모드" else "다크 모드") { vm.isDarkMode = !vm.isDarkMode }
            }
            Menu("메모") {
                Item("메모 삭제") { vm.selectedMemoId?.let { vm.deleteMemo(it) } }
            }
        }

        AppTheme(isDark = vm.isDarkMode) {
            MainScreen(vm = vm)
        }
    }
}

private fun exportToPdf(memo: Memo) {
    val chooser = JFileChooser().apply {
        dialogTitle = "PDF 저장"
        fileFilter = FileNameExtensionFilter("PDF 파일 (*.pdf)", "pdf")
        selectedFile = File("${memo.title.ifEmpty { "메모" }}.pdf")
    }
    if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
        var file = chooser.selectedFile
        if (!file.name.endsWith(".pdf")) file = File(file.absolutePath + ".pdf")
        runCatching { PdfExporter.export(memo, file) }.onFailure { it.printStackTrace() }
    }
}
