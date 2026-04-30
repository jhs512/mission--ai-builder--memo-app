package com.back.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppColors {
    val Accent = Color(0xFF007AFF)
    val Danger = Color(0xFFFF3B30)

    val LightBg = Color(0xFFF5F5F7)
    val LightSidebar = Color(0xFFECECED)
    val LightSurface = Color(0xFFFFFFFF)
    val LightBorder = Color(0xFFD8D8DC)
    val LightText = Color(0xFF1D1D1F)
    val LightSubtext = Color(0xFF6E6E73)
    val LightSelected = Color(0xFFDEDEE3)

    val DarkBg = Color(0xFF1C1C1E)
    val DarkSidebar = Color(0xFF161618)
    val DarkSurface = Color(0xFF2C2C2E)
    val DarkBorder = Color(0xFF3A3A3C)
    val DarkText = Color(0xFFF2F2F7)
    val DarkSubtext = Color(0xFF8E8E93)
    val DarkSelected = Color(0xFF3A3A3C)

    val MemoBackgrounds = listOf(
        0xFFFFFFFF.toLong() to "흰색",
        0xFFFFFBE6.toLong() to "노란색",
        0xFFE8F5E9.toLong() to "초록색",
        0xFFE3F2FD.toLong() to "파란색",
        0xFFFCE4EC.toLong() to "분홍색",
        0xFFEDE7F6.toLong() to "보라색",
        0xFFFFF3E0.toLong() to "주황색",
        0xFFE0F7FA.toLong() to "청록색",
        0xFFF3F3F3.toLong() to "회색",
        0xFF263238.toLong() to "다크",
    )
}

private val LightColors = lightColorScheme(
    primary = AppColors.Accent,
    onPrimary = Color.White,
    background = AppColors.LightBg,
    surface = AppColors.LightSurface,
    surfaceVariant = AppColors.LightSidebar,
    onBackground = AppColors.LightText,
    onSurface = AppColors.LightText,
    onSurfaceVariant = AppColors.LightSubtext,
    outline = AppColors.LightBorder,
    secondaryContainer = AppColors.LightSelected,
    onSecondaryContainer = AppColors.LightText,
    error = AppColors.Danger,
)

private val DarkColors = darkColorScheme(
    primary = AppColors.Accent,
    onPrimary = Color.White,
    background = AppColors.DarkBg,
    surface = AppColors.DarkSurface,
    surfaceVariant = AppColors.DarkSidebar,
    onBackground = AppColors.DarkText,
    onSurface = AppColors.DarkText,
    onSurfaceVariant = AppColors.DarkSubtext,
    outline = AppColors.DarkBorder,
    secondaryContainer = AppColors.DarkSelected,
    onSecondaryContainer = AppColors.DarkText,
    error = AppColors.Danger,
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 16.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 13.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 11.sp),
)

@Composable
fun AppTheme(isDark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
