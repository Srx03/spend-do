package com.example.spenddo.presentation.common

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult

/** Shows a short snackbar with an undo action and calls [onUndo] if the user taps it. */
suspend fun SnackbarHostState.showUndoSnackbar(
    message: String,
    undoLabel: String,
    onUndo: () -> Unit
) {
    val result = showSnackbar(message = message, actionLabel = undoLabel, duration = SnackbarDuration.Short)
    if (result == SnackbarResult.ActionPerformed) onUndo()
}
