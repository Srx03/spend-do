package com.example.spenddo.presentation.stats

import com.example.spenddo.domain.model.ExpenseStats
import com.example.spenddo.domain.model.TodoStats
import java.time.YearMonth

data class StatsUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    /** Months the user can pick from, oldest first. */
    val availableMonths: List<YearMonth> = emptyList(),
    val content: StatsContentState = StatsContentState.Loading
)

sealed interface StatsContentState {
    data object Loading : StatsContentState
    data class Content(val expenseStats: ExpenseStats, val todoStats: TodoStats) : StatsContentState
}

sealed interface StatsEvent {
    data class MonthSelected(val month: YearMonth) : StatsEvent
}
