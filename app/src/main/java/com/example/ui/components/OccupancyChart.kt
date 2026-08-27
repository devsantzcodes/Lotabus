package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OccupancyHistoryPoint
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed

@Composable
fun OccupancyHistoryChart(
    points: List<OccupancyHistoryPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aguardando dados para gerar o gráfico...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val chartPoints = points.takeLast(10)
    val maxPercentage = 100f
    val lineColor = PrimaryBlue
    val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Column(
        modifier = modifier
            .testTag("occupancy_history_chart")
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Evolução da Lotação (%)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Current latest point
            val latest = chartPoints.lastOrNull()
            if (latest != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(latest.status.color)
                    )
                    Text(
                        text = "${latest.lotacao}%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = latest.status.color
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main Canvas Chart
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .testTag("canvas_chart")
        ) {
            val width = size.width
            val height = size.height
            val paddingBottom = 20.dp.toPx()
            val usableHeight = height - paddingBottom
            val usableWidth = width - 10.dp.toPx()

            // Horizontal Threshold Guidelines
            val y100 = usableHeight - (100f / maxPercentage * usableHeight)
            val y80 = usableHeight - (80f / maxPercentage * usableHeight)
            val y50 = usableHeight - (50f / maxPercentage * usableHeight)

            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

            // 100% Guideline (Red)
            drawLine(
                color = StatusRed.copy(alpha = 0.35f),
                start = Offset(0f, y100),
                end = Offset(usableWidth, y100),
                strokeWidth = 1.5f,
                pathEffect = dashEffect
            )

            // 80% Guideline (Amber)
            drawLine(
                color = StatusAmber.copy(alpha = 0.35f),
                start = Offset(0f, y80),
                end = Offset(usableWidth, y80),
                strokeWidth = 1.5f,
                pathEffect = dashEffect
            )

            // 50% Guideline (Green)
            drawLine(
                color = StatusGreen.copy(alpha = 0.35f),
                start = Offset(0f, y50),
                end = Offset(usableWidth, y50),
                strokeWidth = 1.5f,
                pathEffect = dashEffect
            )

            if (chartPoints.size >= 2) {
                val stepX = usableWidth / (chartPoints.size - 1)
                val coordinates = chartPoints.mapIndexed { index, point ->
                    val x = index * stepX
                    val y = (usableHeight - (point.lotacao.toFloat().coerceIn(0f, 100f) / maxPercentage * usableHeight))
                    Offset(x, y)
                }

                // Create smooth cubic path
                val strokePath = Path().apply {
                    moveTo(coordinates.first().x, coordinates.first().y)
                    for (i in 0 until coordinates.size - 1) {
                        val p0 = coordinates[i]
                        val p1 = coordinates[i + 1]
                        val controlPoint1 = Offset(p0.x + (p1.x - p0.x) / 2f, p0.y)
                        val controlPoint2 = Offset(p0.x + (p1.x - p0.x) / 2f, p1.y)
                        cubicTo(
                            controlPoint1.x, controlPoint1.y,
                            controlPoint2.x, controlPoint2.y,
                            p1.x, p1.y
                        )
                    }
                }

                // Fill area gradient underneath curve
                val fillPath = Path().apply {
                    addPath(strokePath)
                    lineTo(coordinates.last().x, usableHeight)
                    lineTo(coordinates.first().x, usableHeight)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.35f),
                            lineColor.copy(alpha = 0.02f)
                        ),
                        startY = 0f,
                        endY = usableHeight
                    )
                )

                // Draw line stroke
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                // Draw point markers
                coordinates.forEachIndexed { index, offset ->
                    val point = chartPoints[index]
                    // Outer white ring
                    drawCircle(
                        color = Color.White,
                        radius = 5.dp.toPx(),
                        center = offset
                    )
                    // Inner colored dot
                    drawCircle(
                        color = point.status.color,
                        radius = 3.5.dp.toPx(),
                        center = offset
                    )
                }
            }
        }

        // X-Axis Time Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            chartPoints.forEach { point ->
                Text(
                    text = point.timeLabel,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Legend below chart
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = StatusGreen, label = "Livre (≤50%)")
            LegendItem(color = StatusAmber, label = "Moderado (≤80%)")
            LegendItem(color = StatusRed, label = "Lotado (>80%)")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
