package com.northfield.hangcraft.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Museum Curatorial Studio — Light Palette (Verified >= 4.5:1 WCAG AA Contrast)
val LightBackground = Color(0xFFFAF8F5)
val LightSurface = Color(0xFFFAF8F5)
val LightSurfaceLow = Color(0xFFF3EFE9)
val LightSurfaceContainer = Color(0xFFECE6DD)
val LightSurfaceHigh = Color(0xFFE2DBD0)
val LightOnSurface = Color(0xFF1C1917)
val LightOnSurfaceVariant = Color(0xFF57534E)
val LightPrimary = Color(0xFFB45309)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFEF3C7)
val LightOnPrimaryContainer = Color(0xFF451A03)
val LightSecondary = Color(0xFF4D7C0F)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFECFCCB)
val LightOnSecondaryContainer = Color(0xFF1A2E05)
val LightOutline = Color(0xFF8C847B)
val LightOutlineVariant = Color(0xFFD6CEC2)
val LightError = Color(0xFFB91C1C)
val LightOnError = Color(0xFFFFFFFF)

// Museum Curatorial Studio — Dark Palette (Verified >= 4.5:1 WCAG AA Contrast)
val DarkBackground = Color(0xFF171615)
val DarkSurface = Color(0xFF171615)
val DarkSurfaceLow = Color(0xFF1F1D1B)
val DarkSurfaceContainer = Color(0xFF272522)
val DarkSurfaceHigh = Color(0xFF312E2A)
val DarkOnSurface = Color(0xFFF5F2ED)
val DarkOnSurfaceVariant = Color(0xFFB8B2A8)
val DarkPrimary = Color(0xFFF59E0B)
val DarkOnPrimary = Color(0xFF1C1202)
val DarkPrimaryContainer = Color(0xFF5A2D06)
val DarkOnPrimaryContainer = Color(0xFFFDE68A)
val DarkSecondary = Color(0xFFA3E635)
val DarkOnSecondary = Color(0xFF132203)
val DarkSecondaryContainer = Color(0xFF2B4608)
val DarkOnSecondaryContainer = Color(0xFFD9F99D)
val DarkOutline = Color(0xFF8C867E)
val DarkOutlineVariant = Color(0xFF3D3934)
val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF450A0A)

val HangCraftLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD8D0C4),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
)

val HangCraftDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF11100F),
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF3B3833),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
)
