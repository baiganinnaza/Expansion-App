package com.example.expansionapp.ui.components.dynamic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DynamicChart(
    data: List<*>,
    properties: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val chartType = properties["type"] as? String ?: "bar"
    val showLabels = properties["showLabels"] as? Boolean ?: true
    val showGrid = properties["showGrid"] as? Boolean ?: true
    val chartColor = properties["color"] as? String ?: "#FF6B35"
    val height = properties["height"] as? Int ?: 200

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Convert data to ChartData format safely
            val chartData = data.mapNotNull { item ->
                when (item) {
                    is ChartData -> item
                    is Map<*, *> -> {
                        val label = item["label"] as? String ?: "Unknown"
                        val value = (item["value"] as? Number)?.toFloat() ?: 0f
                        ChartData(label, value)
                    }
                    else -> null
                }
            }
            
            when (chartType) {
                "bar" -> BarChart(chartData, chartColor, showLabels, showGrid)
                "line" -> LineChart(chartData, chartColor, showLabels, showGrid)
                "pie" -> PieChart(chartData, showLabels)
                else -> BarChart(chartData, chartColor, showLabels, showGrid)
            }
        }
    }
}

@Composable
private fun BarChart(
    data: List<ChartData>,
    colorHex: String,
    showLabels: Boolean,
    showGrid: Boolean
) {
    if (data.isEmpty()) return

    val maxValue = data.maxOfOrNull { it.value } ?: 1f
    val color = remember(colorHex) {
        try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (e: Exception) {
            Color(0xFFFF6B35)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val barWidth = size.width / (data.size * 1.5f)
            val spacing = barWidth * 0.5f

            // Draw grid lines
            if (showGrid) {
                drawGridLines(maxValue)
            }

            // Draw bars
            data.forEachIndexed { index, item ->
                val barHeight = (item.value / maxValue) * size.height * 0.8f
                val x = index * (barWidth + spacing) + spacing
                val y = size.height - barHeight

                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight)
                )
            }
        }

        // Labels
        if (showLabels) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                data.forEach { item ->
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LineChart(
    data: List<ChartData>,
    colorHex: String,
    showLabels: Boolean,
    showGrid: Boolean
) {
    if (data.isEmpty()) return

    val maxValue = data.maxOfOrNull { it.value } ?: 1f
    val color = remember(colorHex) {
        try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (e: Exception) {
            Color(0xFFFF6B35)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val spacing = size.width / (data.size - 1).coerceAtLeast(1)

            // Draw grid lines
            if (showGrid) {
                drawGridLines(maxValue)
            }

            // Draw line
            val path = Path()
            data.forEachIndexed { index, item ->
                val x = index * spacing
                val y = size.height - (item.value / maxValue * size.height * 0.8f)

                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }

                // Draw point
                drawCircle(
                    color = color,
                    radius = 4.dp.toPx(),
                    center = Offset(x, y)
                )
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Labels
        if (showLabels) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                data.forEach { item ->
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PieChart(
    data: List<ChartData>,
    showLabels: Boolean
) {
    if (data.isEmpty()) return

    val total = data.sumOf { it.value.toDouble() }.toFloat()
    val colors = listOf(
        Color(0xFFFF6B35),
        Color(0xFF2196F3),
        Color(0xFF4CAF50),
        Color(0xFFFFC107),
        Color(0xFF9C27B0),
        Color(0xFFE91E63)
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(1f)
        ) {
            var startAngle = -90f

            data.forEachIndexed { index, item ->
                val sweepAngle = (item.value / total) * 360f

                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true
                )

                startAngle += sweepAngle
            }
        }

        // Center labels
        if (showLabels) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                data.take(3).forEachIndexed { index, item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(colors[index % colors.size])
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.label,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGridLines(maxValue: Float) {
    val gridLines = 4
    val gridSpacing = size.height / gridLines

    for (i in 0..gridLines) {
        val y = i * gridSpacing
        drawLine(
            color = Color.Gray.copy(alpha = 0.2f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
    }
}

data class ChartData(
    val label: String,
    val value: Float
)