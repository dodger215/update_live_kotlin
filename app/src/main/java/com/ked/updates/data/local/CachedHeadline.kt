package com.ked.updates.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "cached_headlines")
data class CachedHeadline(
    @PrimaryKey val url: String,
    val topic: String,
    val imageUrl: String?,
    val category: String,
    val route: String,
    val channel: String, // e.g., "HOME", "NEWS"
    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis()
)