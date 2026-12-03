package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AiraDarkColorScheme = darkColorScheme(
    primary = AiraSoftPink,
    onPrimary = AiraOnSoftPink,
    primaryContainer = AiraPinkContainer,
    onPrimaryContainer = AiraPinkLight,
    secondary = AiraDeepPurple,
    onSecondary = AiraOnDeepPurple,
    secondaryContainer = AiraPurpleContainer,
    onSecondaryContainer = AiraLavender,
    tertiary = AiraLavender,
    onTertiary = AiraOnDeepPurple,
    tertiaryContainer = AiraCardHigh,
    onTertiaryContainer = AiraTextPrimary,
    background = AiraVoid,
    onBackground = AiraTextPrimary,
    surface = AiraSurface,
    onSurface = AiraTextPrimary,
    surfaceVariant = AiraCard,
    onSurfaceVariant = AiraTextSecondary,
    surfaceContainerLowest = AiraVoid,
    surfaceContainerLow = AiraSurfaceLow,
    surfaceContainer = AiraCard,
    surfaceContainerHigh = AiraCardHigh,
    surfaceContainerHighest = AiraBorder,
    outline = AiraBorder,
    outlineVariant = ColorTokens.SubtleBorder,
    error = AiraErrorRose,
    onError = AiraOnSoftPink
)

private object ColorTokens {
    val SubtleBorder = androidx.compose.ui.graphics.Color(0xFF261E40)
}

val AiraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AiraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AiraDarkColorScheme,
        typography = AiraTypography,
        shapes = AiraShapes,
        content = content
    )
}
