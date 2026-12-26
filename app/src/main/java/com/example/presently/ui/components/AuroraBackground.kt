package com.example.presently.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.presently.ui.theme.AuroraBackground
import com.example.presently.ui.theme.AuroraBackgroundDeep
import com.example.presently.ui.theme.AuroraIndigoGlow
import com.example.presently.ui.theme.AuroraTealGlow
import com.example.presently.ui.theme.AuroraVioletGlow
import com.example.presently.ui.theme.TextPrimary
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlin.math.max

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

@Composable
fun AuroraBackgroundContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = rememberHazeState()

    CompositionLocalProvider(
        LocalHazeState provides hazeState,
        LocalContentColor provides TextPrimary
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(AuroraBackground)
        ) {
            // Ambient Aurora gradient mesh tagged as hazeSource
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
            ) {
                val w = size.width
                val h = size.height
                val baseRadius = max(w, h)

                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AuroraBackground,
                            Color(0xFF100E28),
                            AuroraBackgroundDeep
                        )
                    )
                )

                // Soft violet aurora glow (top-left)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraVioletGlow.copy(alpha = 0.34f),
                            AuroraIndigoGlow.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.15f, h * 0.10f),
                        radius = baseRadius * 0.62f
                    ),
                    center = Offset(w * 0.15f, h * 0.10f),
                    radius = baseRadius * 0.62f
                )

                // Soft teal aurora glow (upper-right / mid)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraTealGlow.copy(alpha = 0.24f),
                            AuroraTealGlow.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.92f, h * 0.26f),
                        radius = baseRadius * 0.56f
                    ),
                    center = Offset(w * 0.92f, h * 0.26f),
                    radius = baseRadius * 0.56f
                )

                // Subtle bottom violet bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraVioletGlow.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.30f, h * 0.92f),
                        radius = baseRadius * 0.54f
                    ),
                    center = Offset(w * 0.30f, h * 0.92f),
                    radius = baseRadius * 0.54f
                )

                // Subtle bottom-right teal bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraTealGlow.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.82f),
                        radius = baseRadius * 0.42f
                    ),
                    center = Offset(w * 0.85f, h * 0.82f),
                    radius = baseRadius * 0.42f
                )
            }

            content()
        }
    }
}
