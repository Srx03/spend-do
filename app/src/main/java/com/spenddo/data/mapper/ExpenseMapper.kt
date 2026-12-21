package com.spenddo.data.mapper

import com.spenddo.data.local.entity.ExpenseEntity
import com.spenddo.domain.model.Expense
import java.time.LocalDate

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    date = LocalDate.ofEpochDay(epochDay),
    category = category,
    amount = amount,
    note = note
)

fun Expense.toEntity() = ExpenseEntity(
    id = id,
    epochDay = date.toEpochDay(),
    category = category,
    amount = amount,
    note = note
)
