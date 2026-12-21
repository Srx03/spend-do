package com.example.spenddo.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

/** Central, cached formatters for every user-facing date and time. */
object DateFormatters {
    private val fullDate = DateTimeFormatter.ofPattern("EEEE, d MMMM")
    private val shortDayOfWeek = DateTimeFormatter.ofPattern("EEE")
    private val monthYear = DateTimeFormatter.ofPattern("MMM yyyy")
    private val time = DateTimeFormatter.ofPattern("H:mm")
    private val twoDigitHour = DateTimeFormatter.ofPattern("HH")
    private val twoDigitMinute = DateTimeFormatter.ofPattern("mm")

    /** `Monday, 1 January` */
    fun formatFullDate(date: LocalDate): String = date.format(fullDate)

    /** `MON` */
    fun formatShortDayOfWeek(date: LocalDate): String = date.format(shortDayOfWeek).uppercase()

    /** `Jan 2025` */
    fun formatMonthYear(month: YearMonth): String = month.format(monthYear)

    /** `8:05` */
    fun formatTime(value: LocalTime): String = value.format(time)

    /** Zero-padded hour for time-picker digits: `08`. */
    fun formatPickerHour(value: LocalTime): String = value.format(twoDigitHour)

    /** Zero-padded minute for time-picker digits: `05`. */
    fun formatPickerMinute(value: LocalTime): String = value.format(twoDigitMinute)
}
