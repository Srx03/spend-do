package com.example.spenddo.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme

/**
 * Centered placeholder for an empty list: a large emoji, a title and a hint.
 *
 * @param emoji decorative emoji shown above the text.
 */
@Composable
fun EmptyStateComponent(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.giant),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small)
    ) {
        Text(text = emoji, style = MaterialTheme.typography.displayMedium)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun EmptyStateComponentPreview() {
    SpendDoTheme {
        EmptyStateComponent(emoji = "💸", title = "No expenses yet", subtitle = "Tap + to track your spending")
    }
}
