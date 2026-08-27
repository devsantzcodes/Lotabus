package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OccupancyStatus

@Composable
fun OccupancyProgressBar(
    percentage: Double,
    status: OccupancyStatus,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percentage.toFloat() / 100f).coerceIn(0f, 1.25f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 300f),
        label = "progress_bar_anim"
    )

    val animatedColor by animateColorAsState(
        targetValue = status.color,
        animationSpec = tween(400),
        label = "progress_color_anim"
    )

    Column(
        modifier = modifier
            .testTag("occupancy_progress_bar")
            .fillMaxWidth()
    ) {
        // Bar container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            // Fill
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (animatedProgress / 1.0f).coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(9.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                animatedColor.copy(alpha = 0.85f),
                                animatedColor
                            )
                        )
                    )
            )

            // Threshold indicators (50% and 80%)
            Canvas(modifier = Modifier.matchParentSize()) {
                val width50 = size.width * 0.50f
                val width80 = size.width * 0.80f

                // 50% line
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(width50, 0f),
                    end = Offset(width50, size.height),
                    strokeWidth = 2f
                )

                // 80% line
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(width80, 0f),
                    end = Offset(width80, size.height),
                    strokeWidth = 2f
                )
            }
        }

        // Ticks legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 2.dp, end = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0%", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            Text("50% (Livre)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            Text("80% (Mod.)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            Text("100%", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun CircularOccupancyGauge(
    percentage: Double,
    status: OccupancyStatus,
    formattedRatio: String,
    formattedPercentage: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (percentage.toFloat() / 100f).coerceIn(0f, 1.2f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 250f),
        label = "circular_progress_anim"
    )

    val animatedColor by animateColorAsState(
        targetValue = status.color,
        animationSpec = tween(400),
        label = "circular_color_anim"
    )

    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .testTag("circular_occupancy_gauge")
            .size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val strokeWidth = 18.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
            val arcSize = Size(diameter, diameter)

            // Background Track Arc (260 degrees arc centered at bottom)
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress Arc
            val sweepAngle = (animatedProgress * 260f).coerceIn(0f, 260f)
            if (sweepAngle > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            animatedColor.copy(alpha = 0.75f),
                            animatedColor
                        ),
                        center = center
                    ),
                    startAngle = 140f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Center Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "LOTAÇÃO ATUAL",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.2.sp
            )

            Text(
                text = formattedRatio,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("passenger_ratio_text")
            )

            Text(
                text = "pessoas",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = formattedPercentage,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = animatedColor,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .testTag("percentage_text")
            )
        }
    }
}
