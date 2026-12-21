package com.example.spenddo.presentation.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.example.spenddo.R
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme

/** Centered progress indicator shown while a screen section waits for its first data. */
@Composable
fun LoadingComponent(modifier: Modifier = Modifier) {
    val loadingDescription = stringResource(R.string.loading)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.giant)
            .semantics { contentDescription = loadingDescription },
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Preview
@Composable
private fun LoadingComponentPreview() {
    SpendDoTheme { LoadingComponent() }
}
