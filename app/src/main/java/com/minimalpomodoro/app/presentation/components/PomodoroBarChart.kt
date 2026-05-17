package com.minimalpomodoro.app.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.minimalpomodoro.app.domain.model.DailyStats

@Composable
fun PomodoroBarChart(
    data: List<DailyStats>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val max = (data.maxOfOrNull { it.pomodoroCount } ?: 1).coerceAtLeast(1)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        if (data.isEmpty()) return@Canvas
        val barWidth = size.width / (data.size * 2f)
        data.forEachIndexed { index, item ->
            val barHeight = (item.pomodoroCount.toFloat() / max) * size.height * 0.9f
            val left = index * barWidth * 2 + barWidth * 0.5f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
    }
}
