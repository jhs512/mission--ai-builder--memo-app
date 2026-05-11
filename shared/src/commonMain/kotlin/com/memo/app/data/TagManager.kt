package com.memo.app.data

import com.memo.app.domain.FrontmatterParser

class TagManager(private val fileSystemManager: FileSystemManager) {

    fun buildTagIndex(rootPath: String): Map<String, List<String>> {
        val files = fileSystemManager.listMarkdownFiles(rootPath)
        val index = mutableMapOf<String, MutableList<String>>()
        files.forEach { filePath ->
            try {
                val content = fileSystemManager.readFile(filePath)
                FrontmatterParser.extractTags(content).forEach { tag ->
                    index.getOrPut(tag) { mutableListOf() }.add(filePath)
                }
            } catch (_: Exception) {}
        }
        return index.toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }
}
