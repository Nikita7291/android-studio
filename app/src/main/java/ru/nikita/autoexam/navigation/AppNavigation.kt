package ru.nikita.autoexam.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.nikita.autoexam.ChecklistScreen
import ru.nikita.autoexam.ExerciseDetailScreen
import ru.nikita.autoexam.ExerciseListScreen
import ru.nikita.autoexam.HomeScreen
import ru.nikita.autoexam.QuizScreen
import ru.nikita.autoexam.data.drivingExercises

private const val EXERCISE_DETAIL_ROUTE = "exercise/{exerciseId}"

private enum class AppTab(
    val route: String,
    val title: String,
    val icon: String
) {
    HOME("home", "Главная", "⌂"),
    EXERCISES("exercises", "Упражнения", "🚘"),
    CHECKLIST("checklist", "Памятка", "✓"),
    QUIZ("quiz", "Тест", "?")
}

@Composable
internal fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isExerciseDetails = currentDestination?.route == EXERCISE_DETAIL_ROUTE

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!isExerciseDetails) {
                NavigationBar(containerColor = Color.White) {
                    AppTab.values().forEach { tab ->
                        val selected = currentDestination
                            ?.hierarchy
                            ?.any { destination -> destination.route == tab.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Text(tab.icon, fontSize = 19.sp) },
                            label = { Text(tab.title, fontSize = 10.sp) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            NavHost(
                navController = navController,
                startDestination = AppTab.HOME.route
            ) {
                composable(AppTab.HOME.route) {
                    HomeScreen(
                        onOpenExercises = {
                            navController.navigateToTab(AppTab.EXERCISES.route)
                        },
                        onOpenChecklist = {
                            navController.navigateToTab(AppTab.CHECKLIST.route)
                        },
                        onOpenQuiz = {
                            navController.navigateToTab(AppTab.QUIZ.route)
                        },
                        onOpenExercise = { exerciseId ->
                            navController.navigate("exercise/$exerciseId")
                        }
                    )
                }

                composable(AppTab.EXERCISES.route) {
                    ExerciseListScreen(
                        onOpenExercise = { exerciseId ->
                            navController.navigate("exercise/$exerciseId")
                        }
                    )
                }

                composable(AppTab.CHECKLIST.route) {
                    ChecklistScreen()
                }

                composable(AppTab.QUIZ.route) {
                    QuizScreen()
                }

                composable(
                    route = EXERCISE_DETAIL_ROUTE,
                    arguments = listOf(
                        navArgument("exerciseId") {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val exerciseId = entry.arguments?.getInt("exerciseId")
                    val exercise = drivingExercises.firstOrNull { it.id == exerciseId }

                    if (exercise != null) {
                        ExerciseDetailScreen(
                            exercise = exercise,
                            onBack = { navController.popBackStack() }
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Упражнение не найдено")
                        }
                    }
                }
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
