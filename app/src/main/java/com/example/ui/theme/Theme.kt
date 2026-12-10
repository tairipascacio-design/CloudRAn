package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = ObsidianBg,
    primaryContainer = AmberGoldDeep,
    onPrimaryContainer = AmberGlow,
    secondary = ChampagneWarm,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianSurfaceHigh,
    onSecondaryContainer = ChampagneWarm,
    tertiary = SageCalm,
    onTertiary = ObsidianBg,
    error = CoralEmber,
    onError = ObsidianBg,
    background = ObsidianBg,
    onBackground = InkLight,
    surface = ObsidianSurface,
    onSurface = InkLight,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = InkMuted,
    outline = ObsidianOutline
)

private val LightColorScheme = lightColorScheme(
    primary = BrassPrimary,
    onPrimary = AlabasterSurface,
    primaryContainer = BrassContainer,
    onPrimaryContainer = BrassOnContainer,
    secondary = InkDark,
    onSecondary = AlabasterSurface,
    secondaryContainer = AlabasterSurfaceHigh,
    onSecondaryContainer = InkDark,
    tertiary = SageCalm,
    onTertiary = InkDark,
    error = CoralEmber,
    onError = AlabasterSurface,
    background = AlabasterBg,
    onBackground = InkDark,
    surface = AlabasterSurface,
    onSurface = InkDark,
    surfaceVariant = AlabasterSurfaceHigh,
    onSurfaceVariant = InkDarkMuted,
    outline = AlabasterOutline
)

private val PulseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun PulseTimerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PulseTypography,
        shapes = PulseShapes,
        content = content
    )
}
