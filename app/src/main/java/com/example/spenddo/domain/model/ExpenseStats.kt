package com.example.spenddo.domain.model

/** Spending for a period: per-category totals sorted from highest to lowest, plus the overall [total]. */
data class ExpenseStats(
    val categoryTotals: List<CategoryTotal>,
    val total: Double
)
