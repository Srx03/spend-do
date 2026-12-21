package com.spenddo.domain.usecase.todo

import com.spenddo.domain.model.Todo
import com.spenddo.domain.repository.TodoRepository
import javax.inject.Inject

class DeleteTodoUseCase @Inject constructor(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(todo: Todo) = repository.deleteTodo(todo)
}
