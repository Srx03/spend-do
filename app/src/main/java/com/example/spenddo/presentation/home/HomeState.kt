package com.example.spenddo.presentation.home

import com.example.spenddo.domain.model.Expense
import com.example.spenddo.domain.model.MonthlyTotal
import java.time.LocalDate

data class HomeUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val dayExpenses: DayExpensesState = DayExpensesState.Loading,
    val monthlyTotals: List<MonthlyTotal> = emptyList(),
    /** Saved category names offered in the add-expense category picker, sorted alphabetically. */
    val categories: List<String> = emptyList(),
    /** Add-expense form; `null` while the sheet is closed. */
    val expenseForm: ExpenseFormState? = null
)

sealed interface DayExpensesState {
    data object Loading : DayExpensesState
    data object Empty : DayExpensesState
    data class Content(val expenses: List<Expense>, val total: Double) : DayExpensesState
}

/** Required form fields, in top-to-bottom display order. */
enum class ExpenseField { Category, Amount }

data class ExpenseFormState(
    val category: String = "",
    val amount: String = "",
    val note: String = "",
    /** Flips to `true` on the first save attempt; inline errors are hidden until then. */
    val showValidationErrors: Boolean = false,
    /** A category waiting for the user to confirm deleting it along with its expenses; `null` = no dialog. */
    val pendingCategoryDeletion: CategoryDeletion? = null
) {
    /** The entered amount when it is a valid positive number (accepts `,` or `.` as decimal separator). */
    val parsedAmount: Double?
        get() = amount.replace(DECIMAL_COMMA, DECIMAL_POINT).toDoubleOrNull()?.takeIf { it > 0.0 }

    val isValid: Boolean get() = ExpenseField.entries.none(::isInvalid)

    fun fieldError(field: ExpenseField): Boolean = showValidationErrors && isInvalid(field)

    private fun isInvalid(field: ExpenseField): Boolean = when (field) {
        ExpenseField.Category -> category.isBlank()
        ExpenseField.Amount -> parsedAmount == null
    }

    private companion object {
        const val DECIMAL_COMMA = ','
        const val DECIMAL_POINT = '.'
    }
}

/** A category the user asked to delete that still has [expenseCount] expenses, which would be deleted too. */
data class CategoryDeletion(
    val name: String,
    val expenseCount: Int
)

sealed interface HomeEvent {
    data class DateSelected(val date: LocalDate) : HomeEvent
    data object OpenAddSheet : HomeEvent
    data object CloseAddSheet : HomeEvent
    data class CategoryChanged(val category: String) : HomeEvent
    data class AmountChanged(val amount: String) : HomeEvent
    data class NoteChanged(val note: String) : HomeEvent
    data object SaveExpense : HomeEvent
    data class DeleteCategory(val name: String) : HomeEvent
    data object ConfirmCategoryDeletion : HomeEvent
    data object DismissCategoryDeletion : HomeEvent
    data class DeleteExpense(val expense: Expense) : HomeEvent
    data class UndoDelete(val expense: Expense) : HomeEvent
}

sealed interface HomeEffect {
    data class ExpenseDeleted(val expense: Expense) : HomeEffect
}
