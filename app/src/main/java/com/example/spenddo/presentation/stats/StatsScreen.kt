package com.example.spenddo.presentation.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spenddo.R
import com.example.spenddo.domain.model.CategoryTotal
import com.example.spenddo.domain.model.ExpenseStats
import com.example.spenddo.domain.model.TodoStats
import com.example.spenddo.presentation.common.components.LoadingComponent
import com.example.spenddo.presentation.common.components.SummaryStatComponent
import com.example.spenddo.presentation.stats.components.ExpenseCategorySection
import com.example.spenddo.presentation.stats.components.MonthSelectorComponent
import com.example.spenddo.presentation.stats.components.TodoProductivitySection
import com.example.spenddo.ui.theme.Spacing
import com.example.spenddo.ui.theme.SpendDoTheme
import com.example.spenddo.util.CurrencyFormatter
import java.time.YearMonth

/** Statistics entry point: binds [StatsViewModel]. */
@Composable
fun StatsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    StatsScreenContent(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

/** Monthly statistics: month picker, total spending, spending by category and todo productivity. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreenContent(
    state: StatsUiState,
    onEvent: (StatsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.stats_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = Spacing.giant),
            verticalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            item(key = "month_selector") {
                MonthSelectorComponent(
                    months = state.availableMonths,
                    selectedMonth = state.selectedMonth,
                    onMonthSelected = { onEvent(StatsEvent.MonthSelected(it)) }
                )
            }

            when (val content = state.content) {
                StatsContentState.Loading -> item(key = "loading") { LoadingComponent() }

                is StatsContentState.Content -> {
                    item(key = "total_spending") {
                        val formattedTotal = remember(content.expenseStats.total) {
                            CurrencyFormatter.format(content.expenseStats.total)
                        }
                        SummaryStatComponent(
                            label = stringResource(R.string.total_spending),
                            value = formattedTotal,
                            modifier = Modifier.padding(horizontal = Spacing.large)
                        )
                    }
                    item(key = "category_chart") {
                        ExpenseCategorySection(
                            categoryTotals = content.expenseStats.categoryTotals,
                            modifier = Modifier.padding(horizontal = Spacing.large)
                        )
                    }
                    item(key = "todo_productivity") {
                        TodoProductivitySection(
                            stats = content.todoStats,
                            modifier = Modifier.padding(horizontal = Spacing.large)
                        )
                    }
                }
            }
        }
    }
}

private val previewMonths = YearMonth.now().let { now -> listOf(now.minusMonths(1), now) }

@Preview
@Composable
private fun StatsScreenContentPreview() {
    val categoryTotals = listOf(CategoryTotal("Rent", 600.0), CategoryTotal("Food", 240.5))
    SpendDoTheme {
        StatsScreenContent(
            state = StatsUiState(
                availableMonths = previewMonths,
                content = StatsContentState.Content(
                    expenseStats = ExpenseStats(categoryTotals, categoryTotals.sumOf { it.total }),
                    todoStats = TodoStats(total = 10, completed = 6, missed = 2)
                )
            ),
            onEvent = {}
        )
    }
}

@Preview
@Composable
private fun StatsScreenContentLoadingPreview() {
    SpendDoTheme {
        StatsScreenContent(state = StatsUiState(availableMonths = previewMonths), onEvent = {})
    }
}
