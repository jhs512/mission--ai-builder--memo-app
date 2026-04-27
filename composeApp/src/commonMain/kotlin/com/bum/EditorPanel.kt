package com.bum

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EditorPanel(state: AppState, scrollState: ScrollState, modifier: Modifier = Modifier) {
    val focusRequester = remember { FocusRequester() }
    val horizontalScrollState = rememberScrollState()
    var isCtrlDown by remember { mutableStateOf(false) }
    val fontFamily = pretendardFontFamily()

    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    var editorWidth by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(state.findScrollTrigger) {
        if (state.findScrollTrigger == 0) return@LaunchedEffect
        val text = state.textState.text.toString()
        val cursorPos = state.textState.selection.start.coerceIn(0, text.length)
        val textStyle = TextStyle(fontSize = state.fontSize.sp, fontFamily = fontFamily)
        val hPadPx = with(density) { 32.dp.toPx() }
        val vPadPx = with(density) { 12.dp.toPx() }
        val textToCursor = AnnotatedString(text.substring(0, cursorPos))
        val layout = if (state.wordWrap) {
            val textWidth = (editorWidth - hPadPx).toInt().coerceAtLeast(1)
            textMeasurer.measure(textToCursor, style = textStyle, softWrap = true,
                constraints = Constraints.fixedWidth(textWidth))
        } else {
            textMeasurer.measure(textToCursor, style = textStyle, softWrap = false)
        }
        val lastLine = (layout.lineCount - 1).coerceAtLeast(0)
        val lineTop = layout.getLineTop(lastLine)
        val lineBottom = layout.getLineBottom(lastLine)
        val targetTop = (vPadPx + lineTop).toInt()
        val targetBottom = (vPadPx + lineBottom).toInt()
        val viewportHeight = state.editorViewportHeight
        val currentScroll = scrollState.value
        if (targetTop < currentScroll || targetBottom > currentScroll + viewportHeight) {
            val lineHeight = lineBottom - lineTop
            val centered = (targetTop - viewportHeight / 2 + lineHeight / 2).toInt().coerceAtLeast(0)
            scrollState.animateScrollTo(centered)
        }
    }

    val textColor = MaterialTheme.colorScheme.onBackground
    val bgColor = MaterialTheme.colorScheme.background

    val noWrapModifier = if (state.wordWrap) Modifier else Modifier.horizontalScroll(horizontalScrollState)

    BasicTextField(
        state = state.textState,
        lineLimits = TextFieldLineLimits.MultiLine(),
        scrollState = scrollState,
        cursorBrush = SolidColor(textColor),
        textStyle = TextStyle(
            fontSize = state.fontSize.sp,
            fontFamily = fontFamily,
            color = textColor,
        ),
        modifier = modifier
            .onSizeChanged {
                state.editorViewportHeight = it.height.toFloat()
                editorWidth = it.width
            }
            .background(bgColor)
            .then(noWrapModifier)
            .onPointerEvent(PointerEventType.Scroll) { event ->
                if (isCtrlDown) {
                    val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    when {
                        delta < 0f -> state.increaseFontSize()
                        delta > 0f -> state.decreaseFontSize()
                    }
                }
            }
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                isCtrlDown = event.isCtrlPressed
                false
            }
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                val ctrl = event.isCtrlPressed
                when {
                    ctrl && event.key == Key.F -> {
                        state.isFindMode = true
                        state.showFindReplace = true
                        true
                    }
                    ctrl && event.key == Key.H -> {
                        state.isFindMode = false
                        state.showFindReplace = true
                        true
                    }
                    ctrl && event.key == Key.Home -> {
                        state.textState.edit { selection = TextRange(0) }
                        true
                    }
                    ctrl && event.key == Key.MoveEnd -> {
                        state.textState.edit { selection = TextRange(state.textState.text.length) }
                        true
                    }
                    event.key == Key.Escape && state.showFindReplace -> {
                        state.showFindReplace = false
                        true
                    }
                    else -> false
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}