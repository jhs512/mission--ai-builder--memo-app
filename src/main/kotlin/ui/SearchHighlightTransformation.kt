package ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// 검색 결과 전체 하이라이트:
// - 다른 매칭 → 노란 배경
// - 현재 매칭 → BasicTextField 기본 selection(파란색)이 처리하므로 여기서는 제외
class SearchHighlightTransformation(
    private val query: String,
    private val currentMatchStart: Int,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        if (query.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

        val builder = AnnotatedString.Builder(text)
        var idx = 0
        while (true) {
            idx = text.text.indexOf(query, idx, ignoreCase = true)
            if (idx < 0) break
            val end = idx + query.length
            // 현재 선택된 매칭은 selection 파란 하이라이트가 표시하므로 노란색에서 제외
            if (idx != currentMatchStart) {
                builder.addStyle(
                    SpanStyle(background = Color(0xFFFFEB3B).copy(alpha = 0.7f)),
                    idx, end
                )
            }
            idx += query.length
        }
        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }
}
