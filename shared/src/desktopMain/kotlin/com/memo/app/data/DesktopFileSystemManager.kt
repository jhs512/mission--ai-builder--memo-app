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
}
