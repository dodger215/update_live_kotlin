package com.ked.updates.ui.explore

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ked.updates.data.local.CachedHeadline
import com.ked.updates.data.local.CacheManager
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.models.Headline
import com.ked.updates.data.websocket.NewsWebSocketManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*

class ExploreViewModel(
    private val webSocketManager: NewsWebSocketManager,
    private val newsDao: NewsDao,
    private val context: Context
) : ViewModel() {

    private val _trendingNews = MutableStateFlow<List<Headline>>(emptyList())
    val trendingNews: StateFlow<List<Headline>> = _trendingNews.asStateFlow()

    private val _forYouNews = MutableStateFlow<List<Headline>>(emptyList())
    val forYouNews: StateFlow<List<Headline>> = _forYouNews.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val cacheManager = CacheManager(context)
    private val json = Json { ignoreUnknownKeys = true }
    private val trendingChannel = "EXPLORE_TRENDING"
    private val forYouChannel = "EXPLORE_FORYOU"

    init {
        viewModelScope.launch {
            _isLoading.value = true

            // Clean up expired cache first
            cacheManager.clearExpiredCache(newsDao)

            // Check cache for trending
            val hasTrendingCache = cacheManager.isCacheValid(trendingChannel) &&
                    cacheManager.hasCacheInDatabase(trendingChannel, newsDao)

            if (hasTrendingCache) {
                loadTrendingFromCache()
            }

            // Check cache for forYou
            val hasForYouCache = cacheManager.isCacheValid(forYouChannel) &&
                    cacheManager.hasCacheInDatabase(forYouChannel, newsDao)

            if (hasForYouCache) {
                loadForYouFromCache()
            }

            // Fetch fresh data in background
            fetchTrending()
            fetchForYou()

            _isLoading.value = false
        }
    }

    private fun fetchTrending() {
        viewModelScope.launch {
            webSocketManager.connect("news:popular:headline")
            webSocketManager.messages.collect { response ->
                if (response.type == "data") {
                    response.data?.let { dataElement ->
                        try {
                            val data = json.decodeFromJsonElement<List<Headline>>(dataElement)
                            _trendingNews.value = data
                            cacheExploreHeadlines(data, trendingChannel)
                        } catch (e: Exception) { }
                    }
                }
            }
        }
    }

    private suspend fun loadTrendingFromCache() {
        newsDao.getCachedHeadlines(trendingChannel).collect { cachedList ->
            _trendingNews.value = cachedList.map {
                Headline(it.topic, listOfNotNull(it.imageUrl), listOf(it.category), false, it.url, it.route)
            }
        }
    }

    private suspend fun loadForYouFromCache() {
        newsDao.getCachedHeadlines(forYouChannel).collect { cachedList ->
            _forYouNews.value = cachedList.map {
                Headline(it.topic, listOfNotNull(it.imageUrl), listOf(it.category), false, it.url, it.route)
            }
        }
    }

    private suspend fun cacheExploreHeadlines(data: List<Headline>, channel: String) {
        newsDao.clearCache(channel)
        val cached = data.map {
            CachedHeadline(
                url = it.url,
                topic = it.topic,
                imageUrl = it.images.firstOrNull(),
                category = it.categories.firstOrNull() ?: "News",
                route = it.route,
                channel = channel
            )
        }
        newsDao.insertHeadlines(cached)
        cacheManager.updateCacheTime(channel)
    }

    private fun fetchForYou() {
        viewModelScope.launch {
            webSocketManager.connect("news:BUSINESS:headline")
            webSocketManager.messages.collect { response ->
                if (response.type == "data") {
                    response.data?.let { dataElement ->
                        try {
                            val data = json.decodeFromJsonElement<List<Headline>>(dataElement)
                            _forYouNews.value = data
                            cacheExploreHeadlines(data, forYouChannel)
                        } catch (e: Exception) { }
                    }
                }
            }
        }
    }

    fun refresh() {
        _isLoading.value = true
        viewModelScope.launch {
            newsDao.clearCache(trendingChannel)
            newsDao.clearCache(forYouChannel)
        }
        fetchTrending()
        fetchForYou()
        _isLoading.value = false
    }
}
