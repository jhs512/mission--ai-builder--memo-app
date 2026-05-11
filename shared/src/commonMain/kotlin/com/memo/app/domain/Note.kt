package com.memo.app.domain

import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val id: String,
    val title: String,
    val content: String,
    val tags: List<String> = emptyList(),
    val filePath: String,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
)
