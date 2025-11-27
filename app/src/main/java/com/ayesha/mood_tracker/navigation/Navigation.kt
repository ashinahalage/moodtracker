package com.ayesha.mood_tracker.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ayesha.mood_tracker.ui.screens.DetailScreen
import com.ayesha.mood_tracker.ui.screens.MainScreen
import com.ayesha.mood_tracker.ui.screens.ReportScreen
import com.ayesha.mood_tracker.viewmodel.MoodViewModel

sealed class Screen(val route: String) {
    object Main : Screen("main")
    object Detail : Screen("detail/{moodId}") {
        fun createRoute(moodId: Long) = "detail/$moodId"
    }
    object Report : Screen("report")
}

@Composable
fun MoodTrackerNavigation(
    navController: NavHostController = rememberNavController(),
    viewModel: MoodViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            MainScreen(
                viewModel = viewModel,
                onNavigateToDetail = { moodId ->
                    navController.navigate(Screen.Detail.createRoute(moodId))
                },
                onNavigateToReport = {
                    navController.navigate(Screen.Report.route)
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("moodId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val moodId = backStackEntry.arguments?.getLong("moodId") ?: 0L
            DetailScreen(
                moodId = moodId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Report.route) {
            ReportScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}