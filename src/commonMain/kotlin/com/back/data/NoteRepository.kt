package com.back.data

interface NoteRepository {
    suspend fun getAllNotes(): List<Note>
    suspend fun getNotesByCategory(categoryId: Long): List<Note>
    suspend fun createNote(categoryId: Long? = null): Note
    suspend fun updateNote(id: Long, content: String, richData: String?)
    suspend fun updateNoteCategory(id: Long, categoryId: Long?)
    suspend fun deleteNote(id: Long)

    // Lock / unlock
    suspend fun lockNote(id: Long, content: String, richData: String?, password: String): Boolean
    suspend fun unlockNote(id: Long, password: String): Pair<String, String?>?  // null = wrong password

    // Trash
    suspend fun moveToTrash(id: Long)
    suspend fun restoreNote(id: Long)
    suspend fun getTrashedNotes(): List<Note>
    suspend fun emptyTrash()
    suspend fun purgeExpiredTrash()

    suspend fun getAllCategories(): List<Category>
    suspend fun createCategory(name: String): Category
    suspend fun deleteCategory(id: Long)
}
