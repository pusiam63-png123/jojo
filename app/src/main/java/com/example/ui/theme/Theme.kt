package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KaraokeDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = BgObsidian,
    primaryContainer = Color(0xFF2B2314),
    onPrimaryContainer = GoldBright,
    secondary = PurpleNeon,
    onSecondary = TextWhite,
    secondaryContainer = Color(0xFF241B3E),
    onSecondaryContainer = PurpleBright,
    tertiary = StatusOnline,
    onTertiary = BgObsidian,
    background = BgObsidian,
    onBackground = TextWhite,
    surface = SurfaceSidebar,
    onSurface = TextWhite,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BgObsidian,
    surfaceContainerLow = SurfaceSidebar,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCardElevated,
    surfaceContainerHighest = Color(0xFF24213B),
    outline = GoldBorder,
    outlineVariant = DividerSubtle,
    error = StatusError,
    onError = TextWhite
)

// Design Lock: Card corner radius 14dp
val KaraokeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun KaraokeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KaraokeDarkColorScheme,
        typography = AppTypography,
        shapes = KaraokeShapes,
        content = content
    )
}
