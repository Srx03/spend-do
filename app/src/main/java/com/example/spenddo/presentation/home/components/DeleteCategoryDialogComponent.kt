package com.example.spenddo.presentation.home.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.spenddo.R
import com.example.spenddo.presentation.home.CategoryDeletion
import com.example.spenddo.ui.theme.SpendDoTheme

/**
 * Confirmation before deleting a category that still has expenses. States how many expenses will be
 * permanently deleted with it; the destructive action is shown in the error color.
 */
@Composable
fun DeleteCategoryDialogComponent(
    deletion: CategoryDeletion,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(stringResource(R.string.delete_category_title, deletion.name)) },
        text = {
            Text(
                pluralStringResource(
                    R.plurals.delete_category_message,
                    deletion.expenseCount,
                    deletion.expenseCount
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.delete),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Preview
@Composable
private fun DeleteCategoryDialogComponentPreview() {
    SpendDoTheme {
        DeleteCategoryDialogComponent(
            deletion = CategoryDeletion(name = "Food", expenseCount = 5),
            onConfirm = {},
            onDismiss = {}
        )
    }
}
