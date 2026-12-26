package com.example.presently.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.presently.ui.theme.AuroraBackground
import com.example.presently.ui.theme.GlassBorderBottom
import com.example.presently.ui.theme.GlassBorderTop
import com.example.presently.ui.theme.GlassFill
import com.example.presently.ui.theme.GlassFillFallback
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Frosted glass card using Haze blur when supported (Android 12+) with a
 * crisp translucent fallback on older Android versions.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    tintColor: Color = GlassFill,
    fallbackColor: Color = GlassFillFallback,
    blurRadius: Dp = 22.dp,
    borderHighlight: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val hazeState = LocalHazeState.current
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val borderBrush = remember(borderHighlight) {
        if (borderHighlight != null) {
            Brush.linearGradient(
                colors = listOf(
                    borderHighlight.copy(alpha = 0.55f),
                    GlassBorderTop.copy(alpha = 0.22f),
                    borderHighlight.copy(alpha = 0.16f)
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    GlassBorderTop,
                    Color(0x1EFFFFFF),
                    GlassBorderBottom
                )
            )
        }
    }

    val hazeStyle = remember(tintColor, fallbackColor, blurRadius) {
        HazeStyle(
            backgroundColor = AuroraBackground,
            tint = HazeTint(tintColor),
            blurRadius = blurRadius,
            noiseFactor = 0.04f,
            fallbackTint = HazeTint(fallbackColor)
        )
    }

    val surfaceModifier = modifier
        .clip(shape)
        .then(
            if (hazeState != null && supportsBlur) {
                Modifier.hazeEffect(state = hazeState, style = hazeStyle)
            } else {
                Modifier.background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            fallbackColor.copy(alpha = 0.86f),
                            fallbackColor.copy(alpha = 0.72f)
                        )
                    )
                )
            }
        )
        .border(BorderStroke(0.9.dp, borderBrush), shape)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
        .padding(contentPadding)

    Box(modifier = surfaceModifier, content = content)
}
