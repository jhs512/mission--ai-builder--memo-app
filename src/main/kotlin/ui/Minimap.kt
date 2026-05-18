package ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val minimapBg = Color(0xFFF8F8F8)
private val minimapBorder = Color(0xFFDDDDDD)
private val viewportHighlight = Color(0x338888FF)
private val viewportBorder = Color(0x885599FF)

@Composable
fun Minimap(
    text: String,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .background(minimapBg)
            .drawBehind {
                // 왼쪽 경계선만 그리기
                drawLine(
                    color = minimapBorder,
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
    ) {
        val totalHeightPx = constraints.maxHeight.toFloat()
        val density = LocalDensity.current

        // 문서 전체 텍스트 (매우 작은 폰트)
        BasicText(
            text = text,
            style = TextStyle(
                fontSize = 2.5.sp,
                lineHeight = 3.8.sp,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF444444)
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 2.dp)
        )

        // 현재 뷰포트 위치 표시 박스
        val maxScroll = scrollState.maxValue.toFloat()
        if (maxScroll > 0f) {
            val totalContent = maxScroll + totalHeightPx
            val scrollRatio = scrollState.value.toFloat() / totalContent
            val viewportRatio = totalHeightPx / totalContent

            val indicatorHeightPx = (totalHeightPx * viewportRatio).coerceAtLeast(20f)
            val indicatorOffsetPx = (totalHeightPx * scrollRatio).coerceAtMost(totalHeightPx - indicatorHeightPx)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(
                            minHeight = indicatorHeightPx.roundToInt(),
                            maxHeight = indicatorHeightPx.roundToInt()
                        ))
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(0, indicatorOffsetPx.roundToInt())
                        }
                    }
                    .background(viewportHighlight)
                    .border(width = 1.dp, color = viewportBorder)
            )
        }
    }
}
