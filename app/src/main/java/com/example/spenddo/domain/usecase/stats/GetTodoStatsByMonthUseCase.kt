package com.example.spenddo.domain.usecase.stats

import com.example.spenddo.domain.model.TodoStats
import com.example.spenddo.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/** Observes todo productivity (total, completed, missed) for [YearMonth]. */
class GetTodoStatsByMonthUseCase @Inject constructor(
    private val repository: TodoRepository
) {
    operator fun invoke(yearMonth: YearMonth): Flow<TodoStats> {
        val today = LocalDate.now()
        return repository.getTodosForDateRange(yearMonth.atDay(1), yearMonth.atEndOfMonth()).map { todos ->
            TodoStats(
                total = todos.size,
                completed = todos.count { it.isCompleted },
                missed = todos.count { !it.isCompleted && it.date.isBefore(today) }
            )
        }
    }
}
