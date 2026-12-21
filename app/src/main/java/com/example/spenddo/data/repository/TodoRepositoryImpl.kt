package com.example.spenddo.data.repository

import com.example.spenddo.data.local.dao.TodoDao
import com.example.spenddo.data.mapper.toDomain
import com.example.spenddo.data.mapper.toEntity
import com.example.spenddo.domain.model.Todo
import com.example.spenddo.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class TodoRepositoryImpl @Inject constructor(
    private val dao: TodoDao
) : TodoRepository {

    override fun getTodosForDate(date: LocalDate): Flow<List<Todo>> =
        dao.getTodosForDay(date.toEpochDay()).map { list -> list.map { it.toDomain() } }

    override fun getTodosForDateRange(from: LocalDate, to: LocalDate): Flow<List<Todo>> =
        dao.getTodosForRange(from.toEpochDay(), to.toEpochDay()).map { list -> list.map { it.toDomain() } }

    override suspend fun addTodo(todo: Todo) = dao.insert(todo.toEntity())

    override suspend fun updateTodo(todo: Todo) = dao.update(todo.toEntity())

    override suspend fun deleteTodo(todo: Todo) = dao.delete(todo.toEntity())
}
