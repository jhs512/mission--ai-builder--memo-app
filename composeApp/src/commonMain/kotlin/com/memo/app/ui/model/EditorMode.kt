package com.memo.app.ui.model

enum class EditorMode {
    PREVIEW, EDIT, SPLIT;

    fun next(): EditorMode = when (this) {
        PREVIEW -> EDIT
        EDIT -> SPLIT
        SPLIT -> PREVIEW
    }
}
