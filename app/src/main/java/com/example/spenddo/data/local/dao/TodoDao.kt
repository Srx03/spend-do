package com.example.spenddo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.spenddo.data.local.entity.TodoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: TodoEntity)

    @Update
    suspend fun update(todo: TodoEntity)

    @Delete
    suspend fun delete(todo: TodoEntity)

    @Query("SELECT * FROM todos WHERE epochDay = :epochDay ORDER BY createdAt ASC")
    fun getTodosForDay(epochDay: Long): Flow<List<TodoEntity>>

    @Query(
        "SELECT * FROM todos WHERE epochDay >= :startEpochDay AND epochDay <= :endEpochDay ORDER BY epochDay ASC"
    )
    fun getTodosForRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TodoEntity>>
}
