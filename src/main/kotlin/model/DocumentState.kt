package model

data class DocumentState(
    val content: String = "",
    val filePath: String? = null,
    val fileName: String = "제목 없음",
    val isDirty: Boolean = false,
    val wordWrap: Boolean = true,
    val zoomLevel: Float = 1.0f,
    val cursorLine: Int = 1,
    val cursorColumn: Int = 1
)
