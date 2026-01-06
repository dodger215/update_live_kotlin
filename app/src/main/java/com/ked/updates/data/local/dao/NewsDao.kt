package com.ked.updates.data.local.dao

import androidx.room.*
import com.ked.updates.data.local.entities.SavedArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM saved_articles ORDER BY savedAt DESC")
    fun getAllSavedArticles(): Flow<List<SavedArticleEntity>>

    @Query("SELECT * FROM saved_articles WHERE url = :url LIMIT 1")
    suspend fun getSavedArticleByUrl(url: String): SavedArticleEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM saved_articles WHERE url = :url)")
    fun isArticleSaved(url: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveArticle(article: SavedArticleEntity)

    @Delete
    suspend fun deleteArticle(article: SavedArticleEntity)

    @Query("DELETE FROM saved_articles WHERE url = :url")
    suspend fun deleteArticleByUrl(url: String)

    @Query("DELETE FROM saved_articles")
    suspend fun deleteAllSavedArticles()
}
