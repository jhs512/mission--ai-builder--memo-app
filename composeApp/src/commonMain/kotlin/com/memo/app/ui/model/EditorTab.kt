package com.memo.app.ui.model

data class EditorTab(
    val id: String,
    val filePath: String,
    val isDirty: Boolean = false,
) {
    val title: String get() = filePath.substringAfterLast("/")
}
