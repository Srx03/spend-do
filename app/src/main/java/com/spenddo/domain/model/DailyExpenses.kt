package com.spenddo.domain.model

/** All expenses recorded for a single day, with their summed [total]. */
data class DailyExpenses(
    val expenses: List<Expense>,
    val total: Double
)
