package com.spenddo.domain.usecase.category

import com.spenddo.domain.repository.CategoryRepository
import javax.inject.Inject

/** How many expenses (on any date) would be deleted together with the category [name]. */
class CountCategoryExpensesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(name: String): Int = repository.countExpenses(name)
}
