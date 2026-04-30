package com.back.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FormattingToolbar(
    textValue: TextFieldValue,
    onTextChange: (TextFieldValue) -> Unit,
    fontSize: Int,
    onFontSizeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEmoji by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .background(colors.surfaceVariant)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        ToolBtn("B", weight = FontWeight.Bold) { onTextChange(wrap(textValue, "**", "**")) }
        ToolBtn("I", italic = true)            { onTextChange(wrap(textValue, "*", "*")) }
        ToolBtn("S", strike = true)            { onTextChange(wrap(textValue, "~~", "~~")) }
        ToolBtn("`", mono = true)              { onTextChange(wrap(textValue, "`", "`")) }
        TDivider()
        ToolBtn("H1", size = 11.sp) { onTextChange(insertPrefix(textValue, "# ")) }
        ToolBtn("H2", size = 11.sp) { onTextChange(insertPrefix(textValue, "## ")) }
        ToolBtn("H3", size = 11.sp) { onTextChange(insertPrefix(textValue, "### ")) }
        TDivider()
        ToolBtn("•")  { onTextChange(insertPrefix(textValue, "- ")) }
        ToolBtn("❝")  { onTextChange(insertPrefix(textValue, "> ")) }
        ToolBtn("—")  { onTextChange(insertAtCursor(textValue, "\n---\n")) }
        TDivider()
        ToolBtn("A−", size = 11.sp) { onFontSizeChange((fontSize - 1).coerceAtLeast(10)) }
        Text("$fontSize", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant, modifier = Modifier.widthIn(min = 18.dp))
        ToolBtn("A+", size = 15.sp) { onFontSizeChange((fontSize + 1).coerceAtMost(32)) }
        TDivider()
        Box {
            ToolBtn("😊") { showEmoji = true }
            if (showEmoji) {
                EmojiPicker(
                    onSelect = { emoji ->
                        val sel = textValue.selection
                        val t = textValue.text.substring(0, sel.start) + emoji + textValue.text.substring(sel.end)
                        onTextChange(textValue.copy(text = t, selection = TextRange(sel.start + emoji.length)))
                    },
                    onDismiss = { showEmoji = false }
                )
            }
        }
    }
}

@Composable
private fun ToolBtn(
    label: String,
    weight: FontWeight = FontWeight.Normal,
    italic: Boolean = false,
    strike: Boolean = false,
    mono: Boolean = false,
    size: TextUnit = 13.sp,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(26.dp).clip(RoundedCornerShape(4.dp)).clickable(onClick = onClick)
    ) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = weight,
                fontSize = size,
                fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
                textDecoration = if (strike) TextDecoration.LineThrough else TextDecoration.None,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default
            )
        )
    }
}

@Composable
private fun TDivider() {
    Box(Modifier.width(1.dp).height(18.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)))
}

private fun wrap(tfv: TextFieldValue, pre: String, suf: String): TextFieldValue {
    val sel = tfv.selection
    val selected = tfv.text.substring(sel.start, sel.end)
    val new = tfv.text.substring(0, sel.start) + pre + selected + suf + tfv.text.substring(sel.end)
    return tfv.copy(text = new, selection = TextRange(sel.start + pre.length, sel.end + pre.length))
}

private fun insertPrefix(tfv: TextFieldValue, prefix: String): TextFieldValue {
    val pos = tfv.selection.start
    val lineStart = tfv.text.lastIndexOf('\n', pos - 1) + 1
    val new = tfv.text.substring(0, lineStart) + prefix + tfv.text.substring(lineStart)
    return tfv.copy(text = new, selection = TextRange(pos + prefix.length))
}

private fun insertAtCursor(tfv: TextFieldValue, text: String): TextFieldValue {
    val pos = tfv.selection.start
    val new = tfv.text.substring(0, pos) + text + tfv.text.substring(tfv.selection.end)
    return tfv.copy(text = new, selection = TextRange(pos + text.length))
}
