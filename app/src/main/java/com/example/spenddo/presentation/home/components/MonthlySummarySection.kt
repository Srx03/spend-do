package com.example.spenddo.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.spenddo.R
import com.example.spenddo.domain.model.MonthlyTotal
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.CurrencyFormatter
import com.example.spenddo.util.DateFormatters
import java.time.YearMonth

private val MonthLabelWidth = 80.dp
private val BarHeight = 8.dp
private val BarCornerRadius = 4.dp
/** Prevents division by zero when every month total is zero. */
private const val MIN_BAR_SCALE = 0.01

/** Row of the monthly spending overview, pre-formatted so bars render without per-frame work. */
private data class MonthlyBar(
    val month: YearMonth,
    val label: String,
    val amount: String,
    val fraction: Float
)

/**
 * "Monthly Overview" list: one bar per month, scaled against the highest month. The current month is
 * highlighted in gold (secondary); other months use green (primary). Renders nothing when [monthlyTotals] is empty.
 */
@Composable
fun MonthlySummarySection(
    monthlyTotals: List<MonthlyTotal>,
    modifier: Modifier = Modifier
) {
    if (monthlyTotals.isEmpty()) return

    val currentMonth = remember { YearMonth.now() }
    val bars = remember(monthlyTotals) {
        val maxTotal = monthlyTotals.maxOf { it.total }.coerceAtLeast(MIN_BAR_SCALE)
        monthlyTotals.map { monthly ->
            MonthlyBar(
                month = monthly.month,
                label = DateFormatters.formatMonthYear(monthly.month),
                amount = CurrencyFormatter.formatWhole(monthly.total),
                fraction = (monthly.total / maxTotal).toFloat().coerceIn(0f, 1f)
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Text(
            text = stringResource(R.string.monthly_overview),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = Spacing.extraSmall)
        )
        bars.forEach { bar -> MonthlyBarRow(bar = bar, isCurrentMonth = bar.month == currentMonth) }
    }
}

@Composable
private fun MonthlyBarRow(
    bar: MonthlyBar,
    isCurrentMonth: Boolean,
    modifier: Modifier = Modifier
) {
    val accentColor = if (isCurrentMonth) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
    val barShape = RoundedCornerShape(BarCornerRadius)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Text(
            text = bar.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isCurrentMonth) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isCurrentMonth) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(MonthLabelWidth)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(BarHeight)
                .clip(barShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bar.fraction)
                    .height(BarHeight)
                    .clip(barShape)
                    .background(accentColor)
            )
        }
        Text(
            text = bar.amount,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview
@Composable
private fun MonthlySummarySectionPreview() {
    val now = YearMonth.now()
    SpendDoTheme {
        MonthlySummarySection(
            monthlyTotals = listOf(
                MonthlyTotal(now, 420.0),
                MonthlyTotal(now.minusMonths(1), 980.0),
                MonthlyTotal(now.minusMonths(2), 0.0)
            )
        )
    }
}
