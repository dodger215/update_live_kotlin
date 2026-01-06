package com.ked.updates.ui.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ked.updates.data.local.NewsDao
import com.ked.updates.data.local.SavedArticle
import com.ked.updates.data.models.ArticleDetail
import com.ked.updates.data.models.Headline
import com.ked.updates.data.websocket.NewsWebSocketManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*

class ArticleDetailViewModel(
    private val webSocketManager: NewsWebSocketManager,
    private val newsDao: NewsDao
) : ViewModel() {

    private val _article = MutableStateFlow<ArticleDetail?>(null)
    val article: StateFlow<ArticleDetail?> = _article.asStateFlow()

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    private val _suggestedTopics = MutableStateFlow<List<String>>(emptyList())
    val suggestedTopics: StateFlow<List<String>> = _suggestedTopics.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    fun fetchArticleDetail(route: String) {
        viewModelScope.launch {
            val category = route.split("/").getOrNull(1)?.uppercase() ?: "NEWS"
            webSocketManager.connect("news:$category:topic_detail:$route")

            webSocketManager.messages.collect { response ->
                if (response.type == "data") {
                    response.data?.let { dataElement ->
                        try {
                            val detail = json.decodeFromJsonElement<ArticleDetail>(dataElement)
                            _article.value = detail
                            checkIfSaved(detail.url)
                        } catch (e: Exception) { }
                    }
                }
            }
        }
    }

    fun fetchSuggestedTopics() {
        viewModelScope.launch {
            webSocketManager.connect("news:all:headline")

            webSocketManager.messages.collect { response ->
                if (response.type == "data") {
                    response.data?.let { dataElement ->
                        try {
                            val headlines = json.decodeFromJsonElement<List<Headline>>(dataElement)
                            // Get unique topics from headlines (excluding current article if loaded)
                            val currentTopic = _article.value?.topic ?: ""
                            val topics = headlines
                                .map { it.topic }
                                .distinct()
                                .filter { it.isNotBlank() && it != currentTopic }
                                .take(10) // Limit to 10 suggestions

                            _suggestedTopics.value = topics
                        } catch (e: Exception) { }
                    }
                }
            }
        }
    }

    fun fetchTopicDetail(topic: String) {
        viewModelScope.launch {
            // This would fetch a specific topic detail
            // For now, we'll just update the UI to show we're loading the topic
            // You'll need to implement actual topic detail fetching based on your backend
            // For demonstration, we'll just log it
            println("Fetching topic: $topic")
        }
    }

    private fun checkIfSaved(url: String) {
        viewModelScope.launch {
            _isSaved.value = newsDao.isArticleSaved(url)
        }
    }

    fun toggleSave() {
        val currentArticle = _article.value ?: return
        viewModelScope.launch {
            if (_isSaved.value) {
                newsDao.deleteArticle(SavedArticle(
                    url = currentArticle.url,
                    topic = currentArticle.topic,
                    imageUrl = currentArticle.images.firstOrNull(),
                    category = currentArticle.categories.firstOrNull() ?: ""
                ))
            } else {
                newsDao.saveArticle(SavedArticle(
                    url = currentArticle.url,
                    topic = currentArticle.topic,
                    imageUrl = currentArticle.images.firstOrNull(),
                    category = currentArticle.categories.firstOrNull() ?: ""
                ))
            }
            _isSaved.value = !_isSaved.value
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketManager.disconnect()
    }
}