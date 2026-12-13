package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
    primary = ChamGold,
    onPrimary = ChamGoldDark,
    primaryContainer = ChamGoldContainer,
    onPrimaryContainer = ChamGold,
    secondary = StageCyan,
    onSecondary = StageCyanDark,
    secondaryContainer = StageCyanContainer,
    onSecondaryContainer = StageCyan,
    tertiary = CoralPulse,
    onTertiary = ObsidianVoid,
    tertiaryContainer = CoralPulseContainer,
    onTertiaryContainer = CoralPulse,
    background = ObsidianVoid,
    onBackground = CrispLight,
    surface = StudioSlate,
    onSurface = CrispLight,
    surfaceVariant = ElevatedConsole,
    onSurfaceVariant = MutedSlate,
    outline = ConsoleBorder,
    outlineVariant = SubtleSlate
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LeonKaraokeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = Typography,
        shapes = StudioShapes,
        content = content
    )
}
