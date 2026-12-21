package com.example.spenddo.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.spenddo.R
import com.example.spenddo.presentation.home.CategorySuggestions
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.ui.theme.categoryColorsFor

private val CategoryDotSize = 10.dp

/**
 * Category field that is both a search box and a picker. Tapping it lists every saved category; typing
 * filters the list. When the typed name doesn't exist yet, an "Add …" option is shown first. Picking an
 * option fills the field; the category itself is saved together with the expense. Each saved category
 * has a delete button; whether deletion needs confirmation is decided by the caller.
 *
 * @param categories saved category names, already sorted.
 * @param isError shows the required-field error under the field.
 * @param onDeleteCategory called with a saved category name when its delete button is tapped.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerComponent(
    value: String,
    categories: List<String>,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val suggestions = remember(value, categories) { CategorySuggestions.from(value, categories) }
    val focusManager = LocalFocusManager.current
    val isMenuVisible = expanded && !suggestions.isEmpty

    ExposedDropdownMenuBox(
        expanded = isMenuVisible,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true
            },
            label = { Text(stringResource(R.string.expense_category_label)) },
            placeholder = { Text(stringResource(R.string.category_placeholder)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isMenuVisible) },
            isError = isError,
            supportingText = if (isError) {
                { Text(stringResource(R.string.error_required)) }
            } else null,
            singleLine = true,
            // "Next" closes the menu (it overlaps the Amount field) and moves on to Amount.
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = {
                expanded = false
                focusManager.moveFocus(FocusDirection.Down)
            }),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = isMenuVisible,
            onDismissRequest = { expanded = false }
        ) {
            suggestions.newCategory?.let { newName ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.add_new_category, newName),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    onClick = {
                        onValueChange(newName)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
            suggestions.matches.forEach { name ->
                DropdownMenuItem(
                    text = { Text(name) },
                    leadingIcon = { CategoryDot(category = name) },
                    trailingIcon = {
                        IconButton(onClick = {
                            expanded = false
                            onDeleteCategory(name)
                        }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.delete_category, name),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = {
                        onValueChange(name)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Composable
private fun CategoryDot(category: String, modifier: Modifier = Modifier) {
    val color = remember(category) { categoryColorsFor(category).content }
    Box(
        modifier = modifier
            .size(CategoryDotSize)
            .background(color, CircleShape)
    )
}

@Preview
@Composable
private fun CategoryPickerComponentPreview() {
    SpendDoTheme {
        Column {
            CategoryPickerComponent(
                value = "Co",
                categories = listOf("Coffee", "Food", "Rent"),
                isError = false,
                onValueChange = {},
                onDeleteCategory = {}
            )
        }
    }
}
