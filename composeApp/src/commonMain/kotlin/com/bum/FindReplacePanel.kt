package com.bum

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FindReplacePanel(state: AppState, modifier: Modifier = Modifier) {
    val findFocusRequester = remember { FocusRequester() }

    LaunchedEffect(state.showFindReplace) {
        if (state.showFindReplace) runCatching { findFocusRequester.requestFocus() }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.findQuery,
                    onValueChange = { state.findQuery = it },
                    label = { Text("찾기") },
                    singleLine = true,
                    modifier = Modifier.width(220.dp).focusRequester(findFocusRequester),
                )

                Button(onClick = { findNext(state, forward = true) }) { Text("다음") }
                Button(onClick = { findNext(state, forward = false) }) { Text("이전") }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.matchCase, onCheckedChange = { state.matchCase = it })
                    Text("대소문자", fontSize = 13.sp)
                }

                Spacer(Modifier.weight(1f))
                TextButton(onClick = { state.showFindReplace = false }) { Text("닫기") }
            }

            AnimatedVisibility(visible = !state.isFindMode) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = state.replaceQuery,
                        onValueChange = { state.replaceQuery = it },
                        label = { Text("바꾸기") },
                        singleLine = true,
                        modifier = Modifier.width(220.dp),
                    )

                    Button(onClick = { replaceNext(state) }) { Text("바꾸기") }
                    Button(onClick = { replaceAll(state) }) { Text("모두 바꾸기") }
                }
            }
        }
    }
}

private fun findNext(state: AppState, forward: Boolean) {
    val text = state.textState.text.toString()
    val query = state.findQuery.ifEmpty { return }
    val searchIn = if (state.matchCase) text else text.lowercase()
    val q = if (state.matchCase) query else query.lowercase()

    val currentPos = state.textState.selection.let { if (forward) it.end else it.start }

    val idx = if (forward) {
        searchIn.indexOf(q, currentPos).takeIf { it >= 0 } ?: searchIn.indexOf(q, 0)
    } else {
        val endPos = (currentPos - 1).coerceAtLeast(0)
        searchIn.lastIndexOf(q, endPos).takeIf { it >= 0 } ?: searchIn.lastIndexOf(q)
    }

    if (idx >= 0) {
        state.textState.edit {
            selection = TextRange(idx, idx + q.length)
        }
        state.findScrollTrigger++
    }
}

private fun replaceNext(state: AppState) {
    val text = state.textState.text.toString()
    val query = state.findQuery.ifEmpty { return }
    val q = if (state.matchCase) query else query.lowercase()
    val sel = state.textState.selection
    val selText = text.substring(
        sel.start.coerceIn(0, text.length),
        sel.end.coerceIn(0, text.length),
    )
    val selNorm = if (state.matchCase) selText else selText.lowercase()

    if (selNorm == q) {
        state.textState.edit {
            replace(sel.start, sel.end, state.replaceQuery)
            selection = TextRange(sel.start + state.replaceQuery.length)
        }
    }
    findNext(state, forward = true)
}

private fun replaceAll(state: AppState) {
    val query = state.findQuery.ifEmpty { return }
    val options = if (state.matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)
    val regex = query.toRegex(options)
    val newText = state.textState.text.toString()
        .replace(regex, Regex.escapeReplacement(state.replaceQuery))
    state.textState.setTextAndPlaceCursorAtEnd(newText)
}
