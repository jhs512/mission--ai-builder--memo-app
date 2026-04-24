package com.back.data

import kotlinx.datetime.Clock

data class Note(
    val id: Long,
    val title: String,
    val content: String,
    val richData: String?,
    val categoryId: Long?,
    val createdAt: Long,
    val updatedAt: Long,
    val isLocked: Boolean = false,
    val lockSalt: String? = null,
    val deletedAt: Long? = null,
)

fun titleFromContent(content: String): String =
    content.lines().firstOrNull { it.isNotBlank() }?.take(60) ?: "제목 없는 메모"

fun now(): Long = Clock.System.now().toEpochMilliseconds()

fun formatTimestamp(timestamp: Long): String {
    val diff = now() - timestamp
    return when {
        diff < 60_000L -> "방금"
        diff < 3_600_000L -> "${diff / 60_000}분 전"
        diff < 86_400_000L -> "${diff / 3_600_000}시간 전"
        diff < 604_800_000L -> "${diff / 86_400_000}일 전"
        else -> "${diff / 604_800_000}주 전"
    }
}
