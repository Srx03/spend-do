package com.example.spenddo.presentation.todo

import com.example.spenddo.domain.model.Todo
import java.time.LocalDate
import java.time.LocalTime

data class TodoUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val todos: TodoListState = TodoListState.Loading,
    /** Add/edit form; `null` while the sheet is closed. */
    val todoForm: TodoFormState? = null
)

sealed interface TodoListState {
    data object Loading : TodoListState
    data object Empty : TodoListState
    data class Content(val todos: List<Todo>) : TodoListState
}

/** Required form fields, in top-to-bottom display order. */
enum class TodoField { Title }

data class TodoFormState(
    /** The todo being edited, or `null` when creating a new one. */
    val editingTodo: Todo? = null,
    val title: String = "",
    /** Optional time of day; `null` means no time is set. */
    val time: LocalTime? = null,
    /** Flips to `true` on the first save attempt; inline errors are hidden until then. */
    val showValidationErrors: Boolean = false
) {
    val isEditing: Boolean get() = editingTodo != null

    val isValid: Boolean get() = TodoField.entries.none(::isInvalid)

    fun fieldError(field: TodoField): Boolean = showValidationErrors && isInvalid(field)

    private fun isInvalid(field: TodoField): Boolean = when (field) {
        TodoField.Title -> title.isBlank()
    }
}

sealed interface TodoEvent {
    data class DateSelected(val date: LocalDate) : TodoEvent
    data object OpenAddSheet : TodoEvent
    data class OpenEditSheet(val todo: Todo) : TodoEvent
    data object CloseSheet : TodoEvent
    data class TitleChanged(val title: String) : TodoEvent
    data object TimeToggled : TodoEvent
    data class TimeChanged(val time: LocalTime) : TodoEvent
    data object SaveTodo : TodoEvent
    data class ToggleComplete(val todo: Todo) : TodoEvent
    data class DeleteTodo(val todo: Todo) : TodoEvent
    data class UndoDelete(val todo: Todo) : TodoEvent
}

sealed interface TodoEffect {
    data class TodoDeleted(val todo: Todo) : TodoEffect
}
