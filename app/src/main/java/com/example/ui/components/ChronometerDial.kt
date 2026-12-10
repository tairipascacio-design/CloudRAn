package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.TimerStatus
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChronometerDial(
    formattedTime: String,
    progress: Float,
    status: TimerStatus,
    presetLabel: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "dial_progress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surface

    val activeAccent = when (status) {
        TimerStatus.COMPLETED -> tertiaryColor
        else -> primaryColor
    }

    val statusText = when (status) {
        TimerStatus.READY -> stringResource(R.string.status_ready)
        TimerStatus.RUNNING -> stringResource(R.string.status_running)
        TimerStatus.PAUSED -> stringResource(R.string.status_paused)
        TimerStatus.COMPLETED -> stringResource(R.string.status_completed)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 310.dp)
            .aspectRatio(1f)
            .semantics { contentDescription = "$presetLabel, $formattedTime, $statusText" }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasMin = minOf(size.width, size.height)
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokeWidth = canvasMin * 0.048f
            val dialRadius = (canvasMin / 2f) - strokeWidth * 1.6f

            // Subtle ambient radial glow behind dial when active
            if (status == TimerStatus.RUNNING || status == TimerStatus.COMPLETED) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = 0.16f * pulseAlpha),
                            activeAccent.copy(alpha = 0.0f)
                        ),
                        center = center,
                        radius = canvasMin * 0.52f
                    ),
                    radius = canvasMin * 0.52f,
                    center = center
                )
            }

            // Inner recessed chronometer plate
            drawCircle(
                color = surfaceColor,
                radius = dialRadius - strokeWidth * 0.9f,
                center = center
            )

            // 60 subtle precision tick marks around the perimeter
            val outerTickRadius = dialRadius + strokeWidth * 0.95f
            for (i in 0 until 60) {
                val angleDeg = (i * 6f) - 90f
                val angleRad = angleDeg * (PI / 180.0)
                val isMajor = i % 5 == 0
                val innerR = outerTickRadius - if (isMajor) strokeWidth * 0.55f else strokeWidth * 0.28f
                val start = Offset(
                    x = center.x + (cos(angleRad) * innerR).toFloat(),
                    y = center.y + (sin(angleRad) * innerR).toFloat()
                )
                val end = Offset(
                    x = center.x + (cos(angleRad) * outerTickRadius).toFloat(),
                    y = center.y + (sin(angleRad) * outerTickRadius).toFloat()
                )
                drawLine(
                    color = if (isMajor) secondaryColor.copy(alpha = 0.55f) else tickColor.copy(alpha = 0.45f),
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 2.5f else 1.25f,
                    cap = StrokeCap.Round
                )
            }

            val arcTopLeft = Offset(center.x - dialRadius, center.y - dialRadius)
            val arcSize = Size(dialRadius * 2f, dialRadius * 2f)

            // Base track ring
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active progress sweep
            val sweepAngle = 360f * animatedProgress
            if (sweepAngle > 0.5f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = 0.7f),
                            activeAccent,
                            secondaryColor
                        ),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Illuminated tip marker on active ring
                val tipRad = (-90f + sweepAngle) * (PI / 180.0)
                val tipCenter = Offset(
                    x = center.x + (cos(tipRad) * dialRadius).toFloat(),
                    y = center.y + (sin(tipRad) * dialRadius).toFloat()
                )
                drawCircle(
                    color = activeAccent.copy(alpha = 0.35f),
                    radius = strokeWidth * 0.9f,
                    center = tipCenter
                )
                drawCircle(
                    color = secondaryColor,
                    radius = strokeWidth * 0.38f,
                    center = tipCenter
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (status == TimerStatus.RUNNING) {
                                activeAccent.copy(alpha = pulseAlpha)
                            } else {
                                activeAccent
                            }
                        )
                )
                Text(
                    text = statusText.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = formattedTime,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = presetLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
