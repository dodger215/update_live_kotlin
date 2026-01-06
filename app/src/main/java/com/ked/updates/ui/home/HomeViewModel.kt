package com.ked.updates.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ked.updates.data.local.CachedHeadline
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.models.*
import com.ked.updates.data.websocket.NewsWebSocketManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*

class HomeViewModel(
    private val webSocketManager: NewsWebSocketManager,
    private val newsDao: NewsDao,
    private val context: Context
) : ViewModel() {

    private val _headlines = MutableStateFlow<List<Headline>>(emptyList())
    val headlines: StateFlow<List<Headline>> = _headlines.asStateFlow()

    private val _status = MutableStateFlow("Loading...")
    val status: StateFlow<String> = _status.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }
    private val CACHE_EXPIRY_MS = 12 * 60 * 60 * 1000L // 12 hours

    init {
        loadAndFetch()
    }

    private fun loadAndFetch() {
        viewModelScope.launch {
            // Cleanup old cache
            newsDao.deleteOldCache(System.currentTimeMillis() - CACHE_EXPIRY_MS)

            // Load from cache first
            val cached = newsDao.getCachedHeadlines("HOME").first()
            if (cached.isNotEmpty()) {
                _headlines.value = cached.map { 
                    Headline(it.topic, listOfNotNull(it.imageUrl), listOf(it.category), false, it.url, it.route)
                }
                
                // Check if data is stale (older than 12 hours)
                val lastUpdate = cached.maxOfOrNull { it.timestamp } ?: 0L
                if (System.currentTimeMillis() - lastUpdate > CACHE_EXPIRY_MS) {
                    connectToHeadlines()
                } else {
                    _status.value = "Status: Ready (from cache)"
                }
            } else {
                connectToHeadlines()
            }
        }
    }

    private fun connectToHeadlines() {
        viewModelScope.launch {
            _status.value = "Connecting..."
            webSocketManager.connect("news:HOME:headline")
            webSocketManager.messages.collect { response ->
                when (response.type) {
                    "data" -> {
                        response.data?.let { dataElement ->
                            try {
                                val data = json.decodeFromJsonElement<List<Headline>>(dataElement)
                                _headlines.value = data
                                cacheHeadlines(data)
                                _status.value = "Status: Ready"
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                    "status" -> {
                        response.data?.let { dataElement ->
                            try {
                                val statusData = json.decodeFromJsonElement<WebSocketMessage.StatusData>(dataElement)
                                _status.value = "Status: ${statusData.status}"
                            } catch (e: Exception) { }
                        }
                    }
                    "error" -> {
                        _status.value = "Error: ${response.error}"
                    }
                }
            }
        }
    }

    private suspend fun cacheHeadlines(data: List<Headline>) {
        newsDao.clearCache("HOME")
        val cached = data.map {
            CachedHeadline(
                url = it.url,
                topic = it.topic,
                imageUrl = it.images.firstOrNull(),
                category = it.categories.firstOrNull() ?: "News",
                route = it.route,
                channel = "HOME",
                timestamp = System.currentTimeMillis()
            )
        }
        newsDao.insertHeadlines(cached)
    }

    fun refresh() {
        connectToHeadlines()
    }

    override fun onCleared() {
        super.onCleared()
        webSocketManager.disconnect()
    }
}
