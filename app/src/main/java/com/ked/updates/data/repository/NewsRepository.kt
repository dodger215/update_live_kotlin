package com.ked.updates.data.repository

import com.ked.updates.data.local.dao.NewsDao
import com.ked.updates.data.local.entities.SavedArticleEntity
import com.ked.updates.data.models.ArticleDetail
import com.ked.updates.data.models.Headline
import com.ked.updates.data.models.LiveTV
import com.ked.updates.data.websocket.WebSocketEvent
import com.ked.updates.data.websocket.WebSocketManager
import kotlinx.coroutines.flow.Flow

class NewsRepository(
    private val webSocketManager: WebSocketManager,
    private val newsDao: NewsDao
) {

    /**
     * Subscribe to headlines for a specific category
     */
    fun getHeadlines(category: String): Flow<WebSocketEvent<List<Headline>>> {
        return webSocketManager.connectToHeadlines(category)
    }

    /**
     * Get article detail
     */
    fun getArticleDetail(category: String, route: String): Flow<WebSocketEvent<ArticleDetail>> {
        return webSocketManager.connectToArticleDetail(category, route)
    }

    /**
     * Get live TV stream
     */
    fun getLiveTV(): Flow<WebSocketEvent<LiveTV>> {
        return webSocketManager.connectToLiveTV()
    }

    /**
     * Get all saved articles
     */
    fun getSavedArticles(): Flow<List<SavedArticleEntity>> {
        return newsDao.getAllSavedArticles()
    }

    /**
     * Check if article is saved
     */
    fun isArticleSaved(url: String): Flow<Boolean> {
        return newsDao.isArticleSaved(url)
    }

    /**
     * Save an article
     */
    suspend fun saveArticle(headline: Headline) {
        val entity = SavedArticleEntity(
            url = headline.url,
            topic = headline.topic,
            images = headline.images,
            categories = headline.categories,
            route = headline.route
        )
        newsDao.saveArticle(entity)
    }

    /**
     * Save an article from detail
     */
    suspend fun saveArticleFromDetail(article: ArticleDetail, route: String) {
        val entity = SavedArticleEntity(
            url = article.url,
            topic = article.topic,
            images = article.images,
            categories = article.categories,
            route = route
        )
        newsDao.saveArticle(entity)
    }

    /**
     * Delete a saved article
     */
    suspend fun deleteArticle(url: String) {
        newsDao.deleteArticleByUrl(url)
    }

    /**
     * Disconnect from a channel
     */
    fun disconnect(channel: String) {
        webSocketManager.disconnect(channel)
    }

    /**
     * Disconnect all WebSocket connections
     */
    fun disconnectAll() {
        webSocketManager.disconnectAll()
    }
}
