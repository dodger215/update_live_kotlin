
package com.ked.updates.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.models.Headline
import com.ked.updates.data.repository.PreferencesRepository
import com.ked.updates.data.websocket.NewsWebSocketManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.random.Random

class IntroViewModel(
    private val repository: PreferencesRepository,
    private val webSocketManager: NewsWebSocketManager? = null
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentTip = MutableStateFlow("")
    val currentTip: StateFlow<String> = _currentTip.asStateFlow()

    private val _fetchStatus = MutableStateFlow("Preparing your news feed...")
    val fetchStatus: StateFlow<String> = _fetchStatus.asStateFlow()

    private val tips = listOf(
        "Swipe left on articles to save them for later reading.",
        "Pull down to refresh any news section for the latest updates.",
        "Use the Explore tab to discover personalized news recommendations.",
        "Articles are cached for offline reading for up to 12 hours.",
        "Tap on categories to filter news by your interests.",
        "Enable dark mode in settings for comfortable night reading.",
        "Bookmark your favorite topics for quick access.",
        "Share interesting articles directly from the app.",
        "Set notifications for breaking news in your preferred categories.",
        "The app updates headlines every 30 minutes automatically."
    )

    private val json = Json { ignoreUnknownKeys = true }

    init {
        // Start showing random tips
        startRandomTips()
    }

    fun startInitialFetch() {
        viewModelScope.launch {
            // Fetch initial data for HOME and EXPLORE categories
            val categories = listOf("HOME", "POPULAR", "BUSINESS", "NEWS")

            categories.forEachIndexed { index, category ->
                _fetchStatus.value = when (index) {
                    0 -> "Loading breaking news..."
                    1 -> "Fetching trending stories..."
                    2 -> "Getting business updates..."
                    3 -> "Loading general news..."
                    else -> "Preparing your feed..."
                }

                fetchCategoryData(category)
            }

            completeLoading()
        }
    }

    private suspend fun fetchCategoryData(category: String) {
        webSocketManager?.let { manager ->
            withContext(Dispatchers.IO) {
                // This would connect and fetch data
                // In a real implementation, you'd fetch and cache the data
                // For now, we'll simulate a delay
                kotlinx.coroutines.delay(1500) // Simulate network delay
            }
        }
    }

    private fun startRandomTips() {
        viewModelScope.launch {
            while (true) {
                // Update tip every 5 seconds
                _currentTip.value = tips[Random.nextInt(tips.size)]
                kotlinx.coroutines.delay(5000)
            }
        }
    }

    fun completeLoading() {
        _isLoading.value = false
        _fetchStatus.value = "Ready to go!"
    }

    fun completeIntro() {
        viewModelScope.launch {
            repository.setFirstTime(false)
        }
    }
}