package com.example.presently.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AuroraColorScheme = darkColorScheme(
    primary = AuroraTealAccent,
    onPrimary = AuroraBackgroundDeep,
    primaryContainer = Color(0xFF134B46),
    onPrimaryContainer = AuroraTealAccent,
    secondary = AuroraLavender,
    onSecondary = AuroraBackgroundDeep,
    secondaryContainer = Color(0xFF2E2161),
    onSecondaryContainer = TextPrimary,
    tertiary = AuroraAmber,
    onTertiary = AuroraBackgroundDeep,
    background = AuroraBackground,
    onBackground = TextPrimary,
    surface = AuroraSurface,
    onSurface = TextPrimary,
    surfaceVariant = AuroraSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderSubtle,
    outlineVariant = Color(0x14FFFFFF),
    error = AuroraRose,
    onError = AuroraBackgroundDeep,
    errorContainer = Color(0xFF4A1927),
    onErrorContainer = AuroraRose
)

@Composable
fun PresentlyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AuroraColorScheme,
        typography = AuroraTypography,
        content = content
    )
}
