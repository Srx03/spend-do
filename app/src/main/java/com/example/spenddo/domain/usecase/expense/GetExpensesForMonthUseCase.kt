package com.example.spenddo.domain.usecase.expense

import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

class GetExpensesForMonthUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    operator fun invoke(yearMonth: YearMonth): Flow<List<Expense>> {
        val start = yearMonth.atDay(1)
        val end = yearMonth.atEndOfMonth()
        return repository.getExpensesForDateRange(start, end)
    }
}
