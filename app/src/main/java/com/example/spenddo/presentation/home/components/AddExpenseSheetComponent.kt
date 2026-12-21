package com.example.spenddo.presentation.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.spenddo.R
import com.example.spenddo.presentation.home.ExpenseField
import com.example.spenddo.presentation.home.ExpenseFormState
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.CurrencyFormatter

/**
 * Modal sheet for adding an expense. Fully stateless: field values and validation come from [form],
 * and inline errors appear only after the first save attempt. The category field searches and picks from
 * [categories] or offers to add a new one. Deleting a category that still has expenses shows a
 * confirmation dialog first (driven by [ExpenseFormState.pendingCategoryDeletion]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheetComponent(
    form: ExpenseFormState,
    categories: List<String>,
    onCategoryChange: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onConfirmCategoryDeletion: () -> Unit,
    onDismissCategoryDeletion: () -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = modifier
    ) {
        ExpenseForm(
            form = form,
            categories = categories,
            onCategoryChange = onCategoryChange,
            onDeleteCategory = onDeleteCategory,
            onAmountChange = onAmountChange,
            onNoteChange = onNoteChange,
            onSave = onSave,
            onCancel = onDismiss
        )
    }

    form.pendingCategoryDeletion?.let { deletion ->
        DeleteCategoryDialogComponent(
            deletion = deletion,
            onConfirm = onConfirmCategoryDeletion,
            onDismiss = onDismissCategoryDeletion
        )
    }
}

@Composable
private fun ExpenseForm(
    form: ExpenseFormState,
    categories: List<String>,
    onCategoryChange: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryError = form.fieldError(ExpenseField.Category)
    val amountError = form.fieldError(ExpenseField.Amount)

    Column(
        modifier = modifier
            .padding(horizontal = Spacing.huge)
            .padding(bottom = Spacing.giant),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Text(
            text = stringResource(R.string.add_expense),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = Spacing.extraSmall)
        )

        CategoryPickerComponent(
            value = form.category,
            categories = categories,
            isError = categoryError,
            onValueChange = onCategoryChange,
            onDeleteCategory = onDeleteCategory,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = form.amount,
            onValueChange = onAmountChange,
            label = { Text(stringResource(R.string.expense_amount_label)) },
            prefix = { Text(CurrencyFormatter.CURRENCY_SYMBOL) },
            isError = amountError,
            supportingText = if (amountError) {
                { Text(stringResource(R.string.error_invalid_amount)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = form.note,
            onValueChange = onNoteChange,
            label = { Text(stringResource(R.string.expense_note_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            TextButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.cancel))
            }
            Button(onClick = onSave, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

@Preview
@Composable
private fun ExpenseFormPreview() {
    SpendDoTheme {
        ExpenseForm(
            form = ExpenseFormState(category = "Food", amount = "12.50"),
            categories = listOf("Coffee", "Food", "Rent"),
            onCategoryChange = {}, onDeleteCategory = {}, onAmountChange = {}, onNoteChange = {}, onSave = {}, onCancel = {}
        )
    }
}

@Preview
@Composable
private fun ExpenseFormErrorsPreview() {
    SpendDoTheme {
        ExpenseForm(
            form = ExpenseFormState(amount = "abc", showValidationErrors = true),
            categories = emptyList(),
            onCategoryChange = {}, onDeleteCategory = {}, onAmountChange = {}, onNoteChange = {}, onSave = {}, onCancel = {}
        )
    }
}
