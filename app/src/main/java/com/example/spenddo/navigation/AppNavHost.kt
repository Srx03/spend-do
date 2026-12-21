package com.example.spenddo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.spenddo.presentation.home.HomeScreen
import com.example.spenddo.presentation.stats.StatsScreen
import com.example.spenddo.presentation.todo.TodoScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Route.Home,
        modifier = modifier
    ) {
        composable<Route.Home> {
            HomeScreen()
        }
        composable<Route.Todo> {
            TodoScreen()
        }
        composable<Route.Stats> {
            StatsScreen()
        }
    }
}
