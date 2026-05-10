package com.memo.app.data

import com.memo.app.domain.FileNode
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath

class DesktopFileSystemManager : FileSystemManager {
    private val fs = FileSystem.SYSTEM

    override fun buildFileTree(rootPath: String): FileNode =
        buildNode(rootPath.toPath())

    private fun buildNode(path: Path): FileNode {
        val isDir = fs.metadata(path).isDirectory
        return if (isDir) {
            val children = fs.list(path)
                .filter { child ->
                    val meta = fs.metadata(child)
                    meta.isDirectory || child.name.endsWith(".md")
                }
                .sortedWith(
                    compareBy(
                        { !fs.metadata(it).isDirectory },
                        { it.name.lowercase() },
                    )
                )
                .map { buildNode(it) }
            FileNode(
                name = path.name,
                path = path.toString(),
                isDirectory = true,
                children = children,
            )
        } else {
            FileNode(
                name = path.name,
                path = path.toString(),
                isDirectory = false,
            )
        }
    }

    override fun readFile(path: String): String =
        fs.read(path.toPath()) { readUtf8() }

    override fun writeFile(path: String, content: String) {
        val p = path.toPath()
        p.parent?.let { fs.createDirectories(it) }
        fs.write(p) { writeUtf8(content) }
    }

    override fun createDirectory(path: String) {
        fs.createDirectories(path.toPath())
    }

    override fun deleteFile(path: String) {
        fs.delete(path.toPath())
    }

    override fun renameFile(path: String, newName: String): String {
        val src = path.toPath()
        val dest = src.parent!! / newName
        fs.atomicMove(src, dest)
        return dest.toString()
    }

    override fun copyFile(path: String): String {
        val src = path.toPath()
        val baseName = src.name.removeSuffix(".md")
        var dest = src.parent!! / "$baseName-복사본.md"
        var n = 1
        while (fs.exists(dest)) {
            dest = src.parent!! / "$baseName-복사본$n.md"
            n++
        }
        fs.copy(src, dest)
        return dest.toString()
    }

    override fun listMarkdownFiles(rootPath: String): List<String> {
        val result = mutableListOf<String>()
        collectMarkdownFiles(rootPath.toPath(), result)
        return result
    }

    private fun collectMarkdownFiles(dir: Path, result: MutableList<String>) {
        try {
            fs.list(dir).forEach { path ->
                if (fs.metadata(path).isDirectory) collectMarkdownFiles(path, result)
                else if (path.name.endsWith(".md")) result.add(path.toString())
            }
        } catch (_: Exception) {}
    }
}
