package com.example.spenddo.presentation.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spenddo.domain.model.Todo
import com.example.spenddo.domain.usecase.todo.AddTodoUseCase
import com.example.spenddo.domain.usecase.todo.DeleteTodoUseCase
import com.example.spenddo.domain.usecase.todo.GetTodosForDateUseCase
import com.example.spenddo.domain.usecase.todo.UpdateTodoUseCase
import com.example.spenddo.presentation.common.FlowDefaults
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val getTodosForDate: GetTodosForDateUseCase,
    private val addTodo: AddTodoUseCase,
    private val updateTodo: UpdateTodoUseCase,
    private val deleteTodo: DeleteTodoUseCase
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val todoForm = MutableStateFlow<TodoFormState?>(null)

    private val _effects = MutableSharedFlow<TodoEffect>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effects: SharedFlow<TodoEffect> = _effects.asSharedFlow()

    // No Loading emission per date: the initial state already shows Loading, and on later date switches
    // the previous day stays visible until Room answers, so the list doesn't flicker.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val todos: Flow<TodoListState> = selectedDate.flatMapLatest { date ->
        getTodosForDate(date)
            .map { todos -> if (todos.isEmpty()) TodoListState.Empty else TodoListState.Content(todos) }
    }

    val state: StateFlow<TodoUiState> = combine(selectedDate, todos, todoForm) { date, todos, form ->
        TodoUiState(selectedDate = date, todos = todos, todoForm = form)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(FlowDefaults.STOP_TIMEOUT_MS),
        initialValue = TodoUiState()
    )

    fun onEvent(event: TodoEvent) {
        when (event) {
            is TodoEvent.DateSelected -> selectedDate.update { event.date }
            TodoEvent.OpenAddSheet -> todoForm.update { TodoFormState() }
            is TodoEvent.OpenEditSheet -> todoForm.update {
                TodoFormState(editingTodo = event.todo, title = event.todo.title, time = event.todo.time)
            }
            TodoEvent.CloseSheet -> todoForm.update { null }
            is TodoEvent.TitleChanged -> updateForm { it.copy(title = event.title) }
            TodoEvent.TimeToggled -> updateForm { it.copy(time = if (it.time == null) DEFAULT_TODO_TIME else null) }
            is TodoEvent.TimeChanged -> updateForm { it.copy(time = event.time) }
            TodoEvent.SaveTodo -> saveTodo()
            is TodoEvent.ToggleComplete -> viewModelScope.launch {
                updateTodo(event.todo.copy(isCompleted = !event.todo.isCompleted))
            }
            is TodoEvent.DeleteTodo -> removeTodo(event.todo)
            is TodoEvent.UndoDelete -> viewModelScope.launch { addTodo(event.todo) }
        }
    }

    private fun updateForm(transform: (TodoFormState) -> TodoFormState) {
        todoForm.update { form -> form?.let(transform) }
    }

    private fun saveTodo() {
        val form = todoForm.value ?: return
        if (!form.isValid) {
            updateForm { it.copy(showValidationErrors = true) }
            return
        }
        val title = form.title.trim()
        viewModelScope.launch {
            val editing = form.editingTodo
            if (editing != null) {
                updateTodo(editing.copy(title = title, time = form.time))
            } else {
                addTodo(Todo(date = selectedDate.value, title = title, time = form.time))
            }
            todoForm.update { null }
        }
    }

    private fun removeTodo(todo: Todo) {
        viewModelScope.launch {
            deleteTodo(todo)
            _effects.tryEmit(TodoEffect.TodoDeleted(todo))
        }
    }

    private companion object {
        /** Time pre-filled when the user turns on "Add time". */
        val DEFAULT_TODO_TIME: LocalTime = LocalTime.of(8, 0)
    }
}
