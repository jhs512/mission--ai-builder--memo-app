package service

data class SearchResult(val index: Int, val length: Int)

object SearchService {
    fun findNext(text: String, query: String, startIndex: Int, wrapAround: Boolean = true): SearchResult? {
        if (query.isEmpty() || text.isEmpty()) return null
        val idx = text.indexOf(query, startIndex, ignoreCase = true)
        if (idx >= 0) return SearchResult(idx, query.length)
        if (!wrapAround) return null
        val wrapped = text.indexOf(query, 0, ignoreCase = true)
        return if (wrapped >= 0) SearchResult(wrapped, query.length) else null
    }

    fun findPrevious(text: String, query: String, startIndex: Int, wrapAround: Boolean = true): SearchResult? {
        if (query.isEmpty() || text.isEmpty()) return null
        val from = (startIndex - 1).coerceAtLeast(0)
        val idx = text.lastIndexOf(query, from, ignoreCase = true)
        if (idx >= 0) return SearchResult(idx, query.length)
        if (!wrapAround) return null
        val wrapped = text.lastIndexOf(query, text.length - 1, ignoreCase = true)
        return if (wrapped >= 0) SearchResult(wrapped, query.length) else null
    }

    fun replaceAll(text: String, query: String, replacement: String): Pair<String, Int> {
        if (query.isEmpty()) return text to 0
        var count = 0
        var idx = 0
        while (true) {
            idx = text.indexOf(query, idx, ignoreCase = true)
            if (idx < 0) break
            count++
            idx += query.length
        }
        return text.replace(query, replacement, ignoreCase = true) to count
    }
}
