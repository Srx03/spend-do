package com.example.spenddo.domain.usecase.category

import com.example.spenddo.domain.model.Category
import com.example.spenddo.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observes all saved expense categories, sorted alphabetically. */
class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository
) {
    operator fun invoke(): Flow<List<Category>> = repository.getCategories()
}
