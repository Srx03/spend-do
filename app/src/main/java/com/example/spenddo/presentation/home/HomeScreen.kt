package com.example.spenddo.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spenddo.R
import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.model.MonthlyTotal
import com.example.spenddo.presentation.common.components.DateSelectorComponent
import com.example.spenddo.presentation.common.components.EmptyStateComponent
import com.example.spenddo.presentation.common.components.LoadingComponent
import com.example.spenddo.presentation.common.components.SummaryStatComponent
import com.example.spenddo.presentation.common.showUndoSnackbar
import com.example.spenddo.presentation.home.components.AddExpenseSheetComponent
import com.example.spenddo.presentation.home.components.ExpenseItemComponent
import com.example.spenddo.presentation.home.components.MonthlySummarySection
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.CurrencyFormatter
import com.example.spenddo.util.DateFormatters
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.YearMonth

private const val NO_EXPENSES = 0
private const val ZERO_AMOUNT = 0.0

/** Expense tracker entry point: binds [HomeViewModel] and shows an undo snackbar after deletes. */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.expense_deleted)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is HomeEffect.ExpenseDeleted -> snackbarHostState.showUndoSnackbar(
                    message = deletedMessage,
                    undoLabel = undoLabel,
                    onUndo = { viewModel.onEvent(HomeEvent.UndoDelete(effect.expense)) }
                )
            }
        }
    }

    HomeScreenContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

/**
 * Expense tracker for the selected day: date picker, day total, the day's expenses, and a six-month
 * spending overview. The add-expense sheet is shown while [HomeUiState.expenseForm] is not `null`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    state: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedDate = remember(state.selectedDate) { DateFormatters.formatFullDate(state.selectedDate) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onEvent(HomeEvent.OpenAddSheet) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_expense))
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
                    onDateSelected = { onEvent(HomeEvent.DateSelected(it)) },
                    modifier = Modifier.padding(vertical = Spacing.small)
                )
            }

            dayExpensesItems(dayExpenses = state.dayExpenses, onEvent = onEvent)

            item(key = "monthly_summary") {
                MonthlySummarySection(
                    monthlyTotals = state.monthlyTotals,
                    modifier = Modifier.padding(Spacing.large)
                )
            }
        }
    }

    state.expenseForm?.let { form ->
        AddExpenseSheetComponent(
            form = form,
            categories = state.categories,
            onCategoryChange = { onEvent(HomeEvent.CategoryChanged(it)) },
            onDeleteCategory = { onEvent(HomeEvent.DeleteCategory(it)) },
            onConfirmCategoryDeletion = { onEvent(HomeEvent.ConfirmCategoryDeletion) },
            onDismissCategoryDeletion = { onEvent(HomeEvent.DismissCategoryDeletion) },
            onAmountChange = { onEvent(HomeEvent.AmountChanged(it)) },
            onNoteChange = { onEvent(HomeEvent.NoteChanged(it)) },
            onSave = { onEvent(HomeEvent.SaveExpense) },
            onDismiss = { onEvent(HomeEvent.CloseAddSheet) }
        )
    }
}

private fun LazyListScope.dayExpensesItems(
    dayExpenses: DayExpensesState,
    onEvent: (HomeEvent) -> Unit
) {
    when (dayExpenses) {
        DayExpensesState.Loading -> item(key = "loading") { LoadingComponent() }

        DayExpensesState.Empty -> {
            item(key = "day_total") { DayTotal(total = ZERO_AMOUNT) }
            item(key = "expenses_header") { ExpensesHeader(count = NO_EXPENSES) }
            item(key = "empty") {
                EmptyStateComponent(
                    emoji = stringResource(R.string.empty_expenses_emoji),
                    title = stringResource(R.string.empty_expenses_title),
                    subtitle = stringResource(R.string.empty_expenses_subtitle)
                )
            }
        }

        is DayExpensesState.Content -> {
            item(key = "day_total") { DayTotal(total = dayExpenses.total) }
            item(key = "expenses_header") { ExpensesHeader(count = dayExpenses.expenses.size) }
            items(dayExpenses.expenses, key = { it.id }) { expense ->
                ExpenseItemComponent(
                    expense = expense,
                    onDelete = { onEvent(HomeEvent.DeleteExpense(expense)) },
                    modifier = Modifier.padding(horizontal = Spacing.large, vertical = Spacing.extraSmall)
                )
            }
        }
    }
}

@Composable
private fun DayTotal(total: Double, modifier: Modifier = Modifier) {
    val formattedTotal = remember(total) { CurrencyFormatter.format(total) }
    SummaryStatComponent(
        label = stringResource(R.string.day_total),
        value = formattedTotal,
        modifier = modifier.padding(horizontal = Spacing.large, vertical = Spacing.extraSmall)
    )
}

@Composable
private fun ExpensesHeader(count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.large, vertical = Spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.expenses_header),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = pluralStringResource(R.plurals.expense_entry_count, count, count),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private val previewExpenses = listOf(
    Expense(id = 1, date = LocalDate.now(), category = "Food", amount = 12.5, note = "Lunch"),
    Expense(id = 2, date = LocalDate.now(), category = "Transport", amount = 3.2)
)

private val previewMonthlyTotals = listOf(
    MonthlyTotal(YearMonth.now(), 420.0),
    MonthlyTotal(YearMonth.now().minusMonths(1), 980.0)
)

@Preview
@Composable
private fun HomeScreenContentPreview() {
    SpendDoTheme {
        HomeScreenContent(
            state = HomeUiState(
                dayExpenses = DayExpensesState.Content(previewExpenses, previewExpenses.sumOf { it.amount }),
                monthlyTotals = previewMonthlyTotals
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}

@Preview
@Composable
private fun HomeScreenContentEmptyPreview() {
    SpendDoTheme {
        HomeScreenContent(
            state = HomeUiState(dayExpenses = DayExpensesState.Empty, monthlyTotals = previewMonthlyTotals),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}

@Preview
@Composable
private fun HomeScreenContentLoadingPreview() {
    SpendDoTheme {
        HomeScreenContent(
            state = HomeUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}
