package com.example.spenddo.domain.usecase.expense

import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.repository.ExpenseRepository
import javax.inject.Inject

class DeleteExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(expense: Expense) = repository.deleteExpense(expense)
}
