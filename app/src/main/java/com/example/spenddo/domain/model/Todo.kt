package com.example.spenddo.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class Todo(
    val id: Long = 0L,
    val date: LocalDate,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val time: LocalTime? = null  // null = no time assigned
)
