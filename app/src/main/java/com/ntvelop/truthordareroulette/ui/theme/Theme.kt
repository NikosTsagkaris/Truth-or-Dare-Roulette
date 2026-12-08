package com.ntvelop.truthordareroulette.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TrueBlackRedColorScheme = darkColorScheme(
    primary = VividRed,
    onPrimary = PureWhite,
    primaryContainer = DeepRed,
    onPrimaryContainer = PureWhite,
    secondary = SoftRed,
    onSecondary = TrueBlack,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = PureWhite,
    tertiary = VividRed,
    onTertiary = PureWhite,
    background = TrueBlack,
    onBackground = PureWhite,
    surface = TrueBlack,
    onSurface = PureWhite,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = MutedGray,
    surfaceContainerLowest = TrueBlack,
    surfaceContainerLow = DeepBlack,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = CharcoalSurface,
    surfaceContainerHighest = CharcoalBorder,
    outline = CharcoalBorder,
    outlineVariant = DeepRed
)

@Composable
fun TruthOrDareRouletteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TrueBlackRedColorScheme,
        typography = Typography,
        content = content
    )
}
