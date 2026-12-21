package com.example.spenddo.presentation.todo.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spenddo.R
import com.example.spenddo.presentation.todo.TodoField
import com.example.spenddo.presentation.todo.TodoFormState
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.DateFormatters
import java.time.LocalTime

private val ChipIconSize = 16.dp
private val DrumValueWidth = 72.dp
private val DrumValueHeight = 60.dp
private val DrumBorderWidth = 1.dp
private const val DRUM_BORDER_ALPHA = 0.4f
private val DrumLabelLetterSpacing = 1.5.sp

/**
 * Modal sheet for creating or editing a todo. Fully stateless: the title, optional time and validation
 * come from [form]. Turning the time chip on reveals an hour/minute picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoFormSheetComponent(
    form: TodoFormState,
    onTitleChange: (String) -> Unit,
    onTimeToggle: () -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = modifier
    ) {
        TodoForm(
            form = form,
            onTitleChange = onTitleChange,
            onTimeToggle = onTimeToggle,
            onTimeChange = onTimeChange,
            onSave = onSave,
            onCancel = onDismiss
        )
    }
}

@Composable
private fun TodoForm(
    form: TodoFormState,
    onTitleChange: (String) -> Unit,
    onTimeToggle: () -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleError = form.fieldError(TodoField.Title)

    Column(
        modifier = modifier
            .padding(horizontal = Spacing.huge)
            .padding(bottom = Spacing.giant),
        verticalArrangement = Arrangement.spacedBy(Spacing.large)
    ) {
        Text(
            text = stringResource(if (form.isEditing) R.string.edit_task else R.string.new_task),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = form.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.task_title_label)) },
            isError = titleError,
            supportingText = if (titleError) {
                { Text(stringResource(R.string.error_title_empty)) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        TimeToggleRow(time = form.time, onTimeToggle = onTimeToggle)

        AnimatedVisibility(
            visible = form.time != null,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            form.time?.let { time -> InlineTimePicker(time = time, onTimeChange = onTimeChange) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            TextButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.cancel))
            }
            Button(onClick = onSave, modifier = Modifier.weight(1f)) {
                Text(stringResource(if (form.isEditing) R.string.save else R.string.add))
            }
        }
    }
}

@Composable
private fun TimeToggleRow(
    time: LocalTime?,
    onTimeToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        FilterChip(
            selected = time != null,
            onClick = onTimeToggle,
            label = {
                Text(time?.let(DateFormatters::formatTime) ?: stringResource(R.string.add_time_optional))
            },
            leadingIcon = {
                Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(ChipIconSize))
            }
        )
        if (time != null) {
            IconButton(onClick = onTimeToggle) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.remove_time),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InlineTimePicker(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = Spacing.extraLarge, horizontal = Spacing.huge),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        DrumColumn(
            label = stringResource(R.string.picker_hour_label),
            display = DateFormatters.formatPickerHour(time),
            increaseDescription = stringResource(R.string.increase_hour),
            decreaseDescription = stringResource(R.string.decrease_hour),
            onIncrement = { onTimeChange(time.plusHours(1)) },
            onDecrement = { onTimeChange(time.minusHours(1)) }
        )

        Text(
            text = stringResource(R.string.time_separator),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.extraSmall)
        )

        // Minutes wrap within the hour (59 -> 00) without changing the hour.
        DrumColumn(
            label = stringResource(R.string.picker_minute_label),
            display = DateFormatters.formatPickerMinute(time),
            increaseDescription = stringResource(R.string.increase_minute),
            decreaseDescription = stringResource(R.string.decrease_minute),
            onIncrement = { onTimeChange(time.withMinute(time.plusMinutes(1).minute)) },
            onDecrement = { onTimeChange(time.withMinute(time.minusMinutes(1).minute)) }
        )
    }
}

@Composable
private fun DrumColumn(
    label: String,
    display: String,
    increaseDescription: String,
    decreaseDescription: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonColors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surface
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = DrumLabelLetterSpacing
        )

        FilledTonalIconButton(onClick = onIncrement, colors = buttonColors) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = increaseDescription)
        }

        Box(
            modifier = Modifier
                .size(width = DrumValueWidth, height = DrumValueHeight)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(
                    width = DrumBorderWidth,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = DRUM_BORDER_ALPHA),
                    shape = MaterialTheme.shapes.medium
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = display,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )
        }

        FilledTonalIconButton(onClick = onDecrement, colors = buttonColors) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = decreaseDescription)
        }
    }
}

@Preview
@Composable
private fun TodoFormPreview() {
    SpendDoTheme {
        TodoForm(
            form = TodoFormState(title = "Pay rent", time = LocalTime.of(9, 30)),
            onTitleChange = {}, onTimeToggle = {}, onTimeChange = {}, onSave = {}, onCancel = {}
        )
    }
}

@Preview
@Composable
private fun TodoFormErrorPreview() {
    SpendDoTheme {
        TodoForm(
            form = TodoFormState(showValidationErrors = true),
            onTitleChange = {}, onTimeToggle = {}, onTimeChange = {}, onSave = {}, onCancel = {}
        )
    }
}
