package com.example.presently.ui.theme

import androidx.compose.ui.graphics.Color

// Core Aurora palette
val AuroraBackground = Color(0xFF0D0B21)
val AuroraBackgroundDeep = Color(0xFF080616)
val AuroraSurface = Color(0xFF161332)
val AuroraSurfaceElevated = Color(0xFF1F1B42)

// Ambient glow hues
val AuroraVioletGlow = Color(0xFF7C4DFF)
val AuroraTealGlow = Color(0xFF00BFA5)
val AuroraIndigoGlow = Color(0xFF4527A0)

// Semantic accents
val AuroraTealAccent = Color(0xFF5EF2D6)
val AuroraTealSoft = Color(0xFF2DD4BF)
val AuroraAmber = Color(0xFFFFC86B)
val AuroraRose = Color(0xFFFF6B8A)
val AuroraLavender = Color(0xFFB39DFF)

// Glass surfaces & borders
val GlassFill = Color(0x16FFFFFF)
val GlassFillStrong = Color(0x22FFFFFF)
val GlassFillFallback = Color(0xBA181534)
val GlassBorderTop = Color(0x42FFFFFF)
val GlassBorderBottom = Color(0x12FFFFFF)
val GlassBorderSubtle = Color(0x1EFFFFFF)

// Typography colors
val TextPrimary = Color(0xFFF5F4FF)
val TextSecondary = Color(0xFFB0ACD0)
val TextMuted = Color(0xFF7D78A3)

// Subject color palette (stored as ARGB Long in Room)
val SubjectPalette: List<Long> = listOf(
    0xFF5EF2D6L, // Aurora Teal
    0xFF9F7AFFL, // Soft Violet
    0xFFFFC86BL, // Warm Amber
    0xFF64B5F6L, // Sky Cyan
    0xFFFF6B8AL, // Soft Rose
    0xFF81C784L, // Mint Leaf
    0xFFFFAB91L, // Coral Glow
    0xFFCE93D8L  // Orchid
)

fun subjectColor(hex: Long): Color = Color(hex.toULong() or 0xFF000000UL).let {
    Color((hex or 0xFF000000L).toInt())
}
