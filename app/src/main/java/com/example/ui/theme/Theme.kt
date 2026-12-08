package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AcademyLightColorScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = CrispWhite,
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = MidnightNavy,
    secondary = ConcertGold,
    onSecondary = MidnightNavy,
    secondaryContainer = ParchmentSurface,
    onSecondaryContainer = ObsidianInk,
    tertiary = RoyalBlue,
    onTertiary = CrispWhite,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldPass,
    background = WarmIvory,
    onBackground = ObsidianInk,
    surface = CrispWhite,
    onSurface = ObsidianInk,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = SlateMuted,
    outline = HairlineBorder,
    error = CrimsonAlert,
    onError = CrispWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

private val AcademyDarkColorScheme = darkColorScheme(
    primary = BrightGold,
    onPrimary = MidnightNavy,
    primaryContainer = DeepSapphire,
    onPrimaryContainer = BrightGold,
    secondary = ConcertGold,
    onSecondary = MidnightNavy,
    secondaryContainer = DarkHallSurfaceVariant,
    onSecondaryContainer = DarkHallText,
    tertiary = EmeraldPass,
    onTertiary = CrispWhite,
    background = DarkHallBg,
    onBackground = DarkHallText,
    surface = DarkHallSurface,
    onSurface = DarkHallText,
    surfaceVariant = DarkHallSurfaceVariant,
    onSurfaceVariant = DarkHallTextMuted,
    outline = DarkHallBorder,
    error = CrimsonAlert,
    onError = CrispWhite
)

val AcademyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MusicAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isSinhala: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AcademyDarkColorScheme else AcademyLightColorScheme
    val typography = buildAcademyTypography(isSinhala = isSinhala)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = AcademyShapes,
        content = content
    )
}
