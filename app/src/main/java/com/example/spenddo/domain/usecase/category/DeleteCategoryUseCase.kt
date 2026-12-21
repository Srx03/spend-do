package com.example.spenddo.domain.usecase.category

import com.example.spenddo.domain.repository.CategoryRepository
import javax.inject.Inject

/** Permanently deletes the category [name] and every expense recorded under it. */
class DeleteCategoryUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    suspend operator fun invoke(name: String) = repository.deleteWithExpenses(name)
}
