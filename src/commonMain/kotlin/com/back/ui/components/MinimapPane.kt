package com.back.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.back.ui.theme.LocalMemoPalette
import com.back.ui.theme.RichSpan

private const val APPROX_CHARS_PER_LINE = 80

@Composable
fun MinimapPane(
    text: String,
    colorSpans: List<RichSpan> = emptyList(),
    highlightSpans: List<RichSpan> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val palette = LocalMemoPalette.current
    val scrollState = rememberScrollState()
    val defaultColor = palette.minimapBar.copy(alpha = 0.35f)

    val lineSegments = remember(text, colorSpans, highlightSpans, defaultColor) {
        buildLineSegments(text, colorSpans, highlightSpans, defaultColor)
    }

    Box(
        modifier = modifier
            .width(92.dp)
            .fillMaxHeight()
            .background(palette.minimap),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 10.dp, vertical = 14.dp),
        ) {
            lineSegments.forEach { segments ->
                if (segments == null) {
                    Spacer(Modifier.height(3.dp))
                } else {
                    val totalChars = segments.sumOf { it.second }
                    val ratio = (totalChars.toFloat() / APPROX_CHARS_PER_LINE).coerceIn(0.08f, 1f)
                    Row(Modifier.fillMaxWidth(ratio).height(2.dp)) {
                        segments.forEach { (color, count) ->
                            Box(
                                Modifier
                                    .weight(count.toFloat())
                                    .fillMaxHeight()
                                    .background(color),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

// null = blank line, list = (color, charCount) segments
private fun buildLineSegments(
    text: String,
    colorSpans: List<RichSpan>,
    highlightSpans: List<RichSpan>,
    defaultColor: Color,
): List<List<Pair<Color, Int>>?> {
    val lines = text.split('\n').ifEmpty { listOf("") }
    val result = mutableListOf<List<Pair<Color, Int>>?>()
    var pos = 0

    for (line in lines) {
        val lineStart = pos
        val lineEnd = pos + line.length
        result.add(
            if (line.isBlank()) null
            else segmentsForLine(lineStart, lineEnd, colorSpans, highlightSpans, defaultColor)
        )
        pos = lineEnd + 1
    }

    return result
}

private fun segmentsForLine(
    lineStart: Int,
    lineEnd: Int,
    colorSpans: List<RichSpan>,
    highlightSpans: List<RichSpan>,
    defaultColor: Color,
): List<Pair<Color, Int>> {
    val len = lineEnd - lineStart
    val hasColor = colorSpans.any { it.end > lineStart && it.start < lineEnd }
    val hasHighlight = highlightSpans.any { it.end > lineStart && it.start < lineEnd }

    if (!hasColor && !hasHighlight) return listOf(defaultColor to len)

    val colors = Array(len) { defaultColor }

    for (span in colorSpans) {
        val s = (span.start - lineStart).coerceAtLeast(0)
        val e = (span.end - lineStart).coerceAtMost(len)
        if (s < e) for (i in s until e) colors[i] = span.color
    }

    // Highlights override text color — make fully opaque for minimap visibility
    for (span in highlightSpans) {
        val s = (span.start - lineStart).coerceAtLeast(0)
        val e = (span.end - lineStart).coerceAtMost(len)
        if (s < e) for (i in s until e) colors[i] = span.color.copy(alpha = 1f)
    }

    // Compress consecutive same-color chars into segments
    val segments = mutableListOf<Pair<Color, Int>>()
    var curColor = colors[0]
    var count = 1
    for (i in 1 until len) {
        if (colors[i] == curColor) {
            count++
        } else {
            segments.add(curColor to count)
            curColor = colors[i]
            count = 1
        }
    }
    segments.add(curColor to count)
    return segments
}
