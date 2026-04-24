package com.back.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class ThemeState(initialDark: Boolean = false) {
    var isDark by mutableStateOf(initialDark)
        private set

    fun toggle() {
        isDark = !isDark
    }
}

@Composable
fun rememberThemeState(initialDark: Boolean = false): ThemeState =
    remember { ThemeState(initialDark) }
