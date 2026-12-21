package com.example.spenddo.domain.model

import java.time.LocalDate

data class Expense(
    val id: Long = 0L,
    val date: LocalDate,
    val category: String,
    val amount: Double,
    val note: String = ""
)
