package com.example.studymate

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState

sealed class Screen(val route: String, val label: String) {
    data object Home : Screen("home", "Home")
    data object Quiz : Screen("quiz", "Quiz")
    data object Stats : Screen("stats", "Stats")
    data object Settings : Screen("settings", "Settings")
}

@Composable
fun AppNavigation(navController: NavHostController) {
    Scaffold(bottomBar = { BottomBar(navController) }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onStartQuiz = { navController.navigate(Screen.Quiz.route) },
                    onStats = { navController.navigate(Screen.Stats.route) }
                )
            }
            composable(Screen.Quiz.route) { QuizScreen() }
            composable(Screen.Stats.route) { StatisticsScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val items = listOf(Screen.Home, Screen.Quiz, Screen.Stats, Screen.Settings)
    val entry by navController.currentBackStackEntryAsState()
    val current = entry?.destination?.route
    NavigationBar {
        items.forEach { screen ->
            val icon = when (screen) {
                Screen.Home -> Icons.Default.Home
                Screen.Quiz -> Icons.Default.Quiz
                Screen.Stats -> Icons.Default.BarChart
                Screen.Settings -> Icons.Default.Settings
            }
            NavigationBarItem(
                selected = current == screen.route,
                onClick = { navController.navigate(screen.route) { launchSingleTop = true } },
                icon = { Icon(icon, contentDescription = screen.label) },
                label = { Text(screen.label) }
            )
        }
    }
}
