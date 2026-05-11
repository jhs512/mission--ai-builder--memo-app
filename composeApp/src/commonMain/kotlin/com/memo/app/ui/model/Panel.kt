package com.memo.app.ui.model

enum class SplitDirection { HORIZONTAL, VERTICAL }

data class Panel(
    val id: String,
    val tabs: List<EditorTab> = emptyList(),
    val activeTabId: String? = null,
) {
    val activeTab: EditorTab?
        get() = tabs.find { it.id == activeTabId } ?: tabs.firstOrNull()
}
