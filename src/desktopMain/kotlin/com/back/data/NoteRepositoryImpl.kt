package com.back.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.back.NoteEncryptor
import com.back.RICH_SEPARATOR
import com.back.database.MemoDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class NoteRepositoryImpl : NoteRepository {

    private val driver: SqlDriver = openOrCreateDatabase()
    private val db = MemoDatabase(driver)

    // ── Database setup ─────────────────────────────────────────────────────

    private fun openOrCreateDatabase(): SqlDriver {
        val dbFile = File(
            System.getProperty("user.home"),
            "Library/Application Support/Memo/memo.db",
        ).also { it.parentFile?.mkdirs() }

        return if (!dbFile.exists() || dbFile.length() == 0L) {
            createFresh(dbFile)
        } else {
            val drv = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
            val currentVersion = readVersion(drv)
            val targetVersion = MemoDatabase.Schema.version
            when {
                currentVersion >= targetVersion -> drv
                else -> {
                    try {
                        MemoDatabase.Schema.migrate(drv, currentVersion, targetVersion)
                        drv
                    } catch (e: Exception) {
                        try {
                            drv.execute(null, "PRAGMA user_version = $targetVersion", 0, null)
                            drv
                        } catch (e2: Exception) {
                            drv.close(); dbFile.delete(); createFresh(dbFile)
                        }
                    }
                }
            }.also { ensureColumns(it) }
        }
    }

    // 버전 관리가 꼬인 경우를 대비해 실제 컬럼 존재 여부를 직접 확인하고 없으면 추가
    private fun ensureColumns(drv: SqlDriver) {
        val columns = drv.executeQuery(
            identifier = null,
            sql = "PRAGMA table_info(Note)",
            mapper = { cursor ->
                val names = mutableSetOf<String>()
                while (cursor.next().value) {
                    cursor.getString(1)?.let { names.add(it) }
                }
                QueryResult.Value(names)
            },
            parameters = 0,
        ).value ?: emptySet()

        if ("is_locked" !in columns)
            drv.execute(null, "ALTER TABLE Note ADD COLUMN is_locked INTEGER NOT NULL DEFAULT 0", 0, null)
        if ("lock_salt" !in columns)
            drv.execute(null, "ALTER TABLE Note ADD COLUMN lock_salt TEXT DEFAULT NULL", 0, null)
        if ("deleted_at" !in columns)
            drv.execute(null, "ALTER TABLE Note ADD COLUMN deleted_at INTEGER DEFAULT NULL", 0, null)

        drv.execute(null, "PRAGMA user_version = ${MemoDatabase.Schema.version}", 0, null)
    }

    private fun createFresh(dbFile: File): SqlDriver {
        val drv = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        MemoDatabase.Schema.create(drv)
        return drv
    }

    private fun readVersion(drv: SqlDriver): Long =
        drv.executeQuery(
            identifier = null,
            sql = "PRAGMA user_version",
            mapper = { cursor ->
                QueryResult.Value(if (cursor.next().value) cursor.getLong(0) ?: 0L else 0L)
            },
            parameters = 0,
        ).value ?: 0L

    // ── Note ──────────────────────────────────────────────────────────────

    override suspend fun getAllNotes(): List<Note> = withContext(Dispatchers.IO) {
        db.noteQueries.getAllNotes().executeAsList().map { it.toDomain() }
    }

    override suspend fun getNotesByCategory(categoryId: Long): List<Note> = withContext(Dispatchers.IO) {
        db.noteQueries.getNotesByCategory(categoryId).executeAsList().map { it.toDomain() }
    }

    override suspend fun createNote(categoryId: Long?): Note = withContext(Dispatchers.IO) {
        val ts = now()
        var newId = -1L
        db.transaction {
            db.noteQueries.insertNote(
                title = "제목 없는 메모", content = "", rich_data = null,
                category_id = categoryId, created_at = ts, updated_at = ts,
            )
            newId = db.noteQueries.getLastInsertRowId().executeAsOne()
        }
        Note(id = newId, title = "제목 없는 메모", content = "", richData = null,
             categoryId = categoryId, createdAt = ts, updatedAt = ts)
    }

    override suspend fun updateNote(id: Long, content: String, richData: String?) =
        withContext(Dispatchers.IO) {
            db.noteQueries.updateNote(
                content = content, title = titleFromContent(content),
                rich_data = richData, updated_at = now(), id = id,
            )
        }

    override suspend fun updateNoteCategory(id: Long, categoryId: Long?) =
        withContext(Dispatchers.IO) {
            db.noteQueries.updateNoteCategory(category_id = categoryId, updated_at = now(), id = id)
        }

    override suspend fun deleteNote(id: Long) = withContext(Dispatchers.IO) {
        db.noteQueries.deleteNote(id)
    }

    // ── Trash ──────────────────────────────────────────────────────────────

    override suspend fun moveToTrash(id: Long) = withContext(Dispatchers.IO) {
        db.noteQueries.moveToTrash(deleted_at = now(), id = id)
    }

    override suspend fun restoreNote(id: Long) = withContext(Dispatchers.IO) {
        db.noteQueries.restoreNote(id)
    }

    override suspend fun getTrashedNotes(): List<Note> = withContext(Dispatchers.IO) {
        db.noteQueries.getTrashedNotes().executeAsList().map { it.toDomain() }
    }

    override suspend fun emptyTrash() = withContext(Dispatchers.IO) {
        db.noteQueries.emptyTrash()
    }

    override suspend fun purgeExpiredTrash() = withContext(Dispatchers.IO) {
        val cutoff = now() - 30L * 24 * 60 * 60 * 1000
        db.noteQueries.purgeExpiredTrash(cutoff)
    }

    // ── Lock / Unlock ─────────────────────────────────────────────────────

    override suspend fun lockNote(id: Long, content: String, richData: String?, password: String): Boolean =
        withContext(Dispatchers.IO) {
            val combined = content + RICH_SEPARATOR + (richData ?: "")
            val (encrypted, salt) = NoteEncryptor.encrypt(combined, password)
            db.noteQueries.lockNote(
                content = encrypted, lock_salt = salt, updated_at = now(), id = id,
            )
            true
        }

    override suspend fun unlockNote(id: Long, password: String): Pair<String, String?>? =
        withContext(Dispatchers.IO) {
            val row = db.noteQueries.getNoteById(id).executeAsOne()
            if (row.is_locked != 1L) return@withContext null
            val salt = row.lock_salt ?: return@withContext null
            val decrypted = NoteEncryptor.decrypt(row.content, password, salt) ?: return@withContext null
            val parts = decrypted.split(RICH_SEPARATOR, limit = 2)
            val plainContent = parts[0]
            val richData = parts.getOrNull(1)?.ifEmpty { null }
            db.noteQueries.unlockNote(
                content = plainContent, rich_data = richData, updated_at = now(), id = id,
            )
            plainContent to richData
        }

    // ── Category ──────────────────────────────────────────────────────────

    override suspend fun getAllCategories(): List<Category> = withContext(Dispatchers.IO) {
        db.categoryQueries.getAllCategories().executeAsList().map { it.toDomain() }
    }

    override suspend fun createCategory(name: String): Category = withContext(Dispatchers.IO) {
        val ts = now()
        var newId = -1L
        db.transaction {
            db.categoryQueries.insertCategory(name = name, created_at = ts)
            newId = db.noteQueries.getLastInsertRowId().executeAsOne()
        }
        Category(id = newId, name = name, createdAt = ts)
    }

    override suspend fun deleteCategory(id: Long) = withContext(Dispatchers.IO) {
        db.transaction {
            db.noteQueries.clearCategoryFromNotes(id)
            db.categoryQueries.deleteCategory(id)
        }
    }

    // ── Mapping ───────────────────────────────────────────────────────────

    private fun com.back.database.Note.toDomain() = Note(
        id = id, title = title, content = content, richData = rich_data,
        categoryId = category_id, createdAt = created_at, updatedAt = updated_at,
        isLocked = is_locked == 1L, lockSalt = lock_salt, deletedAt = deleted_at,
    )

    private fun com.back.database.GetTrashedNotes.toDomain() = Note(
        id = id, title = title, content = content, richData = rich_data,
        categoryId = category_id, createdAt = created_at, updatedAt = updated_at,
        isLocked = is_locked == 1L, lockSalt = lock_salt, deletedAt = deleted_at,
    )

    private fun com.back.database.Category.toDomain() = Category(
        id = id, name = name, createdAt = created_at,
    )
}
