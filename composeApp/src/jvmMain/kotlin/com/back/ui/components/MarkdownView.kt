package com.back.ui.components

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownView(text: String, baseFontSize: TextUnit = 15.sp, modifier: Modifier = Modifier) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary
    val annotated = remember(text, onSurface, primary, baseFontSize) {
        buildMarkdownAnnotated(text, onSurface, primary, baseFontSize)
    }
    SelectionContainer {
        Text(text = annotated, modifier = modifier, lineHeight = baseFontSize * 1.8f)
    }
}

private fun buildMarkdownAnnotated(
    text: String,
    textColor: Color,
    accentColor: Color,
    base: TextUnit
): AnnotatedString = buildAnnotatedString {
    text.lines().forEachIndexed { idx, rawLine ->
        val line = rawLine.trimEnd()
        when {
            line.startsWith("# ") ->
                withStyle(SpanStyle(fontSize = base * 2f, fontWeight = FontWeight.Bold, color = textColor)) {
                    appendInline(line.removePrefix("# "), textColor, accentColor)
                }
            line.startsWith("## ") ->
                withStyle(SpanStyle(fontSize = base * 1.6f, fontWeight = FontWeight.Bold, color = textColor)) {
                    appendInline(line.removePrefix("## "), textColor, accentColor)
                }
            line.startsWith("### ") ->
                withStyle(SpanStyle(fontSize = base * 1.3f, fontWeight = FontWeight.SemiBold, color = textColor)) {
                    appendInline(line.removePrefix("### "), textColor, accentColor)
                }
            line.startsWith("---") ->
                withStyle(SpanStyle(color = textColor.copy(alpha = 0.3f))) { append("─".repeat(40)) }
            line.startsWith("- ") || line.startsWith("* ") -> {
                withStyle(SpanStyle(color = textColor)) { append("  • ") }
                appendInline(line.drop(2), textColor, accentColor)
            }
            line.matches(Regex("^\\d+\\. .*")) -> {
                val dot = line.indexOf(". ")
                withStyle(SpanStyle(color = textColor)) { append("  ${line.substring(0, dot + 2)}") }
                appendInline(line.substring(dot + 2), textColor, accentColor)
            }
            line.startsWith("> ") ->
                withStyle(SpanStyle(color = textColor.copy(alpha = 0.6f), fontStyle = FontStyle.Italic)) {
                    append("│ "); appendInline(line.removePrefix("> "), textColor.copy(alpha = 0.7f), accentColor)
                }
            line.startsWith("```") ->
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = accentColor)) { append(line) }
            else -> appendInline(line, textColor, accentColor)
        }
        if (idx < text.lines().size - 1) append("\n")
    }
}

private fun AnnotatedString.Builder.appendInline(text: String, textColor: Color, accentColor: Color) {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = textColor)) { append(text.substring(i + 2, end)) }
                    i = end + 2
                } else { append(text[i++]) }
            }
            text.startsWith("~~", i) -> {
                val end = text.indexOf("~~", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = textColor.copy(alpha = 0.6f))) { append(text.substring(i + 2, end)) }
                    i = end + 2
                } else { append(text[i++]) }
            }
            (text[i] == '*' || text[i] == '_') -> {
                val ch = text[i].toString()
                val end = text.indexOf(ch, i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = textColor)) { append(text.substring(i + 1, end)) }
                    i = end + 1
                } else { append(text[i++]) }
            }
            text[i] == '`' -> {
                val end = text.indexOf("`", i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = accentColor)) { append(text.substring(i + 1, end)) }
                    i = end + 1
                } else { append(text[i++]) }
            }
            else -> append(text[i++])
        }
    }
}
