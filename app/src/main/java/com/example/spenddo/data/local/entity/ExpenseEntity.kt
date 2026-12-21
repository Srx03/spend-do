package com.example.spenddo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val epochDay: Long,          // LocalDate.toEpochDay()
    val category: String,
    val amount: Double,
    val note: String = ""
)
