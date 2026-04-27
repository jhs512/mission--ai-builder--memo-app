package com.back.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration

private val CODE_COLOR_TYPES = setOf(
    MarkdownParser.SpanType.CodeKeyword,
    MarkdownParser.SpanType.CodeString,
    MarkdownParser.SpanType.CodeComment,
    MarkdownParser.SpanType.CodeNumber,
)

// ── Color serialization ───────────────────────────────────────────────────────

fun Color.toHex(): String {
    fun Int.hex() = toString(16).padStart(2, '0').uppercase()
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "#${r.hex()}${g.hex()}${b.hex()}"
}

fun String.toRichColor(): Color? = runCatching {
    if (length != 7 || this[0] != '#') return null
    Color(
        red = substring(1, 3).toInt(16) / 255f,
        green = substring(3, 5).toInt(16) / 255f,
        blue = substring(5, 7).toInt(16) / 255f,
    )
}.getOrNull()

// ── Span models ───────────────────────────────────────────────────────────────

data class RichSpan(val start: Int, val end: Int, val color: Color)
data class FormatSpan(val start: Int, val end: Int)

// ── RichTextState ─────────────────────────────────────────────────────────────

class RichTextState {
    var fieldValue by mutableStateOf(TextFieldValue(""))
        private set

    // Color / highlight spans
    val colorSpans: SnapshotStateList<RichSpan> = mutableStateListOf()
    val highlightSpans: SnapshotStateList<RichSpan> = mutableStateListOf()
    var pendingColor: Color? by mutableStateOf(null)
    var pendingHighlight: Color? by mutableStateOf(null)

    // Format spans
    val boldSpans: SnapshotStateList<FormatSpan> = mutableStateListOf()
    val italicSpans: SnapshotStateList<FormatSpan> = mutableStateListOf()
    val underlineSpans: SnapshotStateList<FormatSpan> = mutableStateListOf()
    val strikethroughSpans: SnapshotStateList<FormatSpan> = mutableStateListOf()
    var pendingBold: Boolean by mutableStateOf(false)
    var pendingItalic: Boolean by mutableStateOf(false)
    var pendingUnderline: Boolean by mutableStateOf(false)
    var pendingStrikethrough: Boolean by mutableStateOf(false)

    // Active state for buttons (reactive — reads mutableStateOf fields)
    val isBoldActive: Boolean get() = pendingBold || isFullyCoveredByEffective(boldSpans)
    val isItalicActive: Boolean get() = pendingItalic || isFullyCoveredByEffective(italicSpans)
    val isUnderlineActive: Boolean get() = pendingUnderline || isFullyCoveredByEffective(underlineSpans)
    val isStrikethroughActive: Boolean get() = pendingStrikethrough || isFullyCoveredByEffective(strikethroughSpans)

    val text: String get() = fieldValue.text

    // File attachments (stored separately, rendered as images/icons)
    val attachments: SnapshotStateList<String> = mutableStateListOf()
    fun addAttachment(filename: String) { if (!attachments.contains(filename)) attachments.add(filename) }
    fun removeAttachment(filename: String) { attachments.remove(filename) }

    fun selectAll() {
        fieldValue = fieldValue.copy(selection = TextRange(0, fieldValue.text.length))
    }

    private var isDark: Boolean = false
    private var lastSelection: TextRange = TextRange.Zero
    private var editorHasFocus: Boolean = false

    // ── Theme sync ───────────────────────────────────────────────────────────

    fun updateTheme(dark: Boolean) {
        if (isDark != dark) {
            isDark = dark
            fieldValue = buildValue(fieldValue.text, fieldValue.selection)
        }
    }

    // ── Focus tracking ───────────────────────────────────────────────────────

    fun onEditorFocusChanged(focused: Boolean) {
        editorHasFocus = focused
        if (focused && !lastSelection.collapsed) {
            fieldValue = buildValue(fieldValue.text, lastSelection)
        }
    }

    // ── Load / save ──────────────────────────────────────────────────────────

