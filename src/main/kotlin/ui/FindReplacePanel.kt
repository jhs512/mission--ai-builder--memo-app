package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import service.LocalizationService

@Composable
fun FindReplacePanel(
    query: String,
    onQueryChange: (String) -> Unit,
    replaceText: String,
    onReplaceTextChange: (String) -> Unit,
    showReplace: Boolean,
    noMatch: Boolean,
    onFindNext: () -> Unit,
    onFindPrev: () -> Unit,
    onReplaceOne: () -> Unit,
    onReplaceAll: () -> Unit,
    onClose: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2.dp,
        color = MaterialTheme.colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 찾기 행
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = LocalizationService.get("findLabel"),
                    modifier = Modifier.width(52.dp),
                    style = MaterialTheme.typography.body2
                )
                SearchInput(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .width(220.dp)
                        .focusRequester(focusRequester),
                    onEnter = onFindNext,
                    onEscape = onClose
                )
                TextButton(onClick = onFindPrev) {
                    Text(LocalizationService.get("findPrev"), style = MaterialTheme.typography.body2)
                }
                TextButton(onClick = onFindNext) {
                    Text(LocalizationService.get("findNext"), style = MaterialTheme.typography.body2)
                }
                if (noMatch) {
                    Text(
                        text = LocalizationService.get("noMatch"),
                        color = MaterialTheme.colors.error,
                        style = MaterialTheme.typography.body2
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onClose) {
                    Text(LocalizationService.get("closePanel"), style = MaterialTheme.typography.body2)
                }
            }

            // 바꾸기 행
            if (showReplace) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = LocalizationService.get("replaceLabel"),
                        modifier = Modifier.width(52.dp),
                        style = MaterialTheme.typography.body2
                    )
                    SearchInput(
                        value = replaceText,
                        onValueChange = onReplaceTextChange,
                        modifier = Modifier.width(220.dp),
                        onEnter = onReplaceOne,
                        onEscape = onClose
                    )
                    TextButton(onClick = onReplaceOne) {
                        Text(LocalizationService.get("replaceOne"), style = MaterialTheme.typography.body2)
                    }
                    TextButton(onClick = onReplaceAll) {
                        Text(LocalizationService.get("replaceAll"), style = MaterialTheme.typography.body2)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onEnter: () -> Unit,
    onEscape: () -> Unit,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 13.sp, color = MaterialTheme.colors.onSurface),
        modifier = modifier
            .border(1.dp, MaterialTheme.colors.onSurface.copy(alpha = 0.3f))
            .background(MaterialTheme.colors.background)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .onKeyEvent { e ->
                if (e.type == KeyEventType.KeyDown) {
                    when (e.key) {
                        Key.Enter -> { onEnter(); true }
                        Key.Escape -> { onEscape(); true }
                        else -> false
                    }
                } else false
            }
    )
}
