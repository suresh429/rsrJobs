package com.suresh.rsr.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = White,
    primaryContainer = Blue500,
    onPrimaryContainer = White,
    secondary = Orange500,
    onSecondary = White,
    secondaryContainer = Amber400,
    onSecondaryContainer = White,
    tertiary = SlateText,
    onTertiary = White,
    background = BlueLight,
    onBackground = Navy900,
    surface = White,
    onSurface = Navy900,
    surfaceVariant = BlueLight,
    onSurfaceVariant = SlateText,
    error = Red500,
    onError = White,
    outline = BlueLighter
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue500,
    onPrimary = White,
    primaryContainer = Navy900,
    onPrimaryContainer = White,
    secondary = OrangeDark,
    onSecondary = White,
    secondaryContainer = AmberDark,
    onSecondaryContainer = White,
    tertiary = SlateHint,
    onTertiary = White,
    background = Slate900,
    onBackground = DarkText,
    surface = Slate800,
    onSurface = DarkText,
    surfaceVariant = Slate700,
    onSurfaceVariant = DarkHint,
    error = RedDark,
    onError = White,
    outline = Slate700
)

@Composable
fun RsrJobsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
