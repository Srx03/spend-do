package com.example.spenddo.domain.model

import java.util.Locale

/**
 * Rules for category names. Two names are the same category when their [key]s are equal, so
 * "Food", " food " and "FOOD" all match one category, including non-ASCII letters ("Ćevapi" / "ćevapi").
 */
object CategoryName {
    private val repeatedWhitespace = Regex("\\s+")

    /** The name as it should be stored and shown: trimmed, with inner whitespace collapsed to single spaces. */
    fun clean(raw: String): String = raw.trim().replace(repeatedWhitespace, " ")

    /** Case-insensitive identity used for matching and uniqueness. */
    fun key(raw: String): String = clean(raw).lowercase(Locale.ROOT)
}
