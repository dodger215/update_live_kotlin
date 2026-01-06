package com.ked.updates.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.repository.PreferencesRepository
import com.ked.updates.data.websocket.NewsWebSocketManager
import com.ked.updates.ui.article.ArticleDetailScreen
import com.ked.updates.ui.article.ArticleDetailViewModel

@Composable
fun NewsNavHost(
    navController: NavHostController,
    startDestination: String,
    webSocketManager: NewsWebSocketManager,
    preferencesRepository: PreferencesRepository,
    newsDao: NewsDao,
    context: Context
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Intro.route) {
            IntroScreen(
                preferencesRepository = preferencesRepository,
                onFinished = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Intro.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Main.route) {
            MainScreen(
                onArticleClick = { route ->
                    navController.navigate(Screen.ArticleDetail.createRoute(route))
                },
                webSocketManager = webSocketManager,
                preferencesRepository = preferencesRepository,
                newsDao = newsDao,
                context = context,
            )
        }
        composable(Screen.ArticleDetail.route) { backStackEntry ->
            val route = backStackEntry.arguments?.getString("route")?.replace("|", "/") ?: ""
            val viewModel: ArticleDetailViewModel = viewModel(factory = ViewModelFactory(webSocketManager, newsDao))
            ArticleDetailScreen(
                route = route,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
