package com.back.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

enum class PasswordDialogMode { LOCK, UNLOCK }

@Composable
fun PasswordDialog(
    mode: PasswordDialogMode,
    externalError: String? = null,
    onConfirm: (password: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var localError by remember(externalError) { mutableStateOf(externalError) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (mode == PasswordDialogMode.LOCK) "메모 잠금" else "잠금 해제") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = pw,
                    onValueChange = { pw = it; localError = null },
                    label = { Text("비밀번호") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    isError = localError != null,
                )
                if (mode == PasswordDialogMode.LOCK) {
                    OutlinedTextField(
                        value = pw2,
                        onValueChange = { pw2 = it; localError = null },
                        label = { Text("비밀번호 확인") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = localError != null,
                    )
                }
                localError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (mode == PasswordDialogMode.LOCK && pw != pw2) {
                    localError = "비밀번호가 일치하지 않습니다"; return@TextButton
                }
                if (pw.length < 4) {
                    localError = "비밀번호는 4자 이상이어야 합니다"; return@TextButton
                }
                onConfirm(pw)
            }) { Text("확인") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        },
    )
}
