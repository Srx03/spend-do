package com.example.spenddo.domain.usecase.expense

import com.example.spenddo.domain.model.MonthlyTotal
import com.example.spenddo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject

/**
 * Observes spending totals for the last [monthCount] months (including the current one), newest first.
 * Months without expenses are included with a zero total.
 */
class GetMonthlyTotalsUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(monthCount: Int): Flow<List<MonthlyTotal>> {
        val currentMonth = YearMonth.now()
        val months = List(monthCount) { offset -> currentMonth.minusMonths(offset.toLong()) }
        val start = months.last().atDay(1)
        val end = currentMonth.atEndOfMonth()

        return repository.getExpensesForDateRange(start, end).map { expenses ->
            val totalsByMonth = expenses
                .groupBy { YearMonth.from(it.date) }
                .mapValues { (_, monthExpenses) -> monthExpenses.sumOf { it.amount } }
            months.map { month -> MonthlyTotal(month = month, total = totalsByMonth[month] ?: 0.0) }
        }
    }
}
