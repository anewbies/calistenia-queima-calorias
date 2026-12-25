package br.com.calisteniaqueimacalorias.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.calisteniaqueimacalorias.data.health.HealthConnectManager
import br.com.calisteniaqueimacalorias.data.repository.CalisteniaRepository
import br.com.calisteniaqueimacalorias.ui.screens.CircuitDetailScreen
import br.com.calisteniaqueimacalorias.ui.screens.CustomWorkoutScreen
import br.com.calisteniaqueimacalorias.ui.screens.ExerciseDetailScreen
import br.com.calisteniaqueimacalorias.ui.screens.ExerciseLibraryScreen
import br.com.calisteniaqueimacalorias.ui.screens.HistoryScreen
import br.com.calisteniaqueimacalorias.ui.screens.HomeScreen
import br.com.calisteniaqueimacalorias.ui.screens.SettingsScreen
import br.com.calisteniaqueimacalorias.ui.screens.WorkoutPlayerScreen
import br.com.calisteniaqueimacalorias.ui.viewmodel.MainViewModel
import br.com.calisteniaqueimacalorias.ui.viewmodel.WorkoutPlayerViewModel
import br.com.calisteniaqueimacalorias.util.WorkoutFeedbackManager

private enum class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Circuitos", Icons.Filled.LocalFireDepartment),
    EXERCISES("exercises", "Exercícios", Icons.Filled.FitnessCenter),
    CUSTOM("custom", "Treino Livre", Icons.Filled.Build),
    HISTORY("history", "Histórico", Icons.Filled.History)
}

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel,
    repository: CalisteniaRepository,
    feedbackManager: WorkoutFeedbackManager,
    healthConnectManager: HealthConnectManager
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.HOME.route) {
                HomeScreen(
                    viewModel = mainViewModel,
                    onCircuitClick = { id -> navController.navigate("circuit/$id") },
                    onStartCircuit = { id -> navController.navigate("player/$id") },
                    onOpenSettings = { navController.navigate("settings") },
                    onOpenCustomWorkouts = {
                        navController.navigate(BottomTab.CUSTOM.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(BottomTab.EXERCISES.route) {
                ExerciseLibraryScreen(
                    viewModel = mainViewModel,
                    onExerciseClick = { id -> navController.navigate("exercise/$id") }
                )
            }

            composable(BottomTab.CUSTOM.route) {
                CustomWorkoutScreen(
                    viewModel = mainViewModel,
                    onStartWorkout = { id -> navController.navigate("player/$id") },
                    onCircuitDetail = { id -> navController.navigate("circuit/$id") }
                )
            }

            composable(BottomTab.HISTORY.route) {
                HistoryScreen(
                    viewModel = mainViewModel,
                    onOpenSettings = { navController.navigate("settings") }
                )
            }

            composable("settings") {
                SettingsScreen(
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "circuit/{circuitId}",
                arguments = listOf(navArgument("circuitId") { type = NavType.StringType })
            ) { entry ->
                val circuitId = entry.arguments?.getString("circuitId") ?: return@composable
                CircuitDetailScreen(
                    circuitId = circuitId,
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onStartWorkout = { id -> navController.navigate("player/$id") },
                    onExerciseClick = { exId -> navController.navigate("exercise/$exId") },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }

            composable(
                route = "exercise/{exerciseId}",
                arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
            ) { entry ->
                val exerciseId = entry.arguments?.getString("exerciseId") ?: return@composable
                ExerciseDetailScreen(
                    exerciseId = exerciseId,
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }

            composable(
                route = "player/{circuitId}",
                arguments = listOf(navArgument("circuitId") { type = NavType.StringType })
            ) { entry ->
                val circuitId = entry.arguments?.getString("circuitId") ?: return@composable
                val playerVm: WorkoutPlayerViewModel = viewModel(
                    key = "player_$circuitId",
                    factory = WorkoutPlayerViewModel.factory(
                        circuitId = circuitId,
                        repository = repository,
                        feedbackManager = feedbackManager,
                        healthConnectManager = healthConnectManager
                    )
                )
                WorkoutPlayerScreen(
                    viewModel = playerVm,
                    onExit = { navController.popBackStack() },
                    onGoToHistory = {
                        navController.navigate(BottomTab.HISTORY.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
