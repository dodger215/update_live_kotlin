package com.ked.updates

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ked.updates.data.local.AppDatabase
import com.ked.updates.data.repository.PreferencesRepository
import com.ked.updates.data.websocket.NewsWebSocketManager
import com.ked.updates.ui.NewsNavHost
import com.ked.updates.ui.Screen
import com.ked.updates.ui.theme.UpdatesTheme
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val okHttpClient = OkHttpClient()
        val webSocketManager = NewsWebSocketManager(okHttpClient)
        val preferencesRepository = PreferencesRepository(applicationContext)
        val database = AppDatabase.getDatabase(applicationContext)
        val newsDao = database.newsDao()

        setContent {
            val isDarkMode by preferencesRepository.isDarkMode.collectAsState(initial = false)
            val accentColor by preferencesRepository.themeColor.collectAsState(initial = null)
            val isFirstTime by preferencesRepository.isFirstTime.collectAsState(initial = true)

            UpdatesTheme(
                darkTheme = isDarkMode ?: false,
                accentColor = accentColor
            ) {
                val navController = androidx.navigation.compose.rememberNavController()

                // Root Navigation
                NewsNavHost(
                    navController = navController,
                    startDestination = if (isFirstTime == true) Screen.Intro.route else Screen.Main.route,
                    webSocketManager = webSocketManager,
                    preferencesRepository = preferencesRepository,
                    newsDao = newsDao,
                    context = applicationContext
                )
            }
        }
    }
}
