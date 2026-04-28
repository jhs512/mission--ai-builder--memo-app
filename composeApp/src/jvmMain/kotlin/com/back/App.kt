package com.back

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun App(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    val tabVisualTransformation = remember {
        VisualTransformation { text ->
            val tabSize = 4
            val originalText = text.text
            val transformedText = StringBuilder()

            // 시각적 위치(Transformed)와 실제 위치(Original)를 매핑하는 로직 개선
            val mapping = object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int {
                    var transformedOffset = 0
                    for (i in 0 until offset.coerceAtMost(originalText.length)) {
                        transformedOffset += if (originalText[i] == '\t') tabSize else 1
                    }
                    return transformedOffset
                }

                override fun transformedToOriginal(offset: Int): Int {
                    var currentTransformedOffset = 0
                    for (i in originalText.indices) {
                        val step = if (originalText[i] == '\t') tabSize else 1
                        if (currentTransformedOffset + step > offset) return i
                        currentTransformedOffset += step
                    }
                    return originalText.length
                }
            }

            for (char in originalText) {
                if (char == '\t') repeat(tabSize) { transformedText.append(" ") }
                else transformedText.append(char)
            }

            TransformedText(AnnotatedString(transformedText.toString()), mapping)
        }
    }

    MaterialTheme {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Tab && event.type == KeyEventType.KeyDown) {
                        val selection = value.selection
                        val newText = value.text.replaceRange(selection.min, selection.max, "\t")
                        onValueChange(
                            value.copy(
                                text = newText,
                                selection = TextRange(selection.min + 1)
                            )
                        )
                        true
                    } else false
                },
            visualTransformation = tabVisualTransformation,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
