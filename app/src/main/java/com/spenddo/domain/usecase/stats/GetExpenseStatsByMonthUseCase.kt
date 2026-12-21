package com.spenddo.domain.usecase.stats

import com.spenddo.domain.model.CategoryName
import com.spenddo.domain.model.CategoryTotal
import com.spenddo.domain.model.ExpenseStats
import com.spenddo.domain.usecase.expense.GetExpensesForMonthUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject

/**
 * Observes per-category spending for a month, sorted from the highest total to the lowest. Categories that
 * differ only by case or spacing (e.g. older "food" and "Food" entries) are counted as one.
 */
class GetExpenseStatsByMonthUseCase @Inject constructor(
    private val getExpensesForMonth: GetExpensesForMonthUseCase
) {
    operator fun invoke(yearMonth: YearMonth): Flow<ExpenseStats> =
        getExpensesForMonth(yearMonth).map { expenses ->
            val categoryTotals = expenses
                .groupBy { CategoryName.key(it.category) }
                .map { (_, categoryExpenses) ->
                    CategoryTotal(
                        category = CategoryName.clean(categoryExpenses.first().category),
                        total = categoryExpenses.sumOf { it.amount }
                    )
                }
                .sortedByDescending { it.total }
            ExpenseStats(categoryTotals = categoryTotals, total = categoryTotals.sumOf { it.total })
        }
}
