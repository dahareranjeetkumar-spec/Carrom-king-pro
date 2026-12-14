package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalDarkColorScheme = darkColorScheme(
    primary = RoyalGold,
    onPrimary = ObsidianBlack,
    primaryContainer = BurnishedGoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = ChampagneGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedOnyx,
    onSecondaryContainer = IvoryText,
    tertiary = CrimsonQueen,
    onTertiary = IvoryText,
    tertiaryContainer = CrimsonQueenDark,
    onTertiaryContainer = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = VelvetCharcoal,
    onSurface = IvoryText,
    surfaceVariant = RoyalSlate,
    onSurfaceVariant = MutedGoldText,
    outline = CardBorderGold,
    outlineVariant = SubtleOutline,
    error = CrimsonQueen,
    onError = IvoryText
)

val RoyalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoyalCarromTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoyalDarkColorScheme,
        typography = RoyalTypography,
        shapes = RoyalShapes,
        content = content
    )
}
