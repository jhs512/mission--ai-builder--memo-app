package com.memo.app.data

import com.memo.app.domain.FileNode

interface FileSystemManager {
    fun buildFileTree(rootPath: String): FileNode
    fun readFile(path: String): String
    fun writeFile(path: String, content: String)
    fun createDirectory(path: String)
    fun deleteFile(path: String)
    fun renameFile(path: String, newName: String): String
    fun copyFile(path: String): String
    fun listMarkdownFiles(rootPath: String): List<String>
}
