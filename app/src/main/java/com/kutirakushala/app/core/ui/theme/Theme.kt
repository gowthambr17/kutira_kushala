package com.kutirakushala.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Clay,
    onPrimary = SoftWhite,
    secondary = Forest,
    tertiary = River,
    background = Mist,
    surface = SoftWhite,
    onSurface = Ink,
    onBackground = Ink,
    surfaceVariant = Sand,
    onSurfaceVariant = Charcoal,
)

private val DarkColors = darkColorScheme(
    primary = Turmeric,
    secondary = MutedGreen,
    tertiary = River,
    background = Ink,
    surface = Charcoal,
    onSurface = SoftWhite,
    onBackground = SoftWhite,
)

@Composable
fun KutiraKushalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
