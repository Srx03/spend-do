package com.example.spenddo.domain.model

/** Total amount spent on one expense [category]. */
data class CategoryTotal(
    val category: String,
    val total: Double
)
