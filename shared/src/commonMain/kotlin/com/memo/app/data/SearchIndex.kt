package com.memo.app.data

import com.memo.app.domain.SearchResult

interface SearchIndex {
    suspend fun indexNote(filePath: String, title: String, body: String, tags: String)
    suspend fun removeNote(filePath: String)
    suspend fun search(query: String): List<SearchResult>
    suspend fun clear()
}
