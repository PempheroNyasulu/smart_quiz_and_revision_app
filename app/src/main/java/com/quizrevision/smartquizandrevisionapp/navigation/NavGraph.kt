package com.quizrevision.smartquizandrevisionapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quizrevision.smartquizandrevisionapp.QuizApplication
import com.quizrevision.smartquizandrevisionapp.ui.screens.*
import com.quizrevision.smartquizandrevisionapp.ui.viewmodel.*

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val app = context.applicationContext as QuizApplication
    val container = app.container

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Home.route) {
            val vm: HomeViewModel = viewModel(factory = ViewModelFactory(container))
            HomeScreen(
                viewModel = vm,
                onBrowseCourses = { navController.navigate(Screen.CourseSelection.route) },
                onResumeQuiz = { topicId -> navController.navigate(Screen.Quiz.createRoute(topicId)) },
                onAboutClick = { navController.navigate(Screen.About.route) },
                onNavBarSelect = { route -> navController.navigateFromBottomBar(route) }
            )
        }

        composable(Screen.CourseSelection.route) {
            val vm: CourseSelectionViewModel = viewModel(factory = ViewModelFactory(container))
            CourseSelectionScreen(
                viewModel = vm,
                onCourseSelected = { courseId ->
                    navController.navigate(Screen.TopicSelection.createRoute(courseId))
                },
                onAboutClick = { navController.navigate(Screen.About.route) },
                onNavBarSelect = { route -> navController.navigateFromBottomBar(route) }
            )
        }

        composable(
            route = Screen.TopicSelection.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: "c1"
            val vm: TopicSelectionViewModel = viewModel(
                factory = ViewModelFactory(container, mapOf("courseId" to courseId))
            )
            TopicSelectionScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onAboutClick = { navController.navigate(Screen.About.route) },
                onTopicSelected = { topicId ->
                    navController.navigate(Screen.Quiz.createRoute(topicId))
                }
            )
        }

        composable(
            route = Screen.Quiz.route,
            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getString("topicId") ?: "t1_1"
            val vm: QuizViewModel = viewModel(
                factory = ViewModelFactory(container, mapOf("topicId" to topicId))
            )
            QuizScreen(
                viewModel = vm,
                onExit = { navController.popBackStack() },
                onAboutClick = { navController.navigate(Screen.About.route) },
                onQuizComplete = { score, total ->
                    navController.navigate(Screen.Result.createRoute(topicId, score, total)) {
                        popUpTo(Screen.Quiz.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("topicId") { type = NavType.StringType },
                navArgument("score") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getString("topicId") ?: "t1_1"
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val total = backStackEntry.arguments?.getInt("total") ?: 0
            val vm: ResultViewModel = viewModel(
                factory = ViewModelFactory(container, mapOf("topicId" to topicId, "score" to score, "total" to total))
            )
            ResultScreen(
                viewModel = vm,
                onBackToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Progress.route) {
            val vm: ProgressViewModel = viewModel(factory = ViewModelFactory(container))
            ProgressScreen(
                viewModel = vm,
                onAboutClick = { navController.navigate(Screen.About.route) },
                onNavBarSelect = { route -> navController.navigateFromBottomBar(route) }
            )
        }

        composable(Screen.AIGenerate.route) {
            val vm: AIGenerateViewModel = viewModel(factory = ViewModelFactory(container))
            AIGenerateScreen(
                viewModel = vm,
                onAboutClick = { navController.navigate(Screen.About.route) },
                onNavBarSelect = { route -> navController.navigateFromBottomBar(route) }
            )
        }

        composable(Screen.About.route) {
            val vm: AboutViewModel = viewModel(factory = ViewModelFactory(container))
            AboutScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private fun NavHostController.navigateFromBottomBar(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
