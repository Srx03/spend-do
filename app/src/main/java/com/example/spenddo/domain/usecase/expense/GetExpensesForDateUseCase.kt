package com.example.spenddo.domain.usecase.expense

import com.example.spenddo.domain.model.DailyExpenses
import com.example.spenddo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

/** Observes the expenses recorded on [date] together with their daily total. */
class GetExpensesForDateUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(date: LocalDate): Flow<DailyExpenses> =
        repository.getExpensesForDate(date).map { expenses ->
            DailyExpenses(expenses = expenses, total = expenses.sumOf { it.amount })
        }
}
