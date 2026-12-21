package com.example.spenddo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Always-dark scheme: forest green primary, dark gold accents, graphite surfaces, white text.
// Green fills carry white content; gold is reserved for small highlights. Cards and bars sit one
// surfaceContainer step above the background instead of using solid color blocks.
private val DarkColorScheme = darkColorScheme(
    primary = Green50,
    onPrimary = White95,
    primaryContainer = Green30,
    onPrimaryContainer = Green90,
    inversePrimary = Green40,

    secondary = Gold60,
    onSecondary = Ink,
    secondaryContainer = Gold25,
    onSecondaryContainer = Gold90,

    tertiary = Green70,
    onTertiary = Green20,
    tertiaryContainer = Green30,
    onTertiaryContainer = Green90,

    background = Graphite7,
    onBackground = White95,
    surface = Graphite7,
    onSurface = White95,
    surfaceVariant = Graphite14,
    onSurfaceVariant = Graphite70,
    surfaceDim = Graphite7,
    surfaceBright = Graphite21,
    surfaceContainerLowest = Graphite5,
    surfaceContainerLow = Graphite9,
    surfaceContainer = Graphite11,
    surfaceContainerHigh = Graphite14,
    surfaceContainerHighest = Graphite17,

    outline = Graphite38,
    outlineVariant = Graphite21,

    inverseSurface = Graphite92,
    inverseOnSurface = Graphite11,

    error = Coral60,
    onError = Coral10,
    errorContainer = Coral25,
    onErrorContainer = Coral90,
)

/** App theme. Always dark; system bar icons are set to light in `MainActivity` via `enableEdgeToEdge`. */
@Composable
fun SpendDoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = SpendDoTypography,
        content = content
    )
}
