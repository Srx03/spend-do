package com.example.spenddo.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spenddo.domain.model.DailyExpenses
import com.example.spenddo.domain.model.CategoryName
import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.usecase.category.CountCategoryExpensesUseCase
import com.example.spenddo.domain.usecase.category.DeleteCategoryUseCase
import com.example.spenddo.domain.usecase.category.GetCategoriesUseCase
import com.example.spenddo.domain.usecase.expense.AddExpenseUseCase
import com.example.spenddo.domain.usecase.expense.DeleteExpenseUseCase
import com.example.spenddo.domain.usecase.expense.GetExpensesForDateUseCase
import com.example.spenddo.domain.usecase.expense.GetMonthlyTotalsUseCase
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
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getExpensesForDate: GetExpensesForDateUseCase,
    getMonthlyTotals: GetMonthlyTotalsUseCase,
    getCategories: GetCategoriesUseCase,
    private val countCategoryExpenses: CountCategoryExpensesUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
    private val addExpense: AddExpenseUseCase,
    private val deleteExpense: DeleteExpenseUseCase
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val expenseForm = MutableStateFlow<ExpenseFormState?>(null)

    private val _effects = MutableSharedFlow<HomeEffect>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val effects: SharedFlow<HomeEffect> = _effects.asSharedFlow()

    // No Loading emission per date: the initial state already shows Loading, and on later date switches
    // the previous day stays visible until Room answers, so the list below doesn't jump.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val dayExpenses: Flow<DayExpensesState> = selectedDate.flatMapLatest { date ->
        getExpensesForDate(date).map { it.toDayExpensesState() }
    }

    private val categoryNames: Flow<List<String>> =
        getCategories().map { categories -> categories.map { it.name } }

    val state: StateFlow<HomeUiState> = combine(
        selectedDate,
        dayExpenses,
        getMonthlyTotals(MONTHS_IN_SUMMARY),
        categoryNames,
        expenseForm
    ) { date, expenses, monthlyTotals, categories, form ->
        HomeUiState(
            selectedDate = date,
            dayExpenses = expenses,
            monthlyTotals = monthlyTotals,
            categories = categories,
            expenseForm = form
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(FlowDefaults.STOP_TIMEOUT_MS),
        initialValue = HomeUiState()
    )

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.DateSelected -> selectedDate.update { event.date }
            HomeEvent.OpenAddSheet -> expenseForm.update { ExpenseFormState() }
            HomeEvent.CloseAddSheet -> expenseForm.update { null }
            is HomeEvent.CategoryChanged -> updateForm { it.copy(category = event.category) }
            is HomeEvent.AmountChanged -> updateForm { it.copy(amount = event.amount) }
            is HomeEvent.NoteChanged -> updateForm { it.copy(note = event.note) }
            HomeEvent.SaveExpense -> saveExpense()
            is HomeEvent.DeleteCategory -> requestCategoryDeletion(event.name)
            HomeEvent.ConfirmCategoryDeletion -> confirmCategoryDeletion()
            HomeEvent.DismissCategoryDeletion -> updateForm { it.copy(pendingCategoryDeletion = null) }
            is HomeEvent.DeleteExpense -> removeExpense(event.expense)
            is HomeEvent.UndoDelete -> viewModelScope.launch { addExpense(event.expense) }
        }
    }

    private fun updateForm(transform: (ExpenseFormState) -> ExpenseFormState) {
        expenseForm.update { form -> form?.let(transform) }
    }

    private fun saveExpense() {
        val form = expenseForm.value ?: return
        val amount = form.parsedAmount
        if (!form.isValid || amount == null) {
            updateForm { it.copy(showValidationErrors = true) }
            return
        }
        viewModelScope.launch {
            addExpense(
                Expense(
                    date = selectedDate.value,
                    category = form.category.trim(),
                    amount = amount,
                    note = form.note.trim()
                )
            )
            expenseForm.update { null }
        }
    }

    /** Deletes an unused category right away; asks for confirmation when expenses would be deleted too. */
    private fun requestCategoryDeletion(name: String) {
        viewModelScope.launch {
            val expenseCount = countCategoryExpenses(name)
            if (expenseCount == 0) {
                deleteCategory(name)
                clearCategoryIfDeleted(name)
            } else {
                updateForm { it.copy(pendingCategoryDeletion = CategoryDeletion(name, expenseCount)) }
            }
        }
    }

    private fun confirmCategoryDeletion() {
        val pending = expenseForm.value?.pendingCategoryDeletion ?: return
        updateForm { it.copy(pendingCategoryDeletion = null) }
        viewModelScope.launch {
            deleteCategory(pending.name)
            clearCategoryIfDeleted(pending.name)
        }
    }

    /** Empties the form's category field if it still names the category that was just deleted. */
    private fun clearCategoryIfDeleted(name: String) {
        updateForm { form ->
            if (CategoryName.key(form.category) == CategoryName.key(name)) form.copy(category = "") else form
        }
    }

    private fun removeExpense(expense: Expense) {
        viewModelScope.launch {
            deleteExpense(expense)
            _effects.tryEmit(HomeEffect.ExpenseDeleted(expense))
        }
    }

    private fun DailyExpenses.toDayExpensesState(): DayExpensesState =
        if (expenses.isEmpty()) DayExpensesState.Empty
        else DayExpensesState.Content(expenses = expenses, total = total)

    private companion object {
        const val MONTHS_IN_SUMMARY = 6
    }
}
