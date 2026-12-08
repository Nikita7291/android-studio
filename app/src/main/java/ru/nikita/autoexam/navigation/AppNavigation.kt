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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.launch
import ru.nikita.autoexam.ChecklistScreen
import ru.nikita.autoexam.DataManagementScreen
import ru.nikita.autoexam.ExerciseDetailScreen
import ru.nikita.autoexam.ExerciseListScreen
import ru.nikita.autoexam.HomeScreen
import ru.nikita.autoexam.QuizScreen
import ru.nikita.autoexam.SettingsScreen
import ru.nikita.autoexam.WeatherScreen
import ru.nikita.autoexam.R
import androidx.compose.ui.res.stringResource
import ru.nikita.autoexam.data.DrivingRepository
import ru.nikita.autoexam.data.local.AppDatabase
import ru.nikita.autoexam.settings.UserPreferences

private const val EXERCISE_DETAIL_ROUTE = "exercise/{exerciseId}"
private const val DATA_ROUTE = "data-management"
private const val SETTINGS_ROUTE = "settings"

private enum class AppTab(
    val route: String,
    val titleRes: Int,
    val iconRes: Int
) {
    HOME("home", R.string.txt_glavnaya, R.string.txt_icon_home),
    EXERCISES("exercises", R.string.txt_uprazhneniya, R.string.txt_icon_car_front),
    CHECKLIST("checklist", R.string.txt_pamyatka, R.string.txt_icon_check),
    QUIZ("quiz", R.string.txt_test, R.string.nav_icon_quiz),
    WEATHER("weather", R.string.txt_pogoda, R.string.nav_icon_weather)
}

@Composable
internal fun AppNavigation(onQuizCompleted: (Int, Int) -> Unit) {
    val context = LocalContext.current.applicationContext
    val database = remember(context) { AppDatabase.getInstance(context) }
    val repository = remember(database) { DrivingRepository(database, context) }
    val preferences = remember(context) { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(repository) {
        repository.initialize()
    }

    val exercises by repository.observeExercises().collectAsState(initial = emptyList())
    val questions by repository.observeQuestions().collectAsState(initial = emptyList())
    val checklistItems by repository.observeChecklist().collectAsState(initial = emptyList())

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
                            icon = { Text(stringResource(tab.iconRes), fontSize = 19.sp) },
                            label = { Text(stringResource(tab.titleRes), fontSize = 10.sp) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            NavHost(navController = navController, startDestination = AppTab.HOME.route) {
                composable(AppTab.HOME.route) {
                    HomeScreen(
                        onOpenExercises = { navController.navigateToTab(AppTab.EXERCISES.route) },
                        onOpenChecklist = { navController.navigateToTab(AppTab.CHECKLIST.route) },
                        onOpenQuiz = { navController.navigateToTab(AppTab.QUIZ.route) },
                        onOpenExercise = { exerciseId -> navController.navigate("exercise/$exerciseId") },
                        onOpenDataManagement = { navController.navigate(DATA_ROUTE) },
                        onOpenSettings = { navController.navigate(SETTINGS_ROUTE) },
                        onOpenWeather = { navController.navigateToTab(AppTab.WEATHER.route) }
                    )
                }

                composable(AppTab.EXERCISES.route) {
                    ExerciseListScreen(
                        exercises = exercises,
                        onOpenExercise = { exerciseId -> navController.navigate("exercise/$exerciseId") }
                    )
                }

                composable(AppTab.CHECKLIST.route) {
                    ChecklistScreen(
                        items = checklistItems,
                        onCheckedChange = { item, checked ->
                            scope.launch { repository.updateChecklistItem(item.copy(isChecked = checked)) }
                        }
                    )
                }

                composable(AppTab.QUIZ.route) {
                    QuizScreen(questions = questions, onQuizCompleted = onQuizCompleted)
                }

                composable(AppTab.WEATHER.route) {
                    WeatherScreen()
                }

                composable(DATA_ROUTE) {
                    DataManagementScreen(
                        exercises = exercises,
                        questions = questions,
                        checklistItems = checklistItems,
                        repository = repository
                    )
                }

                composable(SETTINGS_ROUTE) {
                    SettingsScreen(preferences = preferences)
                }

                composable(
                    route = EXERCISE_DETAIL_ROUTE,
                    arguments = listOf(navArgument("exerciseId") { type = NavType.IntType })
                ) { entry ->
                    val exerciseId = entry.arguments?.getInt("exerciseId")
                    val exercise = exercises.firstOrNull { it.id == exerciseId }

                    if (exercise != null) {
                        ExerciseDetailScreen(exercise = exercise, onBack = { navController.popBackStack() })
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.txt_uprazhnenie_ne_naideno))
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
