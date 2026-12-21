package com.example.spenddo.presentation.todo

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spenddo.R
import com.example.spenddo.domain.model.Todo
import com.example.spenddo.presentation.common.components.DateSelectorComponent
import com.example.spenddo.presentation.common.components.EmptyStateComponent
import com.example.spenddo.presentation.common.components.LoadingComponent
import com.example.spenddo.presentation.common.showUndoSnackbar
import com.example.spenddo.presentation.todo.components.TodoFormSheetComponent
import com.example.spenddo.presentation.todo.components.TodoItemComponent
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.LocalTime

/** Todo list entry point: binds [TodoViewModel] and shows an undo snackbar after deletes. */
@Composable
fun TodoScreen(
    modifier: Modifier = Modifier,
    viewModel: TodoViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.todo_deleted)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is TodoEffect.TodoDeleted -> snackbarHostState.showUndoSnackbar(
                    message = deletedMessage,
                    undoLabel = undoLabel,
                    onUndo = { viewModel.onEvent(TodoEvent.UndoDelete(effect.todo)) }
                )
            }
        }
    }

    TodoScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

/**
 * Todos for the selected day with a date picker on top. Items can be checked, edited or swiped away;
 * the add/edit sheet is shown while [TodoUiState.todoForm] is not `null`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreenContent(
    state: TodoUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (TodoEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.todo_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(TodoEvent.OpenAddSheet) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_todo))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = Spacing.fabClearance)
        ) {
            item(key = "date_selector") {
                DateSelectorComponent(
                    selectedDate = state.selectedDate,
                    onDateSelected = { onEvent(TodoEvent.DateSelected(it)) },
                    modifier = Modifier.padding(vertical = Spacing.small)
                )
            }

            when (val todos = state.todos) {
                TodoListState.Loading -> item(key = "loading") { LoadingComponent() }

                TodoListState.Empty -> item(key = "empty") {
                    EmptyStateComponent(
                        emoji = stringResource(R.string.empty_todos_emoji),
                        title = stringResource(R.string.empty_todos_title),
                        subtitle = stringResource(R.string.empty_todos_subtitle)
                    )
                }

                is TodoListState.Content -> items(todos.todos, key = { it.id }) { todo ->
                    TodoItemComponent(
                        todo = todo,
                        onToggle = { onEvent(TodoEvent.ToggleComplete(todo)) },
                        onEdit = { onEvent(TodoEvent.OpenEditSheet(todo)) },
                        onDelete = { onEvent(TodoEvent.DeleteTodo(todo)) },
                        modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.extraSmall)
                    )
                }
            }
        }
    }

    state.todoForm?.let { form ->
        TodoFormSheetComponent(
            form = form,
            onTitleChange = { onEvent(TodoEvent.TitleChanged(it)) },
            onTimeToggle = { onEvent(TodoEvent.TimeToggled) },
            onTimeChange = { onEvent(TodoEvent.TimeChanged(it)) },
            onSave = { onEvent(TodoEvent.SaveTodo) },
            onDismiss = { onEvent(TodoEvent.CloseSheet) }
        )
    }
}

private val previewTodos = listOf(
    Todo(id = 1, date = LocalDate.now(), title = "Pay rent", time = LocalTime.of(9, 30)),
    Todo(id = 2, date = LocalDate.now(), title = "Buy groceries", isCompleted = true)
)

@Preview
@Composable
private fun TodoScreenContentPreview() {
    SpendDoTheme {
        TodoScreenContent(
            state = TodoUiState(todos = TodoListState.Content(previewTodos)),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}

@Preview
@Composable
private fun TodoScreenContentEmptyPreview() {
    SpendDoTheme {
        TodoScreenContent(
            state = TodoUiState(todos = TodoListState.Empty),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}

@Preview
@Composable
private fun TodoScreenContentLoadingPreview() {
    SpendDoTheme {
        TodoScreenContent(
            state = TodoUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}
