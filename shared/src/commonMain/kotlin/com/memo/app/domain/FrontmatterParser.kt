package com.memo.app.domain

object FrontmatterParser {

    fun extractTags(content: String): List<String> =
        extractFrontmatter(content)?.let { parseTags(it) } ?: emptyList()

    fun stripFrontmatter(content: String): String {
        if (!content.startsWith("---")) return content
        val end = content.indexOf("\n---", 3).takeIf { it != -1 } ?: return content
        return content.substring(end + 4).trimStart('\n')
    }

    private fun extractFrontmatter(content: String): String? {
        if (!content.startsWith("---")) return null
        val end = content.indexOf("\n---", 3).takeIf { it != -1 } ?: return null
        return content.substring(3, end).trim()
    }

    private fun parseTags(yaml: String): List<String> {
        val lines = yaml.lines()
        val idx = lines.indexOfFirst { it.trimStart().startsWith("tags:") }
        if (idx == -1) return emptyList()

        val value = lines[idx].substringAfter("tags:").trim()
        return when {
            // 인라인 리스트: tags: [tag1, tag2]
            value.startsWith('[') -> value
                .removeSurrounding("[", "]")
                .split(',')
                .map { it.trim().unquote() }
                .filter { it.isNotEmpty() }
            // 블록 리스트:
            // tags:
            //   - tag1
            value.isEmpty() -> lines.drop(idx + 1)
                .takeWhile { it.startsWith("  ") || it.startsWith("\t") }
                .filter { it.trimStart().startsWith("-") }
                .map { it.trimStart().removePrefix("-").trim().unquote() }
                .filter { it.isNotEmpty() }
            // 단일 값: tags: mytag
            else -> listOf(value.unquote())
        }
    }

    private fun String.unquote(): String =
        removeSurrounding("\"").removeSurrounding("'")
}
