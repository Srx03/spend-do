package com.example.spenddo.presentation.stats.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.DateFormatters
import java.time.YearMonth

/** Horizontally scrolling month chips; starts scrolled to the newest (last) month. */
@Composable
fun MonthSelectorComponent(
    months: List<YearMonth>,
    selectedMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = months.lastIndex.coerceAtLeast(0))
    // Selection is green across the app (same as the selected day); gold is reserved for "current".
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )

    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        items(months, key = { it.toString() }) { month ->
            FilterChip(
                selected = month == selectedMonth,
                onClick = { onMonthSelected(month) },
                label = { Text(DateFormatters.formatMonthYear(month)) },
                colors = chipColors
            )
        }
    }
}

@Preview
@Composable
private fun MonthSelectorComponentPreview() {
    val now = YearMonth.now()
    SpendDoTheme {
        MonthSelectorComponent(
            months = listOf(now.minusMonths(2), now.minusMonths(1), now),
            selectedMonth = now,
            onMonthSelected = {}
        )
    }
}
