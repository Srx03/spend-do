package com.spenddo.domain.model

import java.time.YearMonth

/** Total amount spent in [month]. */
data class MonthlyTotal(
    val month: YearMonth,
    val total: Double
)
