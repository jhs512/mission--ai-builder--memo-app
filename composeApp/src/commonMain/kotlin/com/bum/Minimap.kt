package com.bum

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch

private const val MIN_VIRTUAL_LINES = 100

@Composable
fun Minimap(
    text: String,
    scrollState: ScrollState,
    viewportHeightPx: Float,
    modifier: Modifier = Modifier,
) {
    val coroutineScope = rememberCoroutineScope()
    val lines = remember(text) { text.lines() }
    val currentViewportHeight by rememberUpdatedState(viewportHeightPx)

    val bgColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    val viewportFill = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
    val viewportBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)

    Canvas(
        modifier = modifier
            .background(bgColor)
            .pointerInput(scrollState) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()

                    fun scrollToY(y: Float) {
                        val canvasH = size.height.toFloat()
                        val editorLineH = if (scrollState.maxValue > 0 && lines.size > 1)
                            (scrollState.maxValue + currentViewportHeight) / lines.size.toFloat()
                        else
                            currentViewportHeight / lines.size.toFloat().coerceAtLeast(1f)
                        val visibleFraction = (currentViewportHeight / editorLineH.coerceAtLeast(1f) / lines.size).coerceIn(0f, 1f)
                        val vpH = (visibleFraction * canvasH).coerceAtLeast(4f)

                        val activeRange = (canvasH - vpH).coerceAtLeast(1f)
                        val scrollFraction = (y / activeRange).coerceIn(0f, 1f)
                        val target = (scrollFraction * scrollState.maxValue).toInt()
                        coroutineScope.launch { scrollState.scrollTo(target) }
                    }

                    scrollToY(down.position.y)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        change.consume()
                        scrollToY(change.position.y)
                    }
                }
            },
    ) {
        if (lines.isEmpty()) return@Canvas

        val virtualLines = lines.size.coerceAtLeast(MIN_VIRTUAL_LINES)
        val lineScale = size.height / virtualLines.toFloat()
        val charWidth = size.width / 80f

        // 줄 렌더링
        lines.forEachIndexed { index, line ->
            if (line.isBlank()) return@forEachIndexed
            val y = index * lineScale
            val trimmedStart = line.trimStart()
            val indent = (line.length - trimmedStart.length).toFloat()
            val contentLen = trimmedStart.trimEnd().length.toFloat()
            val x = (indent * charWidth).coerceIn(0f, size.width)
            val w = (contentLen * charWidth).coerceIn(0f, size.width - x)
            if (w > 0f) {
                drawRect(lineColor, Offset(x, y), Size(w, lineScale.coerceAtLeast(0.5f)))
            }
        }

        // 뷰포트 인디케이터 (줄 수 기반 비율 계산)
        if (viewportHeightPx > 0f && lines.size > 0) {
            val editorLineH = if (scrollState.maxValue > 0 && lines.size > 1)
                (scrollState.maxValue + viewportHeightPx) / lines.size.toFloat()
            else
                viewportHeightPx / lines.size.toFloat()

            val visibleLines = viewportHeightPx / editorLineH.coerceAtLeast(1f)
            val visibleFraction = (visibleLines / lines.size).coerceIn(0f, 1f)
            val scrollFraction = if (scrollState.maxValue > 0)
                scrollState.value.toFloat() / scrollState.maxValue else 0f

            val vpH = (visibleFraction * size.height).coerceAtLeast(4f)
            val vpTop = (scrollFraction * (size.height - vpH)).coerceAtLeast(0f)

            drawRect(viewportFill, Offset(0f, vpTop), Size(size.width, vpH))
            drawLine(viewportBorder, Offset(0f, vpTop), Offset(size.width, vpTop), 1f)
            val vpBottom = (vpTop + vpH).coerceAtMost(size.height)
            drawLine(viewportBorder, Offset(0f, vpBottom), Offset(size.width, vpBottom), 1f)
        }
    }
}
