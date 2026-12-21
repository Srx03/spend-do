package com.example.spenddo.presentation.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.spenddo.R
import com.example.spenddo.domain.model.CategoryTotal
import com.example.spenddo.ui.theme.Elevation
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.ui.theme.categoryColorsFor
import com.example.spenddo.util.CurrencyFormatter

private val BarHeight = 10.dp
private val BarCornerRadius = 5.dp
private val LegendDotSize = 10.dp
/** Prevents division by zero when every category total is zero. */
private const val MIN_BAR_SCALE = 0.01

/** One pre-computed row of the category chart. */
private data class CategoryBar(
    val category: String,
    val amount: String,
    val fraction: Float,
    val color: Color
)

/**
 * "Spending by Category" card: a labeled horizontal bar per category, scaled against the largest one.
 * Each category keeps the same color as on the expense list. Shows a hint when there is no data.
 *
 * @param categoryTotals totals sorted from highest to lowest.
 */
@Composable
fun ExpenseCategorySection(
    categoryTotals: List<CategoryTotal>,
    modifier: Modifier = Modifier
) {
    val bars = remember(categoryTotals) {
        val maxTotal = (categoryTotals.maxOfOrNull { it.total } ?: MIN_BAR_SCALE).coerceAtLeast(MIN_BAR_SCALE)
        categoryTotals.map { categoryTotal ->
            CategoryBar(
                category = categoryTotal.category,
                amount = CurrencyFormatter.format(categoryTotal.total),
                fraction = (categoryTotal.total / maxTotal).toFloat().coerceIn(0f, 1f),
                color = categoryColorsFor(categoryTotal.category).content
            )
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            Text(
                text = stringResource(R.string.spending_by_category),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = Spacing.extraSmall)
            )

            if (bars.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_data_for_month),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                bars.forEach { bar -> CategoryBarRow(bar = bar, trackColor = trackColor) }
            }
        }
    }
}

@Composable
private fun CategoryBarRow(
    bar: CategoryBar,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small)
        ) {
            Box(
                modifier = Modifier
                    .size(LegendDotSize)
                    .background(bar.color, CircleShape)
            )
            Text(
                text = bar.category,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = bar.amount,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
        // Decorative: the row above already exposes the category and amount to screen readers.
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(BarHeight)
        ) {
            val cornerRadius = CornerRadius(BarCornerRadius.toPx())
            drawRoundRect(color = trackColor, size = size, cornerRadius = cornerRadius)
            drawRoundRect(
                color = bar.color,
                size = Size(size.width * bar.fraction, size.height),
                cornerRadius = cornerRadius
            )
        }
    }
}

@Preview
@Composable
private fun ExpenseCategorySectionPreview() {
    SpendDoTheme {
        ExpenseCategorySection(
            categoryTotals = listOf(CategoryTotal("Rent", 600.0), CategoryTotal("Food", 240.5), CategoryTotal("Fuel", 80.0))
        )
    }
}

@Preview
@Composable
private fun ExpenseCategorySectionEmptyPreview() {
    SpendDoTheme { ExpenseCategorySection(categoryTotals = emptyList()) }
}
