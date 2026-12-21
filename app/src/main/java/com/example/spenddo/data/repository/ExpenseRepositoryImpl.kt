package com.example.spenddo.data.repository

import com.example.spenddo.data.local.dao.ExpenseDao
import com.example.spenddo.data.mapper.toDomain
import com.example.spenddo.data.mapper.toEntity
import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao
) : ExpenseRepository {

    override fun getExpensesForDate(date: LocalDate): Flow<List<Expense>> =
        dao.getExpensesForDay(date.toEpochDay()).map { list -> list.map { it.toDomain() } }

    override fun getExpensesForDateRange(from: LocalDate, to: LocalDate): Flow<List<Expense>> =
        dao.getExpensesForRange(from.toEpochDay(), to.toEpochDay()).map { list -> list.map { it.toDomain() } }

    override suspend fun addExpense(expense: Expense) = dao.insert(expense.toEntity())

    override suspend fun deleteExpense(expense: Expense) = dao.delete(expense.toEntity())
}
