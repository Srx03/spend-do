package com.example.spenddo.domain.model

/**
 * Todo productivity for a period. [missed] counts todos dated before today that are still not completed;
 * [pending] is everything that is neither completed nor missed.
 */
data class TodoStats(
    val total: Int,
    val completed: Int,
    val missed: Int
) {
    val pending: Int get() = (total - completed - missed).coerceAtLeast(0)
}
