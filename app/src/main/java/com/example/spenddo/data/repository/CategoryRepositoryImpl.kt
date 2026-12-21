package com.example.spenddo.data.repository

import androidx.room.withTransaction
import com.example.spenddo.data.local.AppDatabase
import com.example.spenddo.data.local.dao.CategoryDao
import com.example.spenddo.data.local.dao.ExpenseDao
import com.example.spenddo.data.local.entity.CategoryEntity
import com.example.spenddo.data.mapper.toDomain
import com.example.spenddo.domain.model.Category
import com.example.spenddo.domain.model.CategoryName
import com.example.spenddo.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val categoryDao: CategoryDao,
    private val expenseDao: ExpenseDao
) : CategoryRepository {

    override fun getCategories(): Flow<List<Category>> =
        categoryDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getOrCreate(name: String): Category {
        val key = CategoryName.key(name)
        categoryDao.findByKey(key)?.let { return it.toDomain() }

        val entity = CategoryEntity(name = CategoryName.clean(name), nameKey = key)
        val id = categoryDao.insert(entity)
        // IGNORED_INSERT means another write added the same key in between; the unique index kept one row.
        return if (id != IGNORED_INSERT) {
            entity.copy(id = id).toDomain()
        } else {
            checkNotNull(categoryDao.findByKey(key)) { "Category '$key' was ignored as a duplicate but not found" }
                .toDomain()
        }
    }

    override suspend fun countExpenses(name: String): Int {
        val spellings = expenseSpellingsOf(name)
        return if (spellings.isEmpty()) 0 else expenseDao.countByCategories(spellings)
    }

    override suspend fun deleteWithExpenses(name: String) {
        database.withTransaction {
            val spellings = expenseSpellingsOf(name)
            if (spellings.isNotEmpty()) expenseDao.deleteByCategories(spellings)
            categoryDao.deleteByKey(CategoryName.key(name))
        }
    }

    /**
     * Every category text stored on expenses that belongs to [name]'s category. Expenses keep the name as
     * text, and older rows may differ in case or spacing, so matching uses the Kotlin key rather than SQL.
     */
    private suspend fun expenseSpellingsOf(name: String): List<String> {
        val key = CategoryName.key(name)
        return expenseDao.getDistinctCategories().filter { CategoryName.key(it) == key }
    }

    private companion object {
        const val IGNORED_INSERT = -1L
    }
}
