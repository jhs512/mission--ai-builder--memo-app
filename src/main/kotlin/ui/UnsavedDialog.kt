package ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import service.LocalizationService

@Composable
fun UnsavedChangesDialog(
    fileName: String,
    onSave: () -> Unit,
    onDontSave: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(LocalizationService.get("unsavedTitle")) },
        text = { Text(LocalizationService.format("unsavedMessage", fileName)) },
        buttons = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCancel) {
                    Text(LocalizationService.get("cancel"))
                }
                TextButton(onClick = onDontSave) {
                    Text(LocalizationService.get("dontSave"))
                }
                TextButton(onClick = onSave) {
                    Text(LocalizationService.get("save"))
                }
            }
        }
    )
}

@Composable
fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("오류") },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("확인") }
        }
    )
}
