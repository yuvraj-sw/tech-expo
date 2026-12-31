package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BlackBoxDarkColorScheme = darkColorScheme(
    primary = SignalAmber,
    onPrimary = Color(0xFF1E1200),
    primaryContainer = SignalAmberContainer,
    onPrimaryContainer = SignalAmberBright,
    secondary = TelemetryTeal,
    onSecondary = TelemetryTealDeep,
    secondaryContainer = TelemetryTealContainer,
    onSecondaryContainer = TelemetryTealBright,
    tertiary = TitaniumMist,
    onTertiary = ObsidianVoid,
    tertiaryContainer = TitaniumContainer,
    onTertiaryContainer = IvoryText,
    error = AlertCrimson,
    onError = Color(0xFF2B0005),
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = AlertCrimsonText,
    background = ObsidianVoid,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = SlateTextMuted,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardHigh,
    surfaceContainerHighest = ObsidianCardHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSoft,
)

private val BlackBoxLightColorScheme = lightColorScheme(
    primary = SignalAmberLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE7C2),
    onPrimaryContainer = Color(0xFF3A2100),
    secondary = TelemetryTealLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFF7F1),
    onSecondaryContainer = Color(0xFF063631),
    tertiary = TitaniumMist,
    onTertiary = StudioLightInk,
    tertiaryContainer = StudioLightCardHigh,
    onTertiaryContainer = StudioLightInk,
    error = Color(0xFFC81E32),
    onError = Color.White,
    errorContainer = Color(0xFFFFE1E4),
    onErrorContainer = Color(0xFF4D000A),
    background = StudioLightBg,
    onBackground = StudioLightInk,
    surface = StudioLightSurface,
    onSurface = StudioLightInk,
    surfaceVariant = StudioLightCardHigh,
    onSurfaceVariant = StudioLightMuted,
    surfaceContainerLowest = StudioLightSurface,
    surfaceContainerLow = StudioLightBg,
    surfaceContainer = StudioLightSurface,
    surfaceContainerHigh = StudioLightCardHigh,
    surfaceContainerHighest = StudioLightOutline,
    outline = StudioLightOutline,
    outlineVariant = Color(0xFFE4E9F2),
)

@Composable
fun BlackBoxTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) BlackBoxDarkColorScheme else BlackBoxLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BlackBoxTypography,
        shapes = BlackBoxShapes,
        content = content,
    )
}