    fun load(content: String, richData: String?) {
        colorSpans.clear(); highlightSpans.clear()
        boldSpans.clear(); italicSpans.clear(); underlineSpans.clear(); strikethroughSpans.clear()
        attachments.clear()
        pendingColor = null; pendingHighlight = null
        pendingBold = false; pendingItalic = false; pendingUnderline = false; pendingStrikethrough = false
        lastSelection = TextRange.Zero

        richData?.split("|")?.forEach { part ->
            val sep = part.indexOf(':')
            if (sep == -1) return@forEach
            val type = part.substring(0, sep)
            val rest = part.substring(sep + 1)
            // Attachments: type="a", rest=filename (may contain colons)
            if (type == "a") { attachments.add(rest); return@forEach }
            val tokens = rest.split(":")
            when (tokens.size) {
                3 -> {
                    val start = tokens[0].toIntOrNull() ?: return@forEach
                    val end   = tokens[1].toIntOrNull() ?: return@forEach
                    val color = tokens[2].toRichColor() ?: return@forEach
                    when (type) {
                        "c" -> colorSpans.add(RichSpan(start, end, color))
                        "h" -> highlightSpans.add(RichSpan(start, end, color))
                    }
                }
                2 -> {
                    val start = tokens[0].toIntOrNull() ?: return@forEach
                    val end   = tokens[1].toIntOrNull() ?: return@forEach
                    when (type) {
                        "b"  -> boldSpans.add(FormatSpan(start, end))
                        "it" -> italicSpans.add(FormatSpan(start, end))
                        "u"  -> underlineSpans.add(FormatSpan(start, end))
                        "st" -> strikethroughSpans.add(FormatSpan(start, end))
                    }
                }
            }
        }
        fieldValue = buildValue(content, TextRange(content.length))
    }

    fun serializeSpans(): String? {
        val parts = mutableListOf<String>()
        colorSpans.forEach { parts.add("c:${it.start}:${it.end}:${it.color.toHex()}") }
        highlightSpans.forEach { parts.add("h:${it.start}:${it.end}:${it.color.toHex()}") }
        boldSpans.forEach { parts.add("b:${it.start}:${it.end}") }
        italicSpans.forEach { parts.add("it:${it.start}:${it.end}") }
        underlineSpans.forEach { parts.add("u:${it.start}:${it.end}") }
        strikethroughSpans.forEach { parts.add("st:${it.start}:${it.end}") }
        attachments.forEach { parts.add("a:$it") }
        return parts.joinToString("|").ifEmpty { null }
    }

    // ── Text editing ─────────────────────────────────────────────────────────

    fun onValueChange(newValue: TextFieldValue) {
        val oldText = fieldValue.text
        val newText = newValue.text

        when {
            !newValue.selection.collapsed -> lastSelection = newValue.selection
            oldText == newText && editorHasFocus -> lastSelection = TextRange.Zero
        }

        if (oldText != newText) {
            val (changeStart, oldEnd, newEnd) = computeChange(oldText, newText)
            val delta = newEnd - oldEnd

            fun adjustList(list: SnapshotStateList<RichSpan>, pending: Color?) {
                val adjusted = list.mapNotNull { adjustSpan(it, changeStart, oldEnd, newEnd) }.toMutableList()
                if (delta > 0 && pending != null) adjusted.add(RichSpan(changeStart, newEnd, pending))
                list.clear()
                list.addAll(adjusted.filter { it.start < it.end })
            }

            fun adjustFormatList(list: SnapshotStateList<FormatSpan>, pending: Boolean) {
                val adjusted = list.mapNotNull { adjustFormatSpan(it, changeStart, oldEnd, newEnd) }.toMutableList()
                if (delta > 0 && pending) adjusted.add(FormatSpan(changeStart, newEnd))
                list.clear()
                list.addAll(adjusted.filter { it.start < it.end })
            }

            adjustList(colorSpans, pendingColor)
            adjustList(highlightSpans, pendingHighlight)
            adjustFormatList(boldSpans, pendingBold)
            adjustFormatList(italicSpans, pendingItalic)
            adjustFormatList(underlineSpans, pendingUnderline)
            adjustFormatList(strikethroughSpans, pendingStrikethrough)

            if (!lastSelection.collapsed) {
                lastSelection = TextRange(
                    adjustOffset(lastSelection.start, changeStart, oldEnd, newEnd),
                    adjustOffset(lastSelection.end, changeStart, oldEnd, newEnd),
                )
                if (lastSelection.collapsed) lastSelection = TextRange.Zero
            }
        }

        fieldValue = buildValue(newText, newValue.selection, newValue.composition)
    }

    // ── Insert at cursor ────────────────────────────────────────────────────

    fun insertAtCursor(text: String) {
        val pos = fieldValue.selection.start.coerceIn(0, fieldValue.text.length)
        val old = fieldValue.text
        onValueChange(TextFieldValue(old.substring(0, pos) + text + old.substring(pos), TextRange(pos + text.length)))
    }

    // ── Color / highlight formatting ─────────────────────────────────────────

