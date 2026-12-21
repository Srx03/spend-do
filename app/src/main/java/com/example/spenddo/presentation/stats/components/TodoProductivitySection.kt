package com.example.spenddo.presentation.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.spenddo.R
import com.example.spenddo.domain.model.TodoStats
import com.example.spenddo.ui.theme.Elevation
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.ui.theme.StatusDone

private val DonutSize = 120.dp
private val DonutStrokeWidth = 20.dp
private val LegendDotSize = 12.dp
private const val FULL_CIRCLE_DEGREES = 360f
private const val DONUT_START_ANGLE = -90f
/** Gap drawn between donut segments. */
private const val SEGMENT_GAP_DEGREES = 2f
private const val EMPTY_RING_ALPHA = 0.3f

/** One colored slice of the productivity donut. */
private data class DonutSegment(val count: Int, val color: Color)

/**
 * "Task Productivity" card: a donut of done / missed / pending todos with the total in the middle and a
 * legend. The donut is announced to screen readers as a single summary sentence.
 */
@Composable
fun TodoProductivitySection(
    stats: TodoStats,
    modifier: Modifier = Modifier
) {
    val missedColor = MaterialTheme.colorScheme.error
    val pendingColor = MaterialTheme.colorScheme.secondary
    val segments = listOf(
        DonutSegment(stats.completed, StatusDone),
        DonutSegment(stats.missed, missedColor),
        DonutSegment(stats.pending, pendingColor)
    )
    val chartDescription = pluralStringResource(
        R.plurals.productivity_chart_description,
        stats.total,
        stats.total, stats.completed, stats.missed, stats.pending
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
        ) {
            Text(
                text = stringResource(R.string.task_productivity),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.clearAndSetSemantics { contentDescription = chartDescription },
                    contentAlignment = Alignment.Center
                ) {
                    ProductivityDonut(
                        segments = segments,
                        total = stats.total,
                        emptyRingColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = EMPTY_RING_ALPHA)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stats.total.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.todo_total_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    LegendItem(color = StatusDone, label = stringResource(R.string.status_done), count = stats.completed)
                    LegendItem(color = missedColor, label = stringResource(R.string.status_missed), count = stats.missed)
                    LegendItem(color = pendingColor, label = stringResource(R.string.status_pending), count = stats.pending)
                }
            }
        }
    }
}

@Composable
private fun ProductivityDonut(
    segments: List<DonutSegment>,
    total: Int,
    emptyRingColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(DonutSize)) {
        val stroke = Stroke(width = DonutStrokeWidth.toPx(), cap = StrokeCap.Round)
        if (total == 0) {
            drawCircle(color = emptyRingColor, style = stroke)
            return@Canvas
        }
        var startAngle = DONUT_START_ANGLE
        segments.filter { it.count > 0 }.forEachIndexed { index, segment ->
            val sweep = FULL_CIRCLE_DEGREES * segment.count / total
            val gap = if (index == 0) 0f else SEGMENT_GAP_DEGREES
            drawArc(
                color = segment.color,
                startAngle = startAngle + gap,
                sweepAngle = sweep,
                useCenter = false,
                style = stroke
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Box(
            modifier = Modifier
                .size(LegendDotSize)
                .background(color, CircleShape)
        )
        Text(text = stringResource(R.string.legend_count, label, count), style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview
@Composable
private fun TodoProductivitySectionPreview() {
    SpendDoTheme { TodoProductivitySection(stats = TodoStats(total = 10, completed = 6, missed = 2)) }
}

@Preview
@Composable
private fun TodoProductivitySectionEmptyPreview() {
    SpendDoTheme { TodoProductivitySection(stats = TodoStats(total = 0, completed = 0, missed = 0)) }
}
