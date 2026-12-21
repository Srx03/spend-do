package com.spenddo.domain.usecase.todo

import com.spenddo.domain.model.Todo
import com.spenddo.domain.repository.TodoRepository
import javax.inject.Inject

class UpdateTodoUseCase @Inject constructor(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(todo: Todo) = repository.updateTodo(todo)
}
