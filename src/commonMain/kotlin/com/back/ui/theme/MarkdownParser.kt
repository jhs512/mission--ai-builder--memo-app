package com.back.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object MarkdownParser {

    enum class SpanType {
        H1, H2, H3, Bold, Italic, InlineCode,
        CodeBlockBg, CodeKeyword, CodeString, CodeComment, CodeNumber,
    }

    data class MdSpan(val start: Int, val end: Int, val type: SpanType)

    private val KEYWORDS: Map<String, Set<String>> = mapOf(
        "kotlin" to setOf(
            "fun", "val", "var", "class", "object", "interface", "if", "else", "when",
            "for", "while", "do", "return", "import", "package", "data", "suspend",
            "override", "private", "public", "protected", "internal", "companion",
            "sealed", "enum", "abstract", "open", "final", "null", "true", "false",
            "is", "as", "in", "by", "init", "constructor", "get", "set", "this",
            "super", "throw", "try", "catch", "finally", "typealias", "reified",
            "inline", "crossinline", "noinline", "lateinit", "it",
        ),
        "kt" to setOf("fun", "val", "var", "class", "object", "interface", "if", "else", "when", "for", "while", "return", "import"),
        "java" to setOf(
            "public", "private", "protected", "class", "interface", "extends", "implements",
            "if", "else", "for", "while", "do", "return", "import", "package", "new",
            "this", "super", "static", "final", "void", "int", "long", "double", "float",
            "boolean", "char", "byte", "short", "null", "true", "false", "try", "catch",
            "finally", "throw", "throws", "abstract", "synchronized", "volatile", "enum", "instanceof",
        ),
        "python" to setOf(
            "def", "class", "if", "else", "elif", "for", "while", "import", "from",
            "return", "True", "False", "None", "and", "or", "not", "in", "is", "lambda",
            "with", "as", "try", "except", "finally", "raise", "pass", "break", "continue",
            "yield", "async", "await", "global", "nonlocal", "del", "assert", "print",
        ),
        "py" to setOf("def", "class", "if", "else", "elif", "for", "while", "import", "from", "return", "True", "False", "None"),
        "javascript" to setOf(
            "function", "const", "let", "var", "class", "if", "else", "for", "while",
            "return", "import", "export", "default", "new", "this", "typeof", "instanceof",
            "null", "undefined", "true", "false", "async", "await", "try", "catch",
            "finally", "throw", "switch", "case", "break", "continue", "of", "in", "from", "extends",
        ),
        "js" to setOf("function", "const", "let", "var", "class", "if", "else", "for", "while", "return", "import", "export", "new"),
        "typescript" to setOf(
            "function", "const", "let", "var", "class", "if", "else", "for", "while",
            "return", "import", "export", "type", "interface", "enum", "implements",
            "extends", "new", "this", "typeof", "null", "undefined", "true", "false",
            "async", "await", "try", "catch", "finally", "throw", "switch", "case",
        ),
        "ts" to setOf("function", "const", "let", "var", "class", "if", "else", "for", "while", "return", "import", "export"),
        "swift" to setOf(
            "func", "var", "let", "class", "struct", "enum", "protocol", "extension",
            "if", "else", "for", "while", "return", "import", "guard", "switch", "case",
            "break", "continue", "init", "self", "super", "nil", "true", "false",
            "try", "catch", "throw", "async", "await", "where", "in", "as", "is",
            "typealias", "override", "mutating", "static", "final",
        ),
        "c" to setOf(
            "if", "else", "for", "while", "do", "return", "int", "long", "double",
            "float", "char", "void", "struct", "typedef", "enum", "union", "switch",
            "case", "break", "continue", "sizeof", "NULL", "true", "false",
        ),
        "cpp" to setOf(
            "if", "else", "for", "while", "do", "return", "int", "long", "double",
            "float", "char", "void", "struct", "class", "template", "namespace", "using",
            "public", "private", "protected", "virtual", "override", "nullptr", "true",
            "false", "new", "delete", "this", "const", "auto",
        ),
        "rust" to setOf(
            "fn", "let", "mut", "const", "struct", "enum", "impl", "trait", "if", "else",
            "for", "while", "loop", "return", "use", "mod", "pub", "crate", "self", "super",
            "match", "in", "as", "where", "type", "true", "false", "None", "Some", "Ok",
            "Err", "async", "await",
        ),
        "go" to setOf(
            "func", "var", "const", "type", "struct", "interface", "if", "else", "for",
            "return", "import", "package", "go", "chan", "select", "case", "break",
            "continue", "defer", "range", "make", "new", "nil", "true", "false",
        ),
        "sql" to setOf(
            "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
            "DELETE", "CREATE", "TABLE", "DROP", "ALTER", "ADD", "COLUMN", "INDEX",
            "PRIMARY", "KEY", "FOREIGN", "REFERENCES", "JOIN", "LEFT", "RIGHT", "INNER",
            "OUTER", "ON", "AS", "AND", "OR", "NOT", "NULL", "DEFAULT", "CONSTRAINT",
            "UNIQUE", "AUTO_INCREMENT", "INTEGER", "TEXT", "REAL", "BOOLEAN",
        ),
        "shell" to setOf("if", "then", "else", "elif", "fi", "for", "while", "do", "done", "case", "esac", "in", "function", "return", "echo", "exit", "export", "source", "local"),
        "bash" to setOf("if", "then", "else", "elif", "fi", "for", "while", "do", "done", "case", "esac", "in", "function", "return", "echo", "exit", "export", "source", "local"),
        "sh" to setOf("if", "then", "else", "fi", "for", "while", "do", "done", "echo"),
    )

    private val LINE_COMMENT: Map<String, String> = mapOf(
        "kotlin" to "//", "kt" to "//",
        "java" to "//",
        "javascript" to "//", "js" to "//",
        "typescript" to "//", "ts" to "//",
        "swift" to "//",
        "c" to "//", "cpp" to "//",
        "rust" to "//",
        "go" to "//",
        "python" to "#", "py" to "#",
        "shell" to "#", "bash" to "#", "sh" to "#",
        "sql" to "--",
    )

    // ── Public API ────────────────────────────────────────────────────────────

    fun parse(text: String): List<MdSpan> {
        val result = mutableListOf<MdSpan>()
        var inBlock = false
        var blockLang = ""
        var blockStart = 0
        var i = 0

        while (i <= text.length) {
            val nl = text.indexOf('\n', i)
            val lineEnd = if (nl == -1) text.length else nl
            val line = text.substring(i, lineEnd)

            when {
                !inBlock && line.trimStart().startsWith("```") -> {
                    inBlock = true
                    blockLang = line.trimStart().removePrefix("```").trim().lowercase()
                    blockStart = i
                }
                inBlock && line.trimStart().startsWith("```") -> {
                    result.add(MdSpan(blockStart, lineEnd, SpanType.CodeBlockBg))
                    highlightBlock(blockStart, text.substring(blockStart, lineEnd), blockLang, result)
                    inBlock = false
                }
                !inBlock -> when {
                    line.startsWith("# ") -> result.add(MdSpan(i, lineEnd, SpanType.H1))
                    line.startsWith("## ") -> result.add(MdSpan(i, lineEnd, SpanType.H2))
                    line.startsWith("### ") -> result.add(MdSpan(i, lineEnd, SpanType.H3))
                    else -> parseInline(i, line, result)
                }
            }

            if (nl == -1) break
            i = nl + 1
        }

        if (inBlock) {
            result.add(MdSpan(blockStart, text.length, SpanType.CodeBlockBg))
            highlightBlock(blockStart, text.substring(blockStart), blockLang, result)
        }

        return result
    }

    fun toSpanStyle(type: SpanType, isDark: Boolean): SpanStyle = when (type) {
        SpanType.H1 -> SpanStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp)
        SpanType.H2 -> SpanStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp)
        SpanType.H3 -> SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        SpanType.Bold -> SpanStyle(fontWeight = FontWeight.Bold)
        SpanType.Italic -> SpanStyle(fontStyle = FontStyle.Italic)
        SpanType.InlineCode -> SpanStyle(
            fontFamily = FontFamily.Monospace,
            background = if (isDark) Color(0x30FFFFFF) else Color(0x18000000),
            fontSize = 13.sp,
        )
        SpanType.CodeBlockBg -> SpanStyle(
            fontFamily = FontFamily.Monospace,
            background = if (isDark) Color(0x28FFFFFF) else Color(0x10000000),
            fontSize = 13.sp,
        )
        SpanType.CodeKeyword -> SpanStyle(color = Color(0xFF57AFF9))
        SpanType.CodeString -> SpanStyle(color = Color(0xFFFC9D64))
        SpanType.CodeComment -> SpanStyle(color = Color(0xFF8E8E93))
        SpanType.CodeNumber -> SpanStyle(color = Color(0xFFBF7BE8))
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun parseInline(offset: Int, line: String, result: MutableList<MdSpan>) {
        var i = 0
        while (i < line.length) {
            when {
                line.startsWith("**", i) -> {
                    val end = line.indexOf("**", i + 2)
                    if (end != -1) { result.add(MdSpan(offset + i, offset + end + 2, SpanType.Bold)); i = end + 2 }
                    else i++
                }
                line[i] == '*' && (i + 1 >= line.length || line[i + 1] != '*') -> {
                    val end = line.indexOf('*', i + 1)
                    if (end != -1 && (end + 1 >= line.length || line[end + 1] != '*')) {
                        result.add(MdSpan(offset + i, offset + end + 1, SpanType.Italic)); i = end + 1
                    } else i++
                }
                line[i] == '`' -> {
                    val end = line.indexOf('`', i + 1)
                    if (end != -1) { result.add(MdSpan(offset + i, offset + end + 1, SpanType.InlineCode)); i = end + 1 }
                    else i++
                }
                else -> i++
            }
        }
    }

    private fun highlightBlock(
        blockOffset: Int,
        block: String,
        lang: String,
        result: MutableList<MdSpan>,
    ) {
        val keywords = KEYWORDS[lang] ?: emptySet()
        val commentPrefix = LINE_COMMENT[lang]
        var pos = blockOffset
        var lineIdx = 0
        var i = 0

        while (true) {
            val nl = block.indexOf('\n', i)
            val lineEnd = if (nl == -1) block.length else nl
            val line = block.substring(i, lineEnd)

            val isFence = line.trimStart().startsWith("```")
            if (lineIdx != 0 && !isFence) {
                highlightLine(pos, line, keywords, commentPrefix, result)
            }

            lineIdx++
            if (nl == -1) break
            pos += line.length + 1
            i = nl + 1
        }
    }

    private fun highlightLine(
        offset: Int,
        line: String,
        keywords: Set<String>,
        commentPrefix: String?,
        result: MutableList<MdSpan>,
    ) {
        val commentAt = if (commentPrefix != null) line.indexOf(commentPrefix) else -1
        var i = 0

        while (i < line.length) {
            if (commentAt != -1 && i >= commentAt) {
                result.add(MdSpan(offset + commentAt, offset + line.length, SpanType.CodeComment))
                break
            }
            val ch = line[i]
            when {
                ch == '"' || ch == '\'' -> {
                    var j = i + 1
                    while (j < line.length && line[j] != ch) {
                        if (line[j] == '\\') j++
                        j++
                    }
                    val end = if (j < line.length) j + 1 else j
                    result.add(MdSpan(offset + i, offset + end, SpanType.CodeString))
                    i = end
                }
                ch.isLetter() || ch == '_' -> {
                    var j = i
                    while (j < line.length && (line[j].isLetterOrDigit() || line[j] == '_')) j++
                    if (line.substring(i, j) in keywords)
                        result.add(MdSpan(offset + i, offset + j, SpanType.CodeKeyword))
                    i = j
                }
                ch.isDigit() -> {
                    var j = i
                    while (j < line.length && (line[j].isDigit() || line[j] == '.' || line[j] == 'x' || line[j] == 'X')) j++
                    result.add(MdSpan(offset + i, offset + j, SpanType.CodeNumber))
                    i = j
                }
                else -> i++
            }
        }
    }
}
