package com.example.spenddo.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.DateFormatters
import java.time.LocalDate

private const val DAYS_BEFORE_TODAY = 30L
private const val DAYS_AFTER_TODAY = 29L
/** Days left of today that stay visible when the row first scrolls to today. */
private const val DAYS_VISIBLE_BEFORE_TODAY = 2
private val DateChipWidth = 52.dp

/**
 * Horizontally scrolling day picker covering a window around today. It starts scrolled so today is near
 * the left edge; today is tinted and the [selectedDate] is filled with the primary color.
 */
@Composable
fun DateSelectorComponent(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val dates = remember(today) {
        (-DAYS_BEFORE_TODAY..DAYS_AFTER_TODAY).map { today.plusDays(it) }
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (DAYS_BEFORE_TODAY.toInt() - DAYS_VISIBLE_BEFORE_TODAY).coerceAtLeast(0)
    )

    LazyRow(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        items(dates, key = { it.toEpochDay() }) { date ->
            DateChip(
                date = date,
                isSelected = date == selectedDate,
                isToday = date == today,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

@Composable
private fun DateChip(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val (backgroundColor: Color, textColor: Color) = when {
        isSelected -> colors.primary to colors.onPrimary
        isToday -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.surfaceVariant to colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .width(DateChipWidth)
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .selectable(selected = isSelected, onClick = onClick, role = Role.Tab)
            .padding(vertical = Spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.tiny)
    ) {
        Text(
            text = DateFormatters.formatShortDayOfWeek(date),
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}

@Preview
@Composable
private fun DateSelectorComponentPreview() {
    SpendDoTheme {
        DateSelectorComponent(selectedDate = LocalDate.now().plusDays(1), onDateSelected = {})
    }
}
