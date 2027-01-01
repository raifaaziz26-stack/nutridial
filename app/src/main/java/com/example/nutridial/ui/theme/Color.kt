package com.example.nutridial.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal val LightColors = lightColorScheme(
    primary = Color(0xFF00696B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB5F2E4),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF3F6658),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC8F0DC),
    onSecondaryContainer = Color(0xFF04201A),
    tertiary = Color(0xFF3F6A12),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5F3A0),
    onTertiaryContainer = Color(0xFF0F2000),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFEEF7F4),
    onBackground = Color(0xFF161D1D),
    surface = Color(0xFFEEF7F4),
    onSurface = Color(0xFF161D1D),
    surfaceVariant = Color(0xFFDCE8E3),
    onSurfaceVariant = Color(0xFF3F4948),
    outline = Color(0xFF6F7979),
    outlineVariant = Color(0xFFBEC9C8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF6FBF9),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFE2ECE8)
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF6FDCC4),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFB5F2E4),
    secondary = Color(0xFFB0CCCB),
    onSecondary = Color(0xFF1B3534),
    secondaryContainer = Color(0xFF264D40),
    onSecondaryContainer = Color(0xFFC8F0DC),
    tertiary = Color(0xFFB5D97B),
    onTertiary = Color(0xFF1F3700),
    tertiaryContainer = Color(0xFF2F4F07),
    onTertiaryContainer = Color(0xFFD5F3A0),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0B1412),
    onBackground = Color(0xFFDDE4E3),
    surface = Color(0xFF0B1412),
    onSurface = Color(0xFFDDE4E3),
    surfaceVariant = Color(0xFF3F4948),
    onSurfaceVariant = Color(0xFFBEC9C8),
    outline = Color(0xFF889392),
    outlineVariant = Color(0xFF3F4948),
    surfaceContainerLowest = Color(0xFF090F0F),
    surfaceContainerLow = Color(0xFF17211F),
    surfaceContainer = Color(0xFF17211F),
    surfaceContainerHigh = Color(0xFF202B28),
    surfaceContainerHighest = Color(0xFF303636)
)

/** Header gradient. White text has to stay readable on both ends. */
internal data class HeroColors(val top: Color, val bottom: Color)

internal val LightHero = HeroColors(top = Color(0xFF005E60), bottom = Color(0xFF08694B))
internal val DarkHero = HeroColors(top = Color(0xFF003B3C), bottom = Color(0xFF0A563D))
