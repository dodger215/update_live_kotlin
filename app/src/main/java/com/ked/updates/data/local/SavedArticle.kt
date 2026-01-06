package com.ked.updates.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_articles")
data class SavedArticle(
    @PrimaryKey val url: String,
    val topic: String,
    val imageUrl: String?,
    val category: String,
    val savedAt: Long = System.currentTimeMillis()
)