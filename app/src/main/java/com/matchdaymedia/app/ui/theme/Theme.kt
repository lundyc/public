package com.matchdaymedia.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = BluePrimary,
    onPrimary = OnDark,
    primaryContainer = BluePrimaryContainer,
    onPrimaryContainer = OnDark,
    secondary = BlueSecondary,
    onSecondary = GreyBackground,
    tertiary = BlueTertiary,
    onTertiary = GreyBackground,
    background = GreyBackground,
    onBackground = OnDark,
    surface = GreySurface,
    onSurface = OnDark,
    surfaceVariant = GreySurfaceVariant,
    onSurfaceVariant = OnDarkMuted,
    outline = GreyOutline,
    error = StatusDanger,
)

@Composable
fun MatchdayMediaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content,
    )
}
