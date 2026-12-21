package com.example.spenddo.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spenddo.domain.usecase.stats.GetExpenseStatsByMonthUseCase
import com.example.spenddo.domain.usecase.stats.GetTodoStatsByMonthUseCase
import com.example.spenddo.presentation.common.FlowDefaults
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getExpenseStats: GetExpenseStatsByMonthUseCase,
    private val getTodoStats: GetTodoStatsByMonthUseCase
) : ViewModel() {

    private val availableMonths: List<YearMonth> = YearMonth.now().let { current ->
        (MONTHS_TO_SHOW - 1 downTo 0).map { current.minusMonths(it.toLong()) }
    }

    private val selectedMonth = MutableStateFlow(YearMonth.now())

    // Loading is only the initial value: on month switches the previous month stays visible until the
    // new numbers arrive, instead of collapsing the cards into a spinner and back.
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<StatsUiState> = selectedMonth.flatMapLatest { month ->
        combine(getExpenseStats(month), getTodoStats(month)) { expenseStats, todoStats ->
            StatsUiState(
                selectedMonth = month,
                availableMonths = availableMonths,
                content = StatsContentState.Content(expenseStats = expenseStats, todoStats = todoStats)
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(FlowDefaults.STOP_TIMEOUT_MS),
        initialValue = StatsUiState(availableMonths = availableMonths)
    )

    fun onEvent(event: StatsEvent) {
        when (event) {
            is StatsEvent.MonthSelected -> selectedMonth.update { event.month }
        }
    }

    private companion object {
        const val MONTHS_TO_SHOW = 12
    }
}
