package com.example.cipherappproject.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val starlitScheme = lightColorScheme(
    primary = Navy,
    onPrimary = White,
    primaryContainer = Blush,
    onPrimaryContainer = DeepPlum,
    inversePrimary = Periwinkle,
    secondary = Plum,
    onSecondary = White,
    secondaryContainer = Periwinkle,
    onSecondaryContainer = DeepNavy,
    tertiary = Peach,
    onTertiary = DeepBrown,
    tertiaryContainer = Peach,
    onTertiaryContainer = DeepBrown,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Periwinkle,
    onSurfaceVariant = Slate,
    surfaceTint = Navy,
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    error = Brick,
    onError = White,
    errorContainer = PaleBrick,
    onErrorContainer = DeepBrick,
    outline = Grey,
    outlineVariant = Mist,
    scrim = Ink,
    surfaceBright = Paper,
    surfaceDim = Mist,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = White,
    surfaceContainerLow = White,
    surfaceContainerLowest = White,
    primaryFixed = Blush,
    primaryFixedDim = Blush,
    onPrimaryFixed = DeepPlum,
    onPrimaryFixedVariant = DeepPlum,
    secondaryFixed = Periwinkle,
    secondaryFixedDim = Periwinkle,
    onSecondaryFixed = DeepNavy,
    onSecondaryFixedVariant = DeepNavy,
    tertiaryFixed = Peach,
    tertiaryFixedDim = Peach,
    onTertiaryFixed = DeepBrown,
    onTertiaryFixedVariant = DeepBrown,
)

/**
 * The app's Material theme.
 *
 * @param content the UI shown inside the theme
 */
@Composable
fun CipherAppProjectTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = starlitScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
