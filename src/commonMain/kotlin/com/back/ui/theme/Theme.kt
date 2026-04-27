package com.back.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class MemoPalette(
    val editor: Color,
    val statusBar: Color,
    val sidebar: Color,
    val noteList: Color,
    val minimap: Color,
    val onSurface: Color,
    val mutedText: Color,
    val border: Color,
    val accent: Color,
    val minimapBar: Color,
)

private val LightPalette = MemoPalette(
    editor = Color(0xFFFBFAF6),      // subtle warm off-white (refined ivory)
    statusBar = Color(0xFFEFEEEA),   // soft warm gray
    sidebar = Color(0xFFF3F2EE),
    noteList = Color(0xFFF8F7F3),
    minimap = Color(0xFFF5F4F0),
    onSurface = Color(0xFF1D1D1F),
    mutedText = Color(0xFF86868B),
    border = Color(0xFFE4E3DF),
    accent = Color(0xFF0A84FF),
    minimapBar = Color(0xFF1D1D1F),
)

private val DarkPalette = MemoPalette(
    editor = Color(0xFF1C1C1E),      // refined dark gray
    statusBar = Color(0xFF0F0F11),   // deeper dark
    sidebar = Color(0xFF161618),
    noteList = Color(0xFF1A1A1C),
    minimap = Color(0xFF18181A),
    onSurface = Color(0xFFF5F5F7),
    mutedText = Color(0xFF8E8E93),
    border = Color(0xFF2A2A2C),
    accent = Color(0xFF0A84FF),
    minimapBar = Color(0xFFF5F5F7),
)

val LocalMemoPalette = staticCompositionLocalOf { LightPalette }

@Composable
fun MemoTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            background = palette.editor,
            surface = palette.statusBar,
            onBackground = palette.onSurface,
            onSurface = palette.onSurface,
            primary = palette.accent,
        )
    } else {
        lightColorScheme(
            background = palette.editor,
            surface = palette.statusBar,
            onBackground = palette.onSurface,
            onSurface = palette.onSurface,
            primary = palette.accent,
        )
    }

    CompositionLocalProvider(LocalMemoPalette provides palette) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
