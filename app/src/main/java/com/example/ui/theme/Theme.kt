package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MihrabDarkColorScheme = darkColorScheme(
    primary = GoldImperial,
    onPrimary = EmeraldAbyss,
    primaryContainer = GoldDeep,
    onPrimaryContainer = GoldLuminous,
    secondary = EmeraldBright,
    onSecondary = EmeraldAbyss,
    secondaryContainer = EmeraldCanopy,
    onSecondaryContainer = IvoryLight,
    tertiary = GoldSoft,
    onTertiary = EmeraldAbyss,
    tertiaryContainer = EmeraldChamber,
    onTertiaryContainer = GoldLuminous,
    background = EmeraldAbyss,
    onBackground = IvoryLight,
    surface = EmeraldNight,
    onSurface = IvoryLight,
    surfaceVariant = EmeraldChamber,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLowest = EmeraldAbyss,
    surfaceContainerLow = EmeraldNight,
    surfaceContainer = EmeraldChamber,
    surfaceContainerHigh = EmeraldCanopy,
    surfaceContainerHighest = EmeraldGlow,
    outline = GoldBorderSubtle,
    outlineVariant = EmeraldGlow,
    error = CrimsonSoft,
    onError = EmeraldAbyss,
    errorContainer = EmeraldChamber,
    onErrorContainer = CrimsonSoft
)

private val MihrabShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MihrabAlNoorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MihrabDarkColorScheme,
        typography = MihrabTypography,
        shapes = MihrabShapes,
        content = content
    )
}
