package com.spenddo.domain.usecase.todo

import com.spenddo.domain.model.Todo
import com.spenddo.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class GetTodosForDateUseCase @Inject constructor(
    private val repository: TodoRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<Todo>> =
        repository.getTodosForDate(date)
}
