package com.memo.app.ui.sidebar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.memo.app.domain.FileNode

@Composable
fun FileTreePanel(
    nodes: List<FileNode>,
    onFileClick: (String) -> Unit,
    onDeleteFile: ((String) -> Unit)? = null,
    onRenameFile: ((String, String) -> Unit)? = null,
    onCopyFile: ((String) -> Unit)? = null,
    onNewFileInDir: ((String) -> Unit)? = null,
    onNewFolderInDir: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
    ) {
        nodes.forEach { node ->
            FileTreeNodeItem(
                node = node,
                depth = 0,
                onFileClick = onFileClick,
                onDeleteFile = onDeleteFile,
                onRenameFile = onRenameFile,
                onCopyFile = onCopyFile,
                onNewFileInDir = onNewFileInDir,
                onNewFolderInDir = onNewFolderInDir,
            )
        }
    }
}

@Composable
private fun FileTreeNodeItem(
    node: FileNode,
    depth: Int,
    onFileClick: (String) -> Unit,
    onDeleteFile: ((String) -> Unit)?,
    onRenameFile: ((String, String) -> Unit)?,
    onCopyFile: ((String) -> Unit)?,
    onNewFileInDir: ((String) -> Unit)?,
    onNewFolderInDir: ((String) -> Unit)?,
) {
    var expanded by remember { mutableStateOf(true) }
    var showContextMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (node.isDirectory) expanded = !expanded
                    else onFileClick(node.path)
                }
                .pointerInput(node.path) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Press &&
                                event.buttons.isSecondaryPressed
                            ) {
                                showContextMenu = true
                            }
                        }
                    }
                }
                .padding(
                    start = (depth * 12 + 8).dp,
                    top = 3.dp,
                    bottom = 3.dp,
                    end = 4.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (node.isDirectory) {
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Spacer(modifier = Modifier.size(14.dp))
            }
            Icon(
                imageVector = if (node.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (node.isDirectory)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = node.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }

        DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { showContextMenu = false },
        ) {
            if (!node.isDirectory) {
                DropdownMenuItem(
                    text = { Text("열기", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    onClick = {
                        showContextMenu = false
                        onFileClick(node.path)
                    },
                )
                HorizontalDivider()
            }
            if (node.isDirectory) {
                DropdownMenuItem(
                    text = { Text("새 파일", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = {
                        Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    onClick = {
                        showContextMenu = false
                        onNewFileInDir?.invoke(node.path)
                    },
                    enabled = onNewFileInDir != null,
                )
                DropdownMenuItem(
                    text = { Text("새 폴더", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    onClick = {
                        showContextMenu = false
                        onNewFolderInDir?.invoke(node.path)
                    },
                    enabled = onNewFolderInDir != null,
                )
                HorizontalDivider()
            }
            DropdownMenuItem(
                text = { Text("이름 바꾸기", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = {
                    Icon(Icons.Default.DriveFileRenameOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                onClick = {
                    showContextMenu = false
                    showRenameDialog = true
                },
                enabled = onRenameFile != null,
            )
            if (!node.isDirectory) {
                DropdownMenuItem(
                    text = { Text("복사", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    onClick = {
                        showContextMenu = false
                        onCopyFile?.invoke(node.path)
                    },
                    enabled = onCopyFile != null,
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = {
                    Text(
                        "삭제",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                },
                onClick = {
                    showContextMenu = false
                    onDeleteFile?.invoke(node.path)
                },
                enabled = onDeleteFile != null,
            )
        }
    }

    if (showRenameDialog) {
        RenameDialog(
            currentName = node.name,
            onConfirm = { newName ->
                showRenameDialog = false
                onRenameFile?.invoke(node.path, newName)
            },
            onDismiss = { showRenameDialog = false },
        )
    }

    if (node.isDirectory && expanded) {
        node.children.forEach { child ->
            FileTreeNodeItem(
                node = child,
                depth = depth + 1,
                onFileClick = onFileClick,
                onDeleteFile = onDeleteFile,
                onRenameFile = onRenameFile,
                onCopyFile = onCopyFile,
                onNewFileInDir = onNewFileInDir,
                onNewFolderInDir = onNewFolderInDir,
            )
        }
    }
}

@Composable
private fun RenameDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialName = currentName.removeSuffix(".md")
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(initialName, selection = TextRange(initialName.length)))
    }
    val focusRequester = remember { FocusRequester() }
    val confirm = { if (fieldValue.text.isNotBlank()) onConfirm(fieldValue.text) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("이름 바꾸기") },
        text = {
            OutlinedTextField(
                value = fieldValue,
                onValueChange = { fieldValue = it },
                singleLine = true,
                label = { Text("새 이름") },
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            confirm()
                            true
                        } else false
                    },
            )
        },
        confirmButton = {
            TextButton(onClick = { confirm() }, enabled = fieldValue.text.isNotBlank()) { Text("확인") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        },
    )

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
}
