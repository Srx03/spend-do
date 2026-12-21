package com.example.spenddo.domain.repository

import com.example.spenddo.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /** All saved categories, sorted alphabetically (case-insensitive). */
    fun getCategories(): Flow<List<Category>>

    /** Returns the existing category matching [name] (see `CategoryName.key`), or saves and returns a new one. */
    suspend fun getOrCreate(name: String): Category

    /** Number of expenses, on any date, recorded under the category matching [name]. */
    suspend fun countExpenses(name: String): Int

    /** Deletes the category matching [name] together with every expense recorded under it, atomically. */
    suspend fun deleteWithExpenses(name: String)
}
