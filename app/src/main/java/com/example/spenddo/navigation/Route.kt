package com.example.spenddo.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Home : Route

    @Serializable
    data object Todo : Route

    @Serializable
    data object Stats : Route
}
