package com.example.finguardai.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finguardai.data.model.RiskLevel
import com.example.finguardai.ui.theme.DangerRed
import com.example.finguardai.ui.theme.GaugeBg
import com.example.finguardai.ui.theme.GaugeBgLight
import com.example.finguardai.ui.theme.SafeGreen
import com.example.finguardai.ui.theme.WarningAmber
import kotlin.math.cos
import kotlin.math.sin

/**
 * Semi-circular gauge meter showing the risk percentage with animated transitions.
 * Color-coded: Green (Safe) → Yellow (Medium) → Red (High Risk)
 */
@Composable
fun RiskGauge(
    riskPercentage: Int,
    riskLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    strokeWidth: Dp = 18.dp
) {
    // Animate the progress value
    var targetProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(riskPercentage) {
        targetProgress = riskPercentage / 100f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing
        ),
        label = "gauge_progress"
    )

    val riskColor = when {
        riskPercentage <= 30 -> SafeGreen
        riskPercentage <= 70 -> WarningAmber
        else -> DangerRed
    }

    val glowColor = riskColor.copy(alpha = 0.3f)
    val isLight = MaterialTheme.colorScheme.background == com.example.finguardai.ui.theme.LightBackground
    val trackColor = if (isLight) GaugeBgLight else GaugeBg

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val canvasSize = this.size
            val strokePx = strokeWidth.toPx()
            val arcSize = Size(
                canvasSize.width - strokePx,
                canvasSize.height - strokePx
            )
            val topLeft = Offset(strokePx / 2, strokePx / 2)

            // Background track (semi-circle, 180 degrees from left to right)
            drawArc(
                color = trackColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Glow effect behind progress arc
            if (animatedProgress > 0f) {
                drawArc(
                    color = glowColor,
                    startAngle = 180f,
                    sweepAngle = 180f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 8.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Progress arc with gradient
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(SafeGreen, WarningAmber, DangerRed),
                        center = Offset(canvasSize.width / 2, canvasSize.height / 2)
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Needle indicator dot at the end of progress
            if (animatedProgress > 0.01f) {
                val angle = Math.toRadians((180.0 + 180.0 * animatedProgress))
                val radius = (canvasSize.width - strokePx) / 2
                val centerX = canvasSize.width / 2
                val centerY = canvasSize.height / 2
                val dotX = centerX + radius * cos(angle).toFloat()
                val dotY = centerY + radius * sin(angle).toFloat()

                // Outer glow
                drawCircle(
                    color = riskColor.copy(alpha = 0.4f),
                    radius = strokePx * 0.8f,
                    center = Offset(dotX, dotY)
                )
                // Inner dot
                drawCircle(
                    color = Color.White,
                    radius = strokePx * 0.35f,
                    center = Offset(dotX, dotY)
                )
            }
        }

        // Center text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp
                ),
                color = riskColor
            )
            Text(
                text = riskLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
