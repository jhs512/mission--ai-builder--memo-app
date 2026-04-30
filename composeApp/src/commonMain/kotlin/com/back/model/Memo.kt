package com.back.model

import kotlinx.serialization.Serializable

@Serializable
data class Memo(
    val id: String,
    val title: String = "",
    val content: String = "",
    val tags: List<String> = emptyList(),
    val tagColors: Map<String, Long> = emptyMap(),  // tag name → ARGB color
    val backgroundColor: Long = 0xFFFFFFFF,
    val fontSize: Int = 15,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
