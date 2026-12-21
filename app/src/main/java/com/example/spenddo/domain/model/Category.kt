package com.example.spenddo.domain.model

/** A saved expense category the user can pick when adding an expense. */
data class Category(
    val id: Long = 0L,
    val name: String
)
