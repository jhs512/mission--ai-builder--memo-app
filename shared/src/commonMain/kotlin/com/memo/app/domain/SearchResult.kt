package com.memo.app.domain

data class SearchResult(
    val filePath: String,
    val title: String,
    val tags: List<String> = emptyList(),
    val snippet: String = "",
)
