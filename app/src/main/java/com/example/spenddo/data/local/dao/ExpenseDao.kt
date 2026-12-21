package com.example.spenddo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.spenddo.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses WHERE epochDay = :epochDay ORDER BY id ASC")
    fun getExpensesForDay(epochDay: Long): Flow<List<ExpenseEntity>>

    @Query(
        "SELECT * FROM expenses WHERE epochDay >= :startEpochDay AND epochDay <= :endEpochDay ORDER BY epochDay ASC"
    )
    fun getExpensesForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ExpenseEntity>>

    /** Every distinct category spelling stored on expenses (older rows may differ in case or spacing). */
    @Query("SELECT DISTINCT category FROM expenses")
    suspend fun getDistinctCategories(): List<String>

    @Query("SELECT COUNT(*) FROM expenses WHERE category IN (:categories)")
    suspend fun countByCategories(categories: List<String>): Int

    @Query("DELETE FROM expenses WHERE category IN (:categories)")
    suspend fun deleteByCategories(categories: List<String>): Int
}
