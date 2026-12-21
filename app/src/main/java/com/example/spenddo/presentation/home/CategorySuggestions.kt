package com.example.spenddo.presentation.home

import com.example.spenddo.domain.model.CategoryName

/**
 * What the category picker offers for the current input.
 *
 * @property matches saved categories containing the typed text; names that start with it come first.
 * @property newCategory the cleaned typed name when no saved category matches it exactly, so it can be
 * offered as "Add …"; `null` when the input is blank or already exists.
 */
data class CategorySuggestions(
    val matches: List<String>,
    val newCategory: String?
) {
    val isEmpty: Boolean get() = matches.isEmpty() && newCategory == null

    companion object {
        fun from(query: String, categories: List<String>): CategorySuggestions {
            val queryKey = CategoryName.key(query)
            if (queryKey.isEmpty()) return CategorySuggestions(matches = categories, newCategory = null)

            val keyed = categories.map { it to CategoryName.key(it) }
            val matches = keyed
                .filter { (_, key) -> key.contains(queryKey) }
                .sortedBy { (_, key) -> !key.startsWith(queryKey) }
                .map { (name, _) -> name }
            val exists = keyed.any { (_, key) -> key == queryKey }
            // The input already names a saved category and nothing else matches: nothing left to pick.
            if (exists && matches.size == 1) return CategorySuggestions(matches = emptyList(), newCategory = null)
            return CategorySuggestions(
                matches = matches,
                newCategory = if (exists) null else CategoryName.clean(query)
            )
        }
    }
}
