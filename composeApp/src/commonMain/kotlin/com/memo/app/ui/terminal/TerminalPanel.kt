package com.memo.app.ui.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val terminalBg = Color(0xFF1E1E1E)
private val terminalFg = Color(0xFFD4D4D4)
private val terminalGreen = Color(0xFF4EC9B0)
private val terminalHeader = Color(0xFF2D2D2D)
private val terminalMuted = Color(0xFF858585)
private val terminalBorder = Color(0xFF3E3E3E)

@Composable
fun TerminalPanel(
    lines: List<String>,
    workingDirectory: String,
    onCommand: (String) -> Unit,
    onComplete: (String) -> List<String>,
    onShowCompletions: (List<String>) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var input by remember { mutableStateOf("") }
    val history = remember { mutableListOf<String>() }
    var historyIndex by remember { mutableStateOf(-1) }
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.size - 1)
    }

    Column(
        modifier = modifier.background(terminalBg),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(terminalHeader)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "TERMINAL",
                style = MaterialTheme.typography.labelSmall,
                color = terminalMuted,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(end = 12.dp),
            )
            Text(
                text = workingDirectory,
                style = MaterialTheme.typography.labelSmall,
                color = terminalMuted,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onClose, modifier = Modifier.size(20.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "닫기",
                    tint = terminalMuted,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        HorizontalDivider(color = terminalBorder)

        // Output
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
            items(lines) { line ->
                Text(
                    text = line,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = if (line.startsWith("$ ")) terminalGreen else terminalFg,
                    ),
                )
            }
        }

        HorizontalDivider(color = terminalBorder)

        // Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$ ",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = terminalGreen,
                ),
            )
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = terminalFg,
                    ),
                    cursorBrush = SolidColor(terminalFg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            when (event.key) {
                                Key.Enter -> {
                                    if (input.isNotBlank()) {
                                        history.add(0, input)
                                        historyIndex = -1
                                        onCommand(input)
                                        input = ""
                                    }
                                    true
                                }
                                Key.Tab -> {
                                    val completions = onComplete(input)
                                    when (completions.size) {
                                        0 -> {}
                                        1 -> {
                                            val lastSpace = input.lastIndexOf(' ')
                                            input = if (lastSpace >= 0) input.substring(0, lastSpace + 1) + completions[0]
                                                    else completions[0]
                                        }
                                        else -> onShowCompletions(completions)
                                    }
                                    true
                                }
                                Key.DirectionUp -> {
                                    if (history.isNotEmpty()) {
                                        historyIndex = (historyIndex + 1).coerceAtMost(history.size - 1)
                                        input = history[historyIndex]
                                    }
                                    true
                                }
                                Key.DirectionDown -> {
                                    historyIndex -= 1
                                    input = if (historyIndex < 0) { historyIndex = -1; "" }
                                            else history[historyIndex]
                                    true
                                }
                                else -> false
                            }
                        },
                )
            }
        }
    }
}
