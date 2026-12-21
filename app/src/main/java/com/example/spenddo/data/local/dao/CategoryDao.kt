package com.example.spenddo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.spenddo.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    /** Returns the new row id, or -1 when a category with the same key already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CategoryEntity): Long

    @Query("SELECT * FROM categories WHERE nameKey = :nameKey LIMIT 1")
    suspend fun findByKey(nameKey: String): CategoryEntity?

    @Query("SELECT * FROM categories ORDER BY nameKey ASC")
    fun getAll(): Flow<List<CategoryEntity>>

    @Query("DELETE FROM categories WHERE nameKey = :nameKey")
    suspend fun deleteByKey(nameKey: String): Int
}
