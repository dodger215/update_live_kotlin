package com.ked.updates.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    // Saved Articles
    @Query("SELECT * FROM saved_articles ORDER BY savedAt DESC")
    fun getAllSavedArticles(): Flow<List<SavedArticle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveArticle(article: SavedArticle)

    @Delete
    suspend fun deleteArticle(article: SavedArticle)

    @Query("SELECT EXISTS(SELECT * FROM saved_articles WHERE url = :url)")
    suspend fun isArticleSaved(url: String): Boolean

    // Cached Headlines
    @Query("SELECT * FROM cached_headlines WHERE channel = :channel ORDER BY timestamp DESC")
    fun getCachedHeadlines(channel: String): Flow<List<CachedHeadline>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeadlines(headlines: List<CachedHeadline>)

    @Query("DELETE FROM cached_headlines WHERE channel = :channel")
    suspend fun clearCache(channel: String)

    @Query("DELETE FROM cached_headlines WHERE timestamp < :expiryTime")
    suspend fun deleteOldCache(expiryTime: Long)

    // New method to check if cache exists for channel
    @Query("SELECT COUNT(*) FROM cached_headlines WHERE channel = :channel")
    suspend fun getCacheCount(channel: String): Int
}