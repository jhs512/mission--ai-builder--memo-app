package com.memo.app.data

import com.memo.app.domain.SearchResult
import java.io.File
import java.sql.Connection
import java.sql.DriverManager

class DesktopSearchIndex : SearchIndex {

    private val dbPath = "${System.getProperty("user.home")}/.config/mymemoapp/search.db"
    private val connection: Connection

    init {
        File(dbPath).parentFile?.mkdirs()
        connection = DriverManager.getConnection("jdbc:sqlite:$dbPath")
        connection.createStatement().executeUpdate(
            """
            CREATE VIRTUAL TABLE IF NOT EXISTS note_fts USING fts5(
                file_path UNINDEXED,
                title,
                body,
                tags
            )
            """.trimIndent()
        )
    }

    override suspend fun indexNote(filePath: String, title: String, body: String, tags: String) {
        // FTS5는 INSERT OR REPLACE 미지원 → delete + insert
        connection.prepareStatement("DELETE FROM note_fts WHERE file_path = ?").use { stmt ->
            stmt.setString(1, filePath)
            stmt.executeUpdate()
        }
        connection.prepareStatement(
            "INSERT INTO note_fts(file_path, title, body, tags) VALUES (?, ?, ?, ?)"
        ).use { stmt ->
            stmt.setString(1, filePath)
            stmt.setString(2, title)
            stmt.setString(3, body)
            stmt.setString(4, tags)
            stmt.executeUpdate()
        }
    }

    override suspend fun removeNote(filePath: String) {
        connection.prepareStatement("DELETE FROM note_fts WHERE file_path = ?").use { stmt ->
            stmt.setString(1, filePath)
            stmt.executeUpdate()
        }
    }

    override suspend fun search(query: String): List<SearchResult> {
        if (query.isBlank()) return emptyList()
        val ftsQuery = prepareQuery(query)
        return try {
            connection.prepareStatement(
                "SELECT file_path, title, tags, body " +
                "FROM note_fts WHERE note_fts MATCH ? ORDER BY rank LIMIT 50"
            ).use { stmt ->
                stmt.setString(1, ftsQuery)
                val rs = stmt.executeQuery()
                val results = mutableListOf<SearchResult>()
                while (rs.next()) {
                    results.add(
                        SearchResult(
                            filePath = rs.getString("file_path"),
                            title = rs.getString("title"),
                            tags = rs.getString("tags")
                                .split(",")
                                .filter { it.isNotEmpty() },
                            snippet = extractSnippet(
                                body = rs.getString("body"),
                                query = query,
                            ),
                        )
                    )
                }
                results
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun clear() {
        connection.createStatement().executeUpdate("DELETE FROM note_fts")
    }

    fun close() = connection.close()

    private fun prepareQuery(raw: String): String =
        raw.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word ->
                val safe = word.replace("\"", "")
                "\"$safe\"*"
            }

    private fun extractSnippet(body: String, query: String): String {
        val words = query.lowercase().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        val matchLine = body.lines().firstOrNull { line ->
            words.any { word -> line.lowercase().contains(word) }
        }
        return (matchLine ?: body.lines().firstOrNull() ?: "")
            .trim()
            .take(120)
    }
}
