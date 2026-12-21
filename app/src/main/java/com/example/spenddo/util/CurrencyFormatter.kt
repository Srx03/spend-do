package com.example.spenddo.util

import java.text.NumberFormat

/** Central formatter for every user-facing money amount (Bosnia and Herzegovina convertible mark). */
object CurrencyFormatter {
    const val CURRENCY_SYMBOL = "KM"
    private const val CENT_DIGITS = 2

    private val withCents = NumberFormat.getNumberInstance().apply {
        minimumFractionDigits = CENT_DIGITS
        maximumFractionDigits = CENT_DIGITS
    }
    private val wholeUnits = NumberFormat.getNumberInstance().apply {
        maximumFractionDigits = 0
    }

    /** `12.50 KM` */
    fun format(amount: Double): String = "${withCents.format(amount)} $CURRENCY_SYMBOL"

    /** `13 KM`, rounded for compact summaries. */
    fun formatWhole(amount: Double): String = "${wholeUnits.format(amount)} $CURRENCY_SYMBOL"
}
