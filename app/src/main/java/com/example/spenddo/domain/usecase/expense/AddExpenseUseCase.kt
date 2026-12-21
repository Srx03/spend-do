package com.example.spenddo.domain.usecase.expense

import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.repository.CategoryRepository
import com.example.spenddo.domain.repository.ExpenseRepository
import javax.inject.Inject

/**
 * Saves an expense under a saved category. If the typed category matches an existing one (ignoring case
 * and extra spaces), the existing name is used; otherwise the category is created so it can be picked later.
 */
class AddExpenseUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(expense: Expense) {
        val category = categoryRepository.getOrCreate(expense.category)
        expenseRepository.addExpense(expense.copy(category = category.name))
    }
}