    fun applyColor(color: Color?) {
        val sel = effectiveSelection()
        if (sel != null) {
            replaceInRange(colorSpans, sel.min, sel.max, color)
            fieldValue = buildValue(fieldValue.text, sel)
        } else {
            pendingColor = color
        }
    }

    fun applyHighlight(color: Color?) {
        val sel = effectiveSelection()
        if (sel != null) {
            replaceInRange(highlightSpans, sel.min, sel.max, color)
            fieldValue = buildValue(fieldValue.text, sel)
        } else {
            pendingHighlight = color
        }
    }

    // ── Text format formatting ────────────────────────────────────────────────

    fun applyBold() = applyFormat(boldSpans, ::pendingBold::get, ::pendingBold::set)
    fun applyItalic() = applyFormat(italicSpans, ::pendingItalic::get, ::pendingItalic::set)
    fun applyUnderline() = applyFormat(underlineSpans, ::pendingUnderline::get, ::pendingUnderline::set)
    fun applyStrikethrough() = applyFormat(strikethroughSpans, ::pendingStrikethrough::get, ::pendingStrikethrough::set)

    private fun applyFormat(
        list: SnapshotStateList<FormatSpan>,
        getPending: () -> Boolean,
        setPending: (Boolean) -> Unit,
    ) {
        val sel = effectiveSelection()
        if (sel != null) {
            val covered = isFullyCovered(list, sel.min, sel.max)
            replaceFormatRange(list, sel.min, sel.max, add = !covered)
            fieldValue = buildValue(fieldValue.text, sel)
        } else {
            setPending(!getPending())
        }
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private fun effectiveSelection(): TextRange? = when {
        !fieldValue.selection.collapsed -> fieldValue.selection
        !lastSelection.collapsed -> lastSelection
        else -> null
    }

    private fun isFullyCoveredByEffective(spans: SnapshotStateList<FormatSpan>): Boolean {
        val sel = effectiveSelection() ?: return false
        return isFullyCovered(spans, sel.min, sel.max)
    }

    private fun isFullyCovered(spans: Iterable<FormatSpan>, start: Int, end: Int): Boolean {
        if (start >= end) return false
        val sorted = spans.filter { it.end > start && it.start < end }.sortedBy { it.start }
        var covered = start
        for (span in sorted) {
            if (span.start > covered) return false
            covered = maxOf(covered, span.end)
            if (covered >= end) return true
        }
        return covered >= end
    }

    private fun buildValue(text: String, selection: TextRange, composition: TextRange? = null): TextFieldValue {
        val mdSpans = MarkdownParser.parse(text)
        val annotated = buildAnnotatedString {
            append(text)

            fun applyMd(span: MarkdownParser.MdSpan) {
                val s = span.start.coerceIn(0, text.length)
                val e = span.end.coerceIn(s, text.length)
                if (s < e) addStyle(MarkdownParser.toSpanStyle(span.type, isDark), s, e)
            }

            // Layer 1: code block backgrounds
            mdSpans.filter { it.type == MarkdownParser.SpanType.CodeBlockBg }.forEach(::applyMd)
            // Layer 2: user highlights
            highlightSpans.forEach { span ->
                val s = span.start.coerceIn(0, text.length)
                val e = span.end.coerceIn(s, text.length)
                if (s < e) addStyle(SpanStyle(background = span.color), s, e)
            }
            // Layer 3: markdown text styles
            mdSpans.filter { it.type != MarkdownParser.SpanType.CodeBlockBg && it.type !in CODE_COLOR_TYPES }
                .forEach(::applyMd)
            // Layer 4: code syntax colors
            mdSpans.filter { it.type in CODE_COLOR_TYPES }.forEach(::applyMd)
            // Layer 5: user bold / italic
            boldSpans.forEach { span ->
                val s = span.start.coerceIn(0, text.length)
                val e = span.end.coerceIn(s, text.length)
                if (s < e) addStyle(SpanStyle(fontWeight = FontWeight.Bold), s, e)
            }
            italicSpans.forEach { span ->
                val s = span.start.coerceIn(0, text.length)
                val e = span.end.coerceIn(s, text.length)
                if (s < e) addStyle(SpanStyle(fontStyle = FontStyle.Italic), s, e)
            }
            // Layer 6: text decorations (combine underline + strikethrough per character)
            if (underlineSpans.isNotEmpty() || strikethroughSpans.isNotEmpty()) {
                val decorations = arrayOfNulls<TextDecoration>(text.length)
                fun addDec(spans: Iterable<FormatSpan>, dec: TextDecoration) {
                    for (span in spans) {
                        val s = span.start.coerceIn(0, text.length)
                        val e = span.end.coerceIn(s, text.length)
                        for (i in s until e) {
                            decorations[i] = decorations[i]
                                ?.let { TextDecoration.combine(listOf(it, dec)) } ?: dec
                        }
                    }
                }
                addDec(underlineSpans, TextDecoration.Underline)
                addDec(strikethroughSpans, TextDecoration.LineThrough)
                var i = 0
                while (i < text.length) {
                    val dec = decorations[i]
                    if (dec == null) { i++; continue }
                    var j = i + 1
                    while (j < text.length && decorations[j] == dec) j++
                    addStyle(SpanStyle(textDecoration = dec), i, j)
                    i = j
                }
            }
            // Layer 7: user colors (highest priority)
            colorSpans.forEach { span ->
                val s = span.start.coerceIn(0, text.length)
                val e = span.end.coerceIn(s, text.length)
                if (s < e) addStyle(SpanStyle(color = span.color), s, e)
            }
        }
        return TextFieldValue(
            annotatedString = annotated,
            selection = TextRange(
                selection.start.coerceIn(0, text.length),
                selection.end.coerceIn(0, text.length),
            ),
            composition = composition,
        )
    }

    private fun computeChange(old: String, new: String): Triple<Int, Int, Int> {
        var prefix = 0
        while (prefix < old.length && prefix < new.length && old[prefix] == new[prefix]) prefix++
        var suffix = 0
        while (suffix < old.length - prefix && suffix < new.length - prefix
            && old[old.length - 1 - suffix] == new[new.length - 1 - suffix]) suffix++
        return Triple(prefix, old.length - suffix, new.length - suffix)
    }

    private fun adjustSpan(span: RichSpan, changeStart: Int, oldEnd: Int, newEnd: Int): RichSpan? {
        val delta = newEnd - oldEnd
        return when {
            span.end <= changeStart -> span
            span.start >= oldEnd -> span.copy(start = span.start + delta, end = span.end + delta)
            span.start >= changeStart && span.end <= oldEnd -> null
            span.start < changeStart && span.end > oldEnd -> span.copy(end = span.end + delta)
            span.start < changeStart -> span.copy(end = changeStart)
            else -> span.copy(start = newEnd, end = span.end + delta)
        }
    }

    private fun adjustFormatSpan(span: FormatSpan, changeStart: Int, oldEnd: Int, newEnd: Int): FormatSpan? {
        val delta = newEnd - oldEnd
        return when {
            span.end <= changeStart -> span
            span.start >= oldEnd -> FormatSpan(span.start + delta, span.end + delta)
            span.start >= changeStart && span.end <= oldEnd -> null
            span.start < changeStart && span.end > oldEnd -> FormatSpan(span.start, span.end + delta)
            span.start < changeStart -> FormatSpan(span.start, changeStart)
            else -> FormatSpan(newEnd, span.end + delta)
        }
    }

    private fun adjustOffset(offset: Int, changeStart: Int, oldEnd: Int, newEnd: Int): Int {
        val delta = newEnd - oldEnd
        return when {
            offset <= changeStart -> offset
            offset >= oldEnd -> offset + delta
            else -> changeStart
        }
    }

    private fun replaceInRange(list: SnapshotStateList<RichSpan>, start: Int, end: Int, color: Color?) {
        val result = mutableListOf<RichSpan>()
        for (span in list) {
            when {
                span.end <= start || span.start >= end -> result.add(span)
                span.start < start && span.end > end -> {
                    result.add(span.copy(end = start)); result.add(span.copy(start = end))
                }
                span.start < start -> result.add(span.copy(end = start))
                span.end > end -> result.add(span.copy(start = end))
            }
        }
        if (color != null) result.add(RichSpan(start, end, color))
        list.clear()
        list.addAll(result.filter { it.start < it.end }.sortedBy { it.start })
    }

    private fun replaceFormatRange(list: SnapshotStateList<FormatSpan>, start: Int, end: Int, add: Boolean) {
        val result = mutableListOf<FormatSpan>()
        for (span in list) {
            when {
                span.end <= start || span.start >= end -> result.add(span)
                span.start < start && span.end > end -> {
                    result.add(FormatSpan(span.start, start)); result.add(FormatSpan(end, span.end))
                }
                span.start < start -> result.add(FormatSpan(span.start, start))
                span.end > end -> result.add(FormatSpan(end, span.end))
            }
        }
        if (add) result.add(FormatSpan(start, end))
        list.clear()
        list.addAll(result.filter { it.start < it.end }.sortedBy { it.start })
    }
}
