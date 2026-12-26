package com.example.presently.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.presently.ui.theme.AuroraBackground
import com.example.presently.ui.theme.AuroraTealAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Lightweight pre-Android 12 cold-launch splash animation:
 * Dark #0D0B21 background, teal progress ring draws first, then white check mark draws in,
 * then smoothly fades away (< 1s total).
 */
@Composable
fun LaunchSplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ringProgress = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val ringJob = launch {
            ringProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
            )
        }
        delay(340L)
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
        )
        ringJob.join()
        delay(60L)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(AuroraBackground),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(116.dp)) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Faded track ring
            drawArc(
                color = AuroraTealAccent.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Teal progress arc drawing clockwise with gap
            val sweep = 300f * ringProgress.value
            if (sweep > 0.5f) {
                drawArc(
                    color = AuroraTealAccent,
                    startAngle = -35f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Crisp white check mark drawn via PathMeasure
            val checkVal = checkProgress.value
            if (checkVal > 0.01f) {
                val fullCheck = Path().apply {
                    moveTo(size.width * 0.31f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.65f)
                    lineTo(size.width * 0.70f, size.height * 0.36f)
                }
                val partialCheck = Path()
                val measure = PathMeasure()
                measure.setPath(fullCheck, false)
                measure.getSegment(0f, measure.length * checkVal, partialCheck, true)
                drawPath(
                    path = partialCheck,
                    color = Color.White,
                    style = Stroke(
                        width = 11.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}
