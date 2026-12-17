package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = BurnishedGold,
    onSecondary = OnBurnishedGold,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = ArterialTerracotta,
    onTertiary = OnArterialTerracotta,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = ParchmentBackground,
    onBackground = InkOnParchment,
    surface = ParchmentSurface,
    onSurface = InkOnParchment,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = ManuscriptOutline,
    outlineVariant = ManuscriptOutline.copy(alpha = 0.55f)
)

private val DarkColors = darkColorScheme(
    primary = LuminousEmerald,
    onPrimary = OnLuminousEmerald,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = OnDarkEmeraldContainer,
    secondary = LuminousGold,
    onSecondary = OnLuminousGold,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = OnDarkGoldContainer,
    tertiary = LuminousCoral,
    onTertiary = OnLuminousCoral,
    tertiaryContainer = DarkTerracottaContainer,
    onTertiaryContainer = OnDarkTerracottaContainer,
    background = ObsidianBackground,
    onBackground = InkOnObsidian,
    surface = ObsidianSurface,
    onSurface = InkOnObsidian,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = InkMutedDark,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline.copy(alpha = 0.6f)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuranSmyslTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
