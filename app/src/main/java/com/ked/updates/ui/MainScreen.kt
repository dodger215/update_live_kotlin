package com.ked.updates.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.repository.PreferencesRepository
import com.ked.updates.data.websocket.NewsWebSocketManager
import com.ked.updates.ui.home.HomeScreen
import com.ked.updates.ui.explore.ExploreScreen
import com.ked.updates.ui.tv.LiveTVScreen
import com.ked.updates.ui.settings.SettingsScreen
import com.ked.updates.ui.home.HomeViewModel
import com.ked.updates.ui.explore.ExploreViewModel
import com.ked.updates.ui.tv.LiveTVViewModel
import com.ked.updates.ui.settings.SettingsViewModel

@Composable
fun MainScreen(
    onArticleClick: (String) -> Unit,
    webSocketManager: NewsWebSocketManager,
    preferencesRepository: PreferencesRepository,
    newsDao: NewsDao,
    context: android.content.Context
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomBarScreen.Home,
        BottomBarScreen.Explore,
        BottomBarScreen.LiveTV,
        BottomBarScreen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                when (screen) {
                                    BottomBarScreen.Home -> Icons.Default.Home
                                    BottomBarScreen.Explore -> Icons.Default.Search
                                    BottomBarScreen.LiveTV -> Icons.Default.LiveTv
                                    BottomBarScreen.Settings -> Icons.Default.Settings
                                },
                                contentDescription = null
                            )
                        },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomBarScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomBarScreen.Home.route) {
                // Call HomeScreen with dependencies, not viewModel
                HomeScreen(
                    onArticleClick = onArticleClick,
                    webSocketManager = webSocketManager,
                    newsDao = newsDao,
                    context = context
                )
            }
            composable(BottomBarScreen.Explore.route) {
                // Similarly for ExploreScreen
                ExploreScreen(
                    onArticleClick = onArticleClick,
                    webSocketManager = webSocketManager,
                    newsDao = newsDao,
                    context = context
                )
            }
            composable(BottomBarScreen.LiveTV.route) {
                val viewModel: LiveTVViewModel = viewModel(
                    factory = ViewModelFactory(
                        webSocketManager = webSocketManager,
                        newsDao = newsDao
                    )
                )
                LiveTVScreen(viewModel = viewModel)
            }
            composable(BottomBarScreen.Settings.route) {
                val viewModel: SettingsViewModel = viewModel(
                    factory = ViewModelFactory(
                        preferencesRepository = preferencesRepository
                    )
                )
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}