package com.spenddo.data.repository

import com.spenddo.data.local.dao.ExpenseDao
import com.spenddo.data.mapper.toDomain
import com.spenddo.data.mapper.toEntity
import com.spenddo.domain.model.Expense
import com.spenddo.domain.repository.ExpenseRepository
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
