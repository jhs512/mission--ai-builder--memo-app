package com.back.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

class MarkdownTransformation(
    private val baseColor: Color,
    private val accentColor: Color,
    private val baseSp: Float
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(buildAnnotated(text.text), OffsetMapping.Identity)

    private fun buildAnnotated(raw: String): AnnotatedString = buildAnnotatedString {
        val lines = raw.lines()
        lines.forEachIndexed { idx, line ->
            applyLine(line)
            if (idx < lines.size - 1) append('\n')
        }
    }

    private fun AnnotatedString.Builder.applyLine(line: String) {
        val markerAlpha = 0.22f
        when {
            line.startsWith("# ") -> {
                val sz = (baseSp * 1.65f).sp
                marker("# ", markerAlpha, sz)
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = sz, color = baseColor)) {
                    applyInline(line.drop(2), markerAlpha)
                }
            }
            line.startsWith("## ") -> {
                val sz = (baseSp * 1.35f).sp
                marker("## ", markerAlpha, sz)
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = sz, color = baseColor)) {
                    applyInline(line.drop(3), markerAlpha)
                }
            }
            line.startsWith("### ") -> {
                val sz = (baseSp * 1.15f).sp
                marker("### ", markerAlpha, sz)
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = sz, color = baseColor)) {
                    applyInline(line.drop(4), markerAlpha)
                }
            }
            line.startsWith("- ") || line.startsWith("* ") -> {
                withStyle(SpanStyle(color = accentColor.copy(alpha = 0.55f))) { append(line[0]) }
                withStyle(SpanStyle(color = baseColor.copy(alpha = markerAlpha * 1.5f))) { append(' ') }
                applyInline(line.drop(2), markerAlpha)
            }
            line.startsWith("> ") -> {
                withStyle(SpanStyle(color = accentColor.copy(alpha = 0.45f))) { append("> ") }
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor.copy(alpha = 0.65f))) {
                    applyInline(line.drop(2), markerAlpha)
                }
            }
            line.startsWith("---") -> {
                withStyle(SpanStyle(color = baseColor.copy(alpha = 0.2f))) { append(line) }
            }
            else -> applyInline(line, markerAlpha)
        }
    }

    private fun AnnotatedString.Builder.marker(text: String, alpha: Float, sz: androidx.compose.ui.unit.TextUnit) {
        withStyle(SpanStyle(color = accentColor.copy(alpha = alpha), fontSize = sz)) { append(text) }
    }

    private fun AnnotatedString.Builder.applyInline(text: String, markerAlpha: Float) {
        val mc = baseColor.copy(alpha = markerAlpha)
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(color = mc)) { append("**") }
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) { append(text.substring(i + 2, end)) }
                        withStyle(SpanStyle(color = mc)) { append("**") }
                        i = end + 2
                    } else { withStyle(SpanStyle(color = baseColor)) { append(text[i++]) } }
                }
                text.startsWith("~~", i) -> {
                    val end = text.indexOf("~~", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(color = mc)) { append("~~") }
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = baseColor.copy(alpha = 0.55f))) { append(text.substring(i + 2, end)) }
                        withStyle(SpanStyle(color = mc)) { append("~~") }
                        i = end + 2
                    } else { withStyle(SpanStyle(color = baseColor)) { append(text[i++]) } }
                }
                (text[i] == '*' || text[i] == '_') -> {
                    val ch = text[i]
                    val end = text.indexOf(ch, i + 1)
                    if (end != -1) {
                        withStyle(SpanStyle(color = mc)) { append(ch) }
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor)) { append(text.substring(i + 1, end)) }
                        withStyle(SpanStyle(color = mc)) { append(ch) }
                        i = end + 1
                    } else { withStyle(SpanStyle(color = baseColor)) { append(text[i++]) } }
                }
                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end != -1) {
                        withStyle(SpanStyle(color = mc)) { append('`') }
                        withStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = accentColor)) { append(text.substring(i + 1, end)) }
                        withStyle(SpanStyle(color = mc)) { append('`') }
                        i = end + 1
                    } else { withStyle(SpanStyle(color = baseColor)) { append(text[i++]) } }
                }
                else -> { withStyle(SpanStyle(color = baseColor)) { append(text[i++]) } }
            }
        }
    }
}
