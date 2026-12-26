package com.example.presently.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presently.data.model.AttendanceMath
import com.example.presently.ui.theme.AuroraAmber
import com.example.presently.ui.theme.AuroraTealAccent
import com.example.presently.ui.theme.AuroraTealGlow
import com.example.presently.ui.theme.AuroraVioletGlow
import com.example.presently.ui.theme.TextMuted
import com.example.presently.ui.theme.TextPrimary

@Composable
fun AttendanceRing(
    percentage: Float?,
    targetPercent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 138.dp,
    strokeWidth: Dp = 12.dp
) {
    val targetSweep = if (percentage == null) 0f else (percentage.coerceIn(0f, 100f) / 100f) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "attendance_ring_sweep"
    )

    val isLow = percentage != null && percentage < targetPercent
    val ringColors = when {
        percentage == null -> listOf(AuroraVioletGlow.copy(alpha = 0.55f), AuroraTealGlow.copy(alpha = 0.55f))
        isLow -> listOf(AuroraAmber, Color(0xFFFF9852))
        else -> listOf(AuroraTealAccent, AuroraTealGlow, AuroraVioletGlow.copy(alpha = 0.9f))
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Soft ambient glow behind ring
            if (percentage != null) {
                drawArc(
                    color = (if (isLow) AuroraAmber else AuroraTealAccent).copy(alpha = 0.14f),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 10.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Track ring
            drawArc(
                color = Color.White.copy(alpha = 0.10f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Foreground progress arc
            if (animatedSweep > 0.5f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = ringColors + ringColors.first()
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        val fontScale = LocalDensity.current.fontScale
        val percentFontSize = (28f / fontScale.coerceIn(1f, 1.45f)).sp
        val subFontSize = (10.5f / fontScale.coerceIn(1f, 1.35f)).sp

        Column(
            modifier = Modifier.padding(horizontal = strokeWidth + 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = AttendanceMath.formatPercent(percentage),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = percentFontSize,
                    lineHeight = percentFontSize * 1.12f,
                    fontWeight = FontWeight.Bold
                ),
                color = when {
                    percentage == null -> TextPrimary
                    isLow -> AuroraAmber
                    else -> TextPrimary
                },
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (percentage == null) "no data" else "target $targetPercent%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = subFontSize,
                    lineHeight = subFontSize * 1.2f
                ),
                color = TextMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
