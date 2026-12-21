package com.example.spenddo.domain.repository

import com.example.spenddo.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExpenseRepository {
    fun getExpensesForDate(date: LocalDate): Flow<List<Expense>>
    fun getExpensesForDateRange(from: LocalDate, to: LocalDate): Flow<List<Expense>>
    suspend fun addExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
}
