package com.memo.app.data

import com.memo.app.domain.FileNode

interface FileSystemManager {
    fun buildFileTree(rootPath: String): FileNode
    fun readFile(path: String): String
    fun writeFile(path: String, content: String)
    fun listMarkdownFiles(rootPath: String): List<String>
}
