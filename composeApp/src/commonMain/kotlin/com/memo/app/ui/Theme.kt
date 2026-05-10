package com.memo.app.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Green10  = Color(0xFF002117)
private val Green20  = Color(0xFF003829)
private val Green30  = Color(0xFF1F5E43)
private val Green40  = Color(0xFF3D7A5E)
private val Green80  = Color(0xFF8EDBB8)
private val Green90  = Color(0xFFB8EDD8)
private val Green95  = Color(0xFFDCF6EC)

private val GreenGrey30 = Color(0xFF374D3F)
private val GreenGrey50 = Color(0xFF4E6B5B)
private val GreenGrey60 = Color(0xFF6A8A77)
private val GreenGrey80 = Color(0xFFB5CCBC)
private val GreenGrey90 = Color(0xFFD1E8D8)

private val Surface10Dark  = Color(0xFF1A2420)
private val Surface20Dark  = Color(0xFF222E2A)
private val Outline40Dark  = Color(0xFF404943)
private val Outline60Dark  = Color(0xFF8A9390)
private val OnSurface80Dark = Color(0xFFE1E4E1)
private val OnSurface60Dark = Color(0xFFC0C9C2)

val AppLightColorScheme = lightColorScheme(
    primary              = Green40,
    onPrimary            = Color.White,
    primaryContainer     = Green90,
    onPrimaryContainer   = Green10,
    secondary            = GreenGrey50,
    onSecondary          = Color.White,
    secondaryContainer   = GreenGrey90,
    onSecondaryContainer = Green10,
    tertiary             = Color(0xFF52693A),
    onTertiary           = Color.White,
    tertiaryContainer    = Color(0xFFD4EDAF),
    onTertiaryContainer  = Color(0xFF102000),
    background           = Color(0xFFF4F7F5),
    onBackground         = Color(0xFF191C1A),
    surface              = Color(0xFFF4F7F5),
    onSurface            = Color(0xFF191C1A),
    surfaceVariant       = Color(0xFFDCE5DE),
    onSurfaceVariant     = Color(0xFF404943),
    outline              = Color(0xFF707973),
    outlineVariant       = Color(0xFFC0C9C2),
    inverseSurface       = Color(0xFF2E312F),
    inverseOnSurface     = Color(0xFFF0F1EE),
    inversePrimary       = Green80,
    error                = Color(0xFFB3261E),
    onError              = Color.White,
    errorContainer       = Color(0xFFF9DEDC),
    onErrorContainer     = Color(0xFF410E0B),
    scrim                = Color(0xFF000000),
)

val AppDarkColorScheme = darkColorScheme(
    primary              = Green80,
    onPrimary            = Green20,
    primaryContainer     = Green30,
    onPrimaryContainer   = Green90,
    secondary            = GreenGrey80,
    onSecondary          = GreenGrey30,
    secondaryContainer   = GreenGrey30,
    onSecondaryContainer = GreenGrey90,
    tertiary             = Color(0xFFB8D18A),
    onTertiary           = Color(0xFF243600),
    tertiaryContainer    = Color(0xFF3A4F22),
    onTertiaryContainer  = Color(0xFFD4EDAF),
    background           = Surface10Dark,
    onBackground         = OnSurface80Dark,
    surface              = Surface10Dark,
    onSurface            = OnSurface80Dark,
    surfaceVariant       = Outline40Dark,
    onSurfaceVariant     = OnSurface60Dark,
    outline              = Outline60Dark,
    outlineVariant       = Outline40Dark,
    inverseSurface       = Color(0xFFE1E4E1),
    inverseOnSurface     = Color(0xFF2E312F),
    inversePrimary       = Green40,
    error                = Color(0xFFF2B8B5),
    onError              = Color(0xFF601410),
    errorContainer       = Color(0xFF8C1D18),
    onErrorContainer     = Color(0xFFF9DEDC),
    scrim                = Color(0xFF000000),
)
