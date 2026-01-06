package com.ked.updates.ui

sealed class Screen(val route: String) {
    object Intro : Screen("intro")
    object Main : Screen("main")
    object ArticleDetail : Screen("article_detail/{route}") {
        fun createRoute(route: String) = "article_detail/${route.replace("/", "|")}"
    }
}

sealed class BottomBarScreen(val route: String, val title: String) {
    object Home : BottomBarScreen("home", "Home")
    object Explore : BottomBarScreen("explore", "Explore")
    object LiveTV : BottomBarScreen("live_tv", "Live TV")
    object Settings : BottomBarScreen("settings", "Settings")
}
