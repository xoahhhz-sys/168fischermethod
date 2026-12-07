package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TechnicalDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = CrispWhite,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlueLight,
    secondary = ElectricBlueLight,
    onSecondary = ChessBlack,
    secondaryContainer = ChessSurfaceElevated,
    onSecondaryContainer = CrispWhite,
    tertiary = EmeraldSuccess,
    onTertiary = ChessBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldSuccess,
    background = ChessBlack,
    onBackground = CrispWhite,
    surface = ChessSurface,
    onSurface = CrispWhite,
    surfaceVariant = ChessSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ChessBlack,
    surfaceContainerLow = ChessSurface,
    surfaceContainer = ChessSurfaceElevated,
    surfaceContainerHigh = ChessSurfaceHighest,
    outline = ChessBorder,
    outlineVariant = ChessSurfaceHighest,
    error = CrimsonError,
    onError = CrispWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

private val TechnicalShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun Ajedrez168Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TechnicalDarkColorScheme,
        typography = AppTypography,
        shapes = TechnicalShapes,
        content = content
    )
}
