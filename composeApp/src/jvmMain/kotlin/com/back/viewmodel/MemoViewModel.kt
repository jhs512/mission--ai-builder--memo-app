package com.back.viewmodel

import androidx.compose.runtime.*
import com.back.data.MemoRepository
import com.back.model.Memo
import kotlinx.coroutines.*
import java.util.UUID

enum class SortOrder(val label: String) {
    NEWEST("최신순"),
    OLDEST("오래된순"),
    NAME("이름순")
}

class MemoViewModel {
    private val repository = MemoRepository()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    var memos by mutableStateOf(emptyList<Memo>())
        private set
    var selectedMemoId by mutableStateOf<String?>(null)
        private set
    var searchQuery by mutableStateOf("")
    var isDarkMode by mutableStateOf(false)
    var selectedTag by mutableStateOf<String?>(null)
    var sortOrder by mutableStateOf(SortOrder.NEWEST)

    val selectedMemo: Memo?
        get() = memos.find { it.id == selectedMemoId }

    val allTags: List<String>
        get() = memos.flatMap { it.tags }.distinct().sorted()

    val filteredMemos: List<Memo>
        get() {
            var result = memos
            val q = searchQuery.trim().lowercase()
            if (q.isNotEmpty()) {
                result = result.filter {
                    it.title.lowercase().contains(q) ||
                    it.content.lowercase().contains(q) ||
                    it.tags.any { t -> t.lowercase().contains(q) }
                }
            }
            selectedTag?.let { tag -> result = result.filter { it.tags.contains(tag) } }
            result = when (sortOrder) {
                SortOrder.NEWEST -> result.sortedByDescending { it.updatedAt }
                SortOrder.OLDEST -> result.sortedBy { it.updatedAt }
                SortOrder.NAME -> result.sortedBy { it.title.lowercase() }
            }
            return result
        }

    init { loadMemos() }

    private fun loadMemos() {
        scope.launch {
            val loaded = repository.loadMemos()
            withContext(Dispatchers.Main) {
                memos = loaded
                selectedMemoId = loaded.firstOrNull()?.id
            }
        }
    }

    fun createMemo() {
        val now = System.currentTimeMillis()
        val memo = Memo(id = UUID.randomUUID().toString(), title = "새 메모", createdAt = now, updatedAt = now)
        memos = listOf(memo) + memos
        selectedMemoId = memo.id
        persistMemos()
    }

    fun selectMemo(id: String) { selectedMemoId = id }

    fun updateMemo(updated: Memo) {
        val m = updated.copy(updatedAt = System.currentTimeMillis())
        memos = memos.map { if (it.id == m.id) m else it }
        persistMemos()
    }

    fun deleteMemo(id: String) {
        val idx = memos.indexOfFirst { it.id == id }
        memos = memos.filter { it.id != id }
        if (selectedMemoId == id)
            selectedMemoId = memos.getOrNull(maxOf(0, idx - 1))?.id ?: memos.firstOrNull()?.id
        persistMemos()
    }

    private fun persistMemos() {
        val snapshot = memos
        scope.launch { repository.saveMemos(snapshot) }
    }
}
