package com.example.spenddo.domain.repository

import com.example.spenddo.domain.model.Todo
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TodoRepository {
    fun getTodosForDate(date: LocalDate): Flow<List<Todo>>
    fun getTodosForDateRange(from: LocalDate, to: LocalDate): Flow<List<Todo>>
    suspend fun addTodo(todo: Todo)
    suspend fun updateTodo(todo: Todo)
    suspend fun deleteTodo(todo: Todo)
}
