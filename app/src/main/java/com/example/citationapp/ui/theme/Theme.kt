package com.example.citationapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = Color.White,

    primaryContainer = QuoteBackground,
    onPrimaryContainer = TextPrimary,

    background = AppBackground,
    onBackground = TextPrimary,

    surface = QuoteBackground,
    onSurface = TextPrimary,

    secondary = TextSecondary,
    onSecondary = Color.White,

    onSurfaceVariant = TextSecondary,

    error = Color(0xFFB3261E)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryPurple,
    onPrimary = DarkAppBackground,

    primaryContainer = DarkQuoteBackground,
    onPrimaryContainer = DarkTextPrimary,

    background = DarkAppBackground,
    onBackground = DarkTextPrimary,

    surface = DarkQuoteBackground,
    onSurface = DarkTextPrimary,

    secondary = DarkTextSecondary,
    onSecondary = DarkAppBackground,

    onSurfaceVariant = DarkTextSecondary,

    error = Color(0xFFFFB4AB)
)

@Composable
fun CitationAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) {
            DarkColorScheme
        } else {
            LightColorScheme
        },
        content = content
    )
}
