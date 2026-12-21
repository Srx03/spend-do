package com.example.spenddo.ui.theme

import androidx.compose.ui.graphics.Color

private const val CONTAINER_ALPHA = 0.16f

/** Accent pair for an expense category: [content] for icons, text and chart bars, [container] for backgrounds. */
data class CategoryColors(
    val content: Color,
    val container: Color
)

/** Muted tones that read well on graphite surfaces; containers are a soft tint of the same hue. */
private val CategoryPalette = listOf(
    Color(0xFF8CC5A0), // Sage
    Color(0xFFD9BD62), // Gold
    Color(0xFF8FA9C7), // Slate blue
    Color(0xFFD58B6E), // Terracotta
    Color(0xFFB59BC4), // Mauve
    Color(0xFF7FB8B5), // Teal grey
    Color(0xFFC9B28F), // Sand
).map { content -> CategoryColors(content = content, container = content.copy(alpha = CONTAINER_ALPHA)) }

/** Stable colors for [category], so the same category looks the same on every screen. */
fun categoryColorsFor(category: String): CategoryColors =
    CategoryPalette[(category.hashCode() and Int.MAX_VALUE) % CategoryPalette.size]
